package com.cyberrange.backend.assessment.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.lab.dto.WebPractice.*;
import com.cyberrange.backend.lab.dto.WebSubmission.Review;
import com.cyberrange.backend.lab.dto.WebSubmission.Grade;
import com.cyberrange.backend.lab.dto.WebSubmission.SubmissionEvidence;
import com.cyberrange.backend.lab.dto.WebSubmission.Detail;
import com.cyberrange.backend.lab.repository.*;
import com.cyberrange.backend.lab.service.WebPracticeService;
import com.cyberrange.backend.scoring.engine.ScoringEngine;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;

@Service
@Transactional
public class WebSubmissionService {
    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entities;
    private final JdbcClient db;
    private final WebPracticeRepository runs;
    private final WebSessionRepository labs;
    private final AutomatedScoringService scoring;
    private final JsonMapper json;

    public WebSubmissionService(JdbcClient db, WebPracticeRepository runs, WebSessionRepository labs,
                                AutomatedScoringService scoring, JsonMapper json) {
        this.db=db; this.runs=runs; this.labs=labs; this.scoring=scoring; this.json=json;
    }

    public void submit(UUID id,long actor,Draft input) {
        Item run=runs.get(id,actor,false,true);
        WebPracticeService.role(run,"BLUE");
        if(Set.of("SUBMITTED","CONFIRMED","PUBLISHED").contains(run.state())) return;
        labs.lockAssessment(run.assessmentId());
        runs.requireRunning(run.assessmentId());
        if(!Set.of("ACTIVE","RETURNED").contains(run.state()) || run.acknowledgedAt()==null)
            throw new BusinessException("Xác nhận Alert trước khi nộp bài.");
        if(input.eventIds().isEmpty() || List.of(input.application(),input.classification(),input.findings(),
                input.title(),input.summary(),input.conclusion(),input.recommendations()).stream().anyMatch(String::isBlank))
            throw new BusinessException("Chọn Event và hoàn thiện điều tra, báo cáo trước khi nộp.");
        if(!labs.latest(run.assessmentId()).id().equals(run.sessionId())) throw new BusinessException("Không thể nộp vào phiên đã thay thế.");
        runs.save(id,input);
        var reference=db.sql("""
                SELECT DISTINCT l.event_id FROM security_alert_events l JOIN security_alerts a ON a.id=l.alert_id
                WHERE a.practice_run_id=? ORDER BY l.event_id
                """).param(id).query(Long.class).list();
        if(reference.isEmpty()) throw new BusinessException("Chưa có Event đã tương quan.");
        long report=db.sql("""
                INSERT INTO incident_reports(exercise_id,team_id,submitted_by,title,description,status)
                SELECT exercise_id,team_id,?,?,?,'SUBMITTED' FROM assessments WHERE id=? RETURNING id
                """).param(actor).param(input.title()).param(json.writeValueAsString(input)).param(run.assessmentId()).query(Long.class).single();
        long submission=db.sql("""
                INSERT INTO practice_submissions(run_id,version,report_id,submitted_by,snapshot)
                SELECT ?,coalesce(max(version),0)+1,?,?,CAST(? AS jsonb) FROM practice_submissions WHERE run_id=? RETURNING id
                """).param(id).param(report).param(actor).param(json.writeValueAsString(input)).param(id).query(Long.class).single();
        boolean asset=db.sql("""
                SELECT EXISTS(SELECT FROM events WHERE id IN (:ids) AND lower(data->>'application')=lower(:application))
                """).param("ids",reference).param("application",input.application().trim()).query(Boolean.class).single();
        var proof=json.createObjectNode();
        proof.set("selected",json.valueToTree(input.eventIds()));
        proof.set("reference",json.valueToTree(reference));
        proof.put("assetCorrect",asset);
        proof.put("hasObservations",true);
        proof.put("classificationCorrect","ACCESS_ANOMALY".equals(input.classification()));
        long evidence=recordEvidence(submission,run.assessmentId(),"WEB_INVESTIGATION",proof.toString(),reference.getFirst());
        long reportEvidence=recordEvidence(submission,run.assessmentId(),"WEB_REPORT_RECEIPT",
                json.createObjectNode().put("reportId",report).toString(),null);
        // Current score links follow the submitted version. Previous evidence and snapshots remain immutable.
        db.sql("""
                DELETE FROM assessment_score_evidence l USING evidence e,assessment_scores s,assessment_results r
                WHERE l.evidence_id=e.id AND e.submission_id IS NOT NULL AND l.assessment_score_id=s.id
                AND s.assessment_result_id=r.id AND r.assessment_id=?
                """).param(run.assessmentId()).update();
        db.sql("""
                INSERT INTO assessment_score_evidence(assessment_score_id,evidence_id)
                SELECT s.id,CASE WHEN c.criterion_type='MANUAL' THEN CAST(? AS bigint) ELSE CAST(? AS bigint) END
                FROM assessment_scores s JOIN assessment_results r ON r.id=s.assessment_result_id
                JOIN assessment_criteria c ON c.id=s.criterion_id WHERE r.assessment_id=?
                """).param(reportEvidence).param(evidence).param(run.assessmentId()).update();
        db.sql("""
                UPDATE assessment_results r SET status=CASE WHEN t.task_type='REPORT' THEN 'IN_PROGRESS'
                WHEN t.task_type='IDENTIFY' AND NOT ? THEN 'FAILED'
                WHEN t.task_type='DETECT' AND NOT ? THEN 'FAILED' ELSE 'COMPLETED' END,
                started_at=?,detected_at=?,detection_time=CAST(? AS timestamptz)-CAST(? AS timestamptz)
                FROM defensive_tasks t WHERE r.defensive_task_id=t.id AND r.assessment_id=?
                """).param(asset).param(input.eventIds().stream().anyMatch(reference::contains) || asset && proof.get("classificationCorrect").asBoolean())
                .param(run.activatedAt()).param(run.acknowledgedAt()).param(run.acknowledgedAt()).param(run.activatedAt()).param(run.assessmentId()).update();
        evaluateCurrent(run.assessmentId());
        db.sql("UPDATE training_practice_runs SET state='SUBMITTED' WHERE id=?").param(id).update();
    }

