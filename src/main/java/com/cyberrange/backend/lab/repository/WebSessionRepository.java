package com.cyberrange.backend.lab.repository;

import com.cyberrange.backend.lab.dto.WebPractice.*;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Health;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Heartbeat;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Job;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Session;
import com.cyberrange.backend.common.exception.BusinessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.util.*;

@Repository
public class WebSessionRepository {
    private final JdbcClient db;
    private final JsonMapper json;

    public WebSessionRepository(JdbcClient db, JsonMapper json) { this.db=db; this.json=json; }

    public Session latest(long assessmentId) {
        return db.sql("""
                SELECT *, heartbeat_at > now()-interval '30 seconds' AS fresh
                FROM training_lab_sessions WHERE assessment_id=? ORDER BY created_at DESC LIMIT 1
                """).param(assessmentId).query((rs,n)->{
            String payload=rs.getString("health");
            var health=payload==null ? null : json.readValue(payload,Health.class);
            return new Session(rs.getObject("id",UUID.class),assessmentId,rs.getString("status"),rs.getBoolean("desired_running"),
                    Session.isReady(rs.getString("status"),rs.getBoolean("desired_running"),rs.getBoolean("fresh"),health),
                    rs.getObject("heartbeat_at",java.time.OffsetDateTime.class),health);
        }).optional().orElse(null);
    }

    public void start(long assessmentId) {
        var inserted=db.sql("""
                INSERT INTO training_lab_sessions(id,assessment_id,asset_id,service_id)
                SELECT ?,a.id,b.id,v.id FROM assessments a JOIN exercises e ON e.id=a.exercise_id
                JOIN scenarios s ON s.id=e.scenario_id JOIN cyber_ranges c ON c.id=e.cyber_range_id
                JOIN assets b ON b.cyber_range_id=c.id AND b.hostname='training-web'
                JOIN services v ON v.asset_id=b.id AND v.service_type='HTTP' AND v.port=8080
                WHERE a.id=? AND s.type='WEB_ATTACK' AND s.status='PUBLISHED' AND c.status='ACTIVE'
                  AND e.status IN ('CREATED','READY','PAUSED','RUNNING') AND a.review_status='PENDING'
                  AND EXISTS(SELECT FROM exercise_participants p WHERE p.exercise_id=e.id AND p.team_id=a.team_id AND p.role='BLUE')
                """).param(UUID.randomUUID()).param(assessmentId).update();
        if(inserted!=1) throw new BusinessException("Kiểm tra Web Training Range, dịch vụ HTTP, đội BLUE và trạng thái Exercise.");
    }

    public void lockAssessment(long id) {
        db.sql("SELECT id FROM assessments WHERE id=? FOR UPDATE").param(id).query(Long.class).optional()
                .orElseThrow(()->new BusinessException("Không tìm thấy Assessment."));
    }
    public void stop(long id) {
        db.sql("UPDATE training_lab_sessions SET desired_running=false WHERE assessment_id=? AND status<>'STOPPED'").param(id).update();
    }
    public void requestStop(UUID session) {
        db.sql("UPDATE training_lab_sessions SET desired_running=false WHERE id=? AND status<>'STOPPED'").param(session).update();
    }
    public List<Job> jobs() {
        // An upgraded runner may start before an operator has approved the migration.
        if (!db.sql("SELECT to_regclass('public.training_lab_sessions') IS NOT NULL").query(Boolean.class).single()) return List.of();
        return db.sql("""
                SELECT l.id,l.desired_running,CASE WHEN r.state='ACTIVE' AND e.status='RUNNING' THEN r.id END run_id,r.activated_at,
                       CASE WHEN r.state='APPROVED' AND e.status='RUNNING' AND r.connection_success IS NULL THEN r.connection_request END connection_request
                FROM training_lab_sessions l JOIN assessments a ON a.id=l.assessment_id JOIN exercises e ON e.id=a.exercise_id
                LEFT JOIN training_practice_runs r ON r.session_id=l.id
                WHERE l.status<>'STOPPED' ORDER BY l.created_at
                """).query(Job.class).list();
    }
    public void heartbeat(UUID id,Heartbeat message) {
        if ("RUNNING".equals(message.status()) && !message.health().passes()) throw new IllegalArgumentException("Incomplete Web Lab health");
        db.sql("""
                UPDATE training_lab_sessions SET status=?,health=CAST(? AS jsonb),heartbeat_at=clock_timestamp()
                WHERE id=? AND status<>'STOPPED' AND (desired_running OR ? IN ('STOPPED','ERROR'))
                  AND (NOT desired_running OR ?<>'STOPPED')
                """).param(message.status()).param(json.writeValueAsString(message.health())).param(id)
                .param(message.status()).param(message.status()).update();
    }
}
