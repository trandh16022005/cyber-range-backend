package com.cyberrange.backend.lab.repository;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.lab.dto.WebPractice.*;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Health;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;
import java.util.*;

@Repository
public class WebPracticeRepository {
    private final JdbcClient db;
    private final JsonMapper json;
    public WebPracticeRepository(JdbcClient db,JsonMapper json) { this.db=db; this.json=json; }

    private static final String ITEMS="""
            SELECT r.id,l.id session_id,a.id assessment_id,e.name exercise,b.name blue_team,t.name red_team,
                   coalesce(p.role,'INSTRUCTOR') role,r.state,r.activated_at,r.acknowledged_at
            FROM training_practice_runs r JOIN training_lab_sessions l ON l.id=r.session_id
            JOIN assessments a ON a.id=l.assessment_id JOIN exercises e ON e.id=a.exercise_id
            JOIN teams b ON b.id=a.team_id JOIN teams t ON t.id=r.red_team_id
            LEFT JOIN exercise_participants p ON p.exercise_id=e.id AND p.user_id=?
               AND ((p.role='BLUE' AND p.team_id=a.team_id) OR (p.role='RED' AND p.team_id=r.red_team_id) OR p.role='WHITE')
            """;

    public List<Item> assigned(long actor) {
        return db.sql(ITEMS+" WHERE p.id IS NOT NULL ORDER BY r.approved_at DESC").param(actor).query(Item.class).list();
    }

    public record AssignmentRow(long exerciseId, String exercise, String scenario, String role, String team,
                                String exerciseStatus, boolean hasAssessment, String status, boolean desiredRunning,
                                boolean heartbeatFresh, Health health, UUID runId, String runState) {}

    public List<AssignmentRow> assignments(long actor) {
        return db.sql("""
                WITH candidates AS (
                    SELECT e.id exercise_id,e.name exercise,s.name scenario,p.role,t.name team,e.status exercise_status,
                           a.id assessment_id,l.status lab_status,l.desired_running,l.heartbeat_at,l.health,
                           r.id run_id,r.state run_state,
                           row_number() OVER (PARTITION BY e.id ORDER BY
                               (coalesce(l.desired_running,false) AND l.status<>'STOPPED') DESC,
                               (r.id IS NOT NULL) DESC,l.created_at DESC NULLS LAST,l.id) priority
                    FROM exercise_participants p JOIN exercises e ON e.id=p.exercise_id
                    JOIN scenarios s ON s.id=e.scenario_id AND s.type='WEB_ATTACK'
                    LEFT JOIN teams t ON t.id=p.team_id
                    LEFT JOIN assessments a ON a.exercise_id=e.id AND (p.role<>'BLUE' OR a.team_id=p.team_id)
                    LEFT JOIN training_lab_sessions l ON l.assessment_id=a.id
                    LEFT JOIN training_practice_runs r ON r.session_id=l.id
                        AND (p.role IN ('BLUE','WHITE') OR (p.role='RED' AND r.red_team_id=p.team_id))
                    WHERE p.user_id=?
                )
                SELECT *, heartbeat_at > now()-interval '30 seconds' AS heartbeat_fresh
                FROM candidates WHERE priority=1 OR run_id IS NOT NULL ORDER BY exercise_id DESC,priority
                """).param(actor).query((rs,row)->{
            String health=rs.getString("health");
            return new AssignmentRow(rs.getLong("exercise_id"),rs.getString("exercise"),rs.getString("scenario"),
                    rs.getString("role"),rs.getString("team"),rs.getString("exercise_status"),
                    rs.getObject("assessment_id")!=null,rs.getString("lab_status"),rs.getBoolean("desired_running"),
                    rs.getBoolean("heartbeat_fresh"),health==null ? null : json.readValue(health,Health.class),
                    rs.getObject("run_id",UUID.class),rs.getString("run_state"));
        }).list();
    }

    public List<Item> assessmentRuns(long assessment) {
        return db.sql(ITEMS+" WHERE a.id=? ORDER BY r.approved_at DESC").param(0L).param(assessment).query(Item.class).list();
    }