    private void evaluateCurrent(long assessment) {
        // JDBC has updated results, score links and manual review in this same transaction.
        entities.flush();
        entities.clear();
        scoring.evaluate(assessment);
        entities.flush();
        entities.clear();
    }

    private long recordEvidence(long submission,long assessment,String kind,String payload,Long event) {
        return db.sql("""
                INSERT INTO evidence(exercise_id,submission_id,event_id,evidence_type,data,verification_status,verified_at)
                SELECT exercise_id,?,?,?,CAST(? AS jsonb),'VERIFIED',clock_timestamp() FROM assessments WHERE id=? RETURNING id
                """).param(submission).param(event).param(kind).param(payload).param(assessment).query(Long.class).single();
    }

    public void review(UUID id,long actor,String action,Review input) {
        Item run=runs.get(id,actor,true,true);
        labs.lockAssessment(run.assessmentId());
        var submission=latest(id);
        SubmissionReviewPolicy.requireVersion(input.version(),submission.version());
        if("publish".equals(action) && "PUBLISHED".equals(run.state())) return;
        runs.requireRunning(run.assessmentId());
        String next;
        switch(action) {
            case "return","confirm" -> {
                if(!"SUBMITTED".equals(run.state()) || input.comment()==null || input.comment().isBlank())
                    throw new BusinessException("Cần bài đã nộp và nhận xét giảng viên.");
                if("return".equals(action)) next="RETURNED";
                else {
                    if(input.points()==null) throw new BusinessException("Nhập điểm báo cáo trước khi xác nhận.");
                    int scored=db.sql("""
                            UPDATE assessment_scores s SET awarded_score=?,reason=?,score_source='MANUAL'
                            FROM assessment_results r,assessment_criteria c WHERE s.assessment_result_id=r.id AND r.assessment_id=?
                            AND c.id=s.criterion_id AND c.criterion_type='MANUAL' AND s.max_score>=?
                            """).param(input.points()).param(input.comment()).param(run.assessmentId()).param(input.points()).update();
                    if(scored!=1) throw new BusinessException("Điểm báo cáo vượt giới hạn hoặc rubric không hợp lệ.");
                    db.sql("""
                            UPDATE assessment_results r SET status=CASE WHEN s.awarded_score>0 THEN 'COMPLETED' ELSE 'FAILED' END,
                            completed_at=clock_timestamp() FROM assessment_scores s WHERE s.assessment_result_id=r.id
                            AND r.assessment_id=? AND s.score_source='MANUAL'
                            """).param(run.assessmentId()).update();
                    evaluateCurrent(run.assessmentId());
                    next="CONFIRMED";
                }
            }
            case "publish" -> {
                if(!"CONFIRMED".equals(run.state())) throw new BusinessException("Xác nhận bài trước khi công bố.");
                int published=db.sql("""
                        UPDATE assessments a SET status='COMPLETED',review_status='REVIEWED',reviewed_at=now(),reviewed_by=?,
                        completed_at=now(),review_comment=(SELECT feedback FROM training_practice_runs WHERE id=?)
                        WHERE id=? AND review_status='PENDING' AND NOT EXISTS(
                          SELECT FROM assessment_results r JOIN assessment_scores s ON s.assessment_result_id=r.id
                          WHERE r.assessment_id=a.id AND r.status<>'NOT_APPLICABLE' AND
                          (s.score_source='UNASSESSED' OR r.status IN ('PENDING','IN_PROGRESS')))
                        """).param(actor).param(id).param(run.assessmentId()).update();
                if(published!=1) throw new BusinessException("Còn tiêu chí chưa đánh giá.");
                db.sql("UPDATE incident_reports SET status='REVIEWED',reviewed_at=now(),reviewed_by=? WHERE id=?")
                        .param(actor).param(submission.reportId()).update();
                next="PUBLISHED";
            }
            default -> throw new IllegalArgumentException("Unknown review action");
        }
        db.sql("UPDATE training_practice_runs SET state=?,feedback=coalesce(?,feedback) WHERE id=?")
                .param(next).param("publish".equals(action)?null:input.comment()).param(id).update();
    }