    public Item get(UUID id,long actor,boolean staff,boolean lock) {
        return db.sql(ITEMS+" WHERE r.id=? AND (? OR p.id IS NOT NULL)"+(lock?" FOR UPDATE OF r":""))
                .param(staff?0L:actor).param(id).param(staff).query(Item.class).optional()
                .orElseThrow(()->new AccessDeniedException("Lượt thực hành ngoài phạm vi được phân công."));
    }

    public UUID approve(long assessment, Approval approval,long actor) {
        UUID id=UUID.randomUUID();
        return db.sql("""
                INSERT INTO training_practice_runs(id,session_id,red_team_id,approved_by)
                SELECT ?,l.id,?,? FROM training_lab_sessions l JOIN assessments a ON a.id=l.assessment_id
                JOIN exercises e ON e.id=a.exercise_id
                WHERE l.id=? AND a.id=? AND e.status='RUNNING' AND a.review_status='PENDING'
                AND a.team_id<>? AND EXISTS(SELECT FROM exercise_participants p WHERE p.exercise_id=e.id AND p.role='RED' AND p.team_id=?)
                AND EXISTS(SELECT FROM exercise_participants p WHERE p.exercise_id=e.id AND p.role='BLUE' AND p.team_id=a.team_id)
                ON CONFLICT(session_id) DO UPDATE SET session_id=excluded.session_id
                WHERE training_practice_runs.red_team_id=excluded.red_team_id RETURNING id
                """).param(id).param(approval.redTeamId()).param(actor).param(approval.sessionId()).param(assessment)
                .param(approval.redTeamId()).param(approval.redTeamId()).query(UUID.class).optional()
                .orElseThrow(()->new BusinessException("Cần Exercise RUNNING, đúng hai đội và đúng phiên Lab."));
    }
    public boolean hasSubmission(long assessment) {
        return db.sql("""
                SELECT EXISTS(SELECT FROM practice_submissions s JOIN training_practice_runs r ON r.id=s.run_id
                JOIN training_lab_sessions l ON l.id=r.session_id WHERE l.assessment_id=?)
                """).param(assessment).query(Boolean.class).single();
    }
    public void requireRunning(long assessment) {
        if(!db.sql("""
                SELECT e.status='RUNNING' AND a.review_status<>'REVIEWED' FROM assessments a
                JOIN exercises e ON e.id=a.exercise_id WHERE a.id=? FOR SHARE OF e,a
                """).param(assessment).query(Boolean.class).single()) throw new BusinessException("Exercise phải đang chạy và bài chưa công bố.");
    }
    public Connection connection(UUID id) {
        return db.sql("SELECT connection_request request,connection_success success,connection_checked_at checked_at FROM training_practice_runs WHERE id=?")
                .param(id).query(Connection.class).single();
    }

    public void requestProbe(UUID id,long actor) {
        db.sql("""
                UPDATE training_practice_runs SET connection_request=?,connection_actor=?,connection_success=NULL,connection_checked_at=NULL
                WHERE id=? AND state='APPROVED'
                """).param(UUID.randomUUID()).param(actor).param(id).update();
    }

    public void recordProbe(UUID session,UUID request,boolean success) {
        db.sql("""
                UPDATE training_practice_runs SET connection_success=?,connection_checked_at=clock_timestamp()
                WHERE session_id=? AND connection_request=? AND connection_success IS NULL AND state='APPROVED'
                """).param(success).param(session).param(request).update();
    }

    public void activate(UUID id,long actor) {
        int changed=db.sql("""
                UPDATE training_practice_runs SET state='ACTIVE',activated_at=clock_timestamp(),activated_by=?
                WHERE id=? AND state='APPROVED' AND connection_success AND connection_actor=?
                    AND connection_checked_at > now()-interval '2 minutes'
                """).param(actor).param(id).param(actor).update();
        if(changed!=1) throw new BusinessException("Hãy kiểm tra kết nối thành công trong vòng hai phút trước khi kích hoạt.");
    }
    public void acknowledge(UUID id,long actor) {
        if(db.sql("""
                UPDATE training_practice_runs SET acknowledged_at=coalesce(acknowledged_at,clock_timestamp()),acknowledged_by=coalesce(acknowledged_by,?)
                WHERE id=? AND EXISTS(SELECT FROM security_alerts WHERE practice_run_id=?)
                """).param(actor).param(id).param(id).update()!=1) throw new BusinessException("Chưa có Alert cho lượt này.");
        db.sql("UPDATE security_alerts SET status='ACKNOWLEDGED' WHERE practice_run_id=? AND status='OPEN'").param(id).update();
    }
    public Draft draft(UUID id) {
        return db.sql("SELECT draft::text FROM training_practice_runs WHERE id=?").param(id)
                .query((r,n)->{
                    String payload=r.getString(1);
                    return "{}".equals(payload) ? new Draft(List.of(),"","","","","","","") : json.readValue(payload,Draft.class);
                }).single();
    }
    public void save(UUID id,Draft draft) {
        if(!draft.eventIds().isEmpty()) {
            var ids=new HashSet<>(draft.eventIds());
            int count=db.sql("""
                    SELECT count(*) FROM events e JOIN training_practice_runs r ON e.training_session_id=r.session_id
                    WHERE r.id=:id AND (e.practice_run_id=r.id OR e.practice_run_id IS NULL) AND e.id IN (:ids)
                    """).param("id",id).param("ids",ids).query(Integer.class).single();
            if(count!=ids.size() || ids.size()!=draft.eventIds().size()) throw new BusinessException("Lựa chọn Event trùng hoặc ngoài phạm vi.");
        }
        db.sql("UPDATE training_practice_runs SET draft=CAST(? AS jsonb) WHERE id=?").param(json.writeValueAsString(draft)).param(id).update();
    }
    public List<Log> logs(Item item,int page,LogFilter filter) {
        return db.sql("""
                SELECT e.id,e.event_timestamp timestamp,e.event_type type,e.severity,data->>'channel' channel,
                 data->>'httpMethod' method,data->>'resource' resource,(data->>'httpStatus')::int status,
                 data->>'sourceAddress' source,data->>'application' application,data->>'origin' origin,
                 (SELECT min(alert_id) FROM security_alert_events WHERE event_id=e.id) alert_id
                FROM events e WHERE training_session_id=? AND (practice_run_id=? OR practice_run_id IS NULL)
                  AND (CAST(? AS timestamptz) IS NULL OR event_timestamp>=?)
                  AND (CAST(? AS timestamptz) IS NULL OR event_timestamp<=?)
                  AND (?='' OR data->>'origin'=?) AND (?='' OR data->>'channel'=?)
                  AND position(lower(?) in lower(concat_ws(' ',e.id,e.event_type,e.severity,data->>'httpMethod',
                      data->>'httpStatus',data->>'resource',data->>'sourceAddress',data->>'application'))) > 0
                ORDER BY event_timestamp DESC,id DESC LIMIT 100 OFFSET ?
                """).param(item.sessionId()).param(item.id()).param(filter.from()).param(filter.from())
                .param(filter.until()).param(filter.until()).param(Objects.toString(filter.origin(),"")).param(filter.origin())
                .param(Objects.toString(filter.channel(),"")).param(filter.channel())
                .param(Objects.toString(filter.search(),"").trim()).param((long)page*100).query(Log.class).list();
    }
    public List<Alert> alerts(UUID id) {
        return db.sql("""
                SELECT a.id,a.severity,a.status,a.detection_reason reason,a.detected_at,
                  greatest(0,extract(epoch FROM a.detected_at - min(e.created_at))*1000)::bigint latency_ms
                FROM security_alerts a JOIN security_alert_events link ON link.alert_id=a.id JOIN events e ON e.id=link.event_id
                WHERE a.practice_run_id=? GROUP BY a.id ORDER BY a.id
                """).param(id).query(Alert.class).list();
    }
    public List<Task> tasks(long assessment) {
        return db.sql("""
                SELECT t.name,t.description,t.max_score maximum,r.status FROM assessment_results r JOIN defensive_tasks t ON t.id=r.defensive_task_id
                WHERE r.assessment_id=? ORDER BY t.sequence_order
                """).param(assessment).query(Task.class).list();
    }
}