    private record Version(int version, Long reportId, OffsetDateTime submittedAt) {}
    private Version latest(UUID id) {
        return db.sql("SELECT version,report_id,submitted_at FROM practice_submissions WHERE run_id=? ORDER BY version DESC LIMIT 1")
                .param(id).query(Version.class).optional().orElse(new Version(0,null,null));
    }
    public Detail result(UUID id,long actor,boolean staff) {
        Item run=runs.get(id,actor,staff,false);
        if(!staff && !"BLUE".equals(run.role())) throw new org.springframework.security.access.AccessDeniedException("BLUE assessment");
        var visible=staff || "PUBLISHED".equals(run.state());
        var version=latest(id);
        List<Grade> grades=visible?db.sql("""
                SELECT s.id,t.name,c.name,s.max_score,s.awarded_score,s.score_source,s.reason,
                  ARRAY(SELECT evidence_id FROM assessment_score_evidence WHERE assessment_score_id=s.id ORDER BY evidence_id)
                FROM assessment_scores s JOIN assessment_results r ON r.id=s.assessment_result_id JOIN defensive_tasks t ON t.id=r.defensive_task_id
                JOIN assessment_criteria c ON c.id=s.criterion_id WHERE r.assessment_id=? AND r.status<>'NOT_APPLICABLE'
                ORDER BY t.sequence_order,c.id
                """).param(run.assessmentId()).query((rs,n)->new Grade(rs.getLong(1),rs.getString(2),rs.getString(3),
                       rs.getBigDecimal(4),rs.getBigDecimal(5),rs.getString(6),rs.getString(7),Arrays.asList((Long[])rs.getArray(8).getArray()))).list():List.of();
        BigDecimal raw=grades.stream().map(Grade::awarded).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal maximum=grades.stream().map(Grade::maximum).reduce(BigDecimal.ZERO,BigDecimal::add);
        var draft=runs.draft(id);
        int complete=(int)java.util.stream.Stream.of(draft.title(),draft.summary(),draft.conclusion(),draft.recommendations()).filter(s->s!=null && !s.isBlank()).count();
        String feedback=(visible || "RETURNED".equals(run.state()))?db.sql("SELECT feedback FROM training_practice_runs WHERE id=?")
                .param(id).query(String.class).optional().orElse(null):null;
        var evidence=db.sql("""
                SELECT e.id,e.evidence_type,e.verification_status,s.version,s.report_id,e.created_at,
                       ARRAY(SELECT value::bigint FROM jsonb_array_elements_text(s.snapshot->'eventIds'))
                FROM evidence e JOIN practice_submissions s ON s.id=e.submission_id
                WHERE s.run_id=? AND s.version=? ORDER BY e.id
                """).param(id).param(version.version()).query((rs,n)->new SubmissionEvidence(
                       rs.getLong(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getLong(5),
                       rs.getObject(6,OffsetDateTime.class),Arrays.asList((Long[])rs.getArray(7).getArray()))).list();
        return new Detail(run,null,draft,runs.tasks(run.assessmentId()),runs.alerts(id),evidence,grades,visible?raw:null,
                visible?maximum:null,visible?ScoringEngine.normalize(raw,maximum):null,version.version(),version.submittedAt(),feedback,
                run.acknowledgedAt()==null?null:Duration.between(run.activatedAt(),run.acknowledgedAt()).getSeconds(),null,complete,4);
    }
}
