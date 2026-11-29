package com.cyberrange.backend.event.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.event.dto.WebLogRecord;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.util.*;

@Service
public class WebObservationService {
    private final JdbcClient db;
    private final JsonMapper json;
    public WebObservationService(JdbcClient db, JsonMapper json) { this.db=db; this.json=json; }

    @Transactional
    public List<String> ingest(UUID session, List<WebLogRecord> records) {
        var lab=db.sql("""
                SELECT l.asset_id,l.service_id,l.assessment_id,a.exercise_id FROM training_lab_sessions l
                JOIN assessments a ON a.id=l.assessment_id WHERE l.id=? AND desired_running FOR UPDATE OF l
                """).param(session).query(Context.class).optional().orElseThrow(()->new BusinessException("Phiên Web đã dừng."));
        Set<UUID> affected=new HashSet<>();
        for(var record:records) {
            boolean synthetic="SYNTHETIC".equals(record.origin());
            if(synthetic != (record.runId()!=null) || record.occurredAt().isAfter(OffsetDateTime.now())
                    || !validSource(record.sourceAddress())
                    || !synthetic && !"/health".equals(record.resource()) && !catalogObservation(session,record)) {
                throw new IllegalArgumentException("Invalid Web log scope");
            }
            if(synthetic && !db.sql("""
                    SELECT EXISTS(SELECT FROM training_practice_runs WHERE id=? AND session_id=? AND activated_at IS NOT NULL)
                    """).param(record.runId()).param(session).query(Boolean.class).single()) throw new BusinessException("Sai lượt Web.");
            db.sql("""
                    INSERT INTO events(exercise_id,asset_id,service_id,event_type,severity,event_timestamp,source,data,
                        training_session_id,practice_run_id,collector_record_key)
                    VALUES(?,?,?,?,?,?,?,CAST(? AS jsonb),?,?,?) ON CONFLICT DO NOTHING
                    """).param(lab.exerciseId()).param(lab.assetId()).param(lab.serviceId())
                    .param(record.channel().equals("ACCESS")?"WEB_HTTP_REQUEST":"WEB_APPLICATION_LOG")
                    .param(record.httpStatus()>=400?"MEDIUM":"INFO").param(record.occurredAt()).param("WEB_COLLECTOR")
                    .param(json.writeValueAsString(record)).param(session).param(record.runId())
                    .param(record.recordKey()).update();
            if(synthetic) affected.add(record.runId());
        }
        for(UUID run:affected) correlate(run,lab);
        return records.stream().map(WebLogRecord::recordKey).toList();
    }

    private boolean catalogObservation(UUID session, WebLogRecord record) {
        if (!"/catalog".equals(record.resource()) || !"ACCESS".equals(record.channel())
                || !record.recordKey().matches("catalog-[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")) return false;
        UUID request=UUID.fromString(record.recordKey().substring("catalog-".length()));
        return db.sql("""
                SELECT EXISTS(SELECT FROM web_red_reads q JOIN training_practice_runs r ON r.id=q.run_id
                              WHERE q.id=? AND r.session_id=?)
                """).param(request).param(session).query(Boolean.class).single();
    }

    private boolean validSource(String value) {
        return Arrays.stream(value.split("\\.")).allMatch(part->Integer.parseInt(part)<=255);
    }

    private void correlate(UUID run,Context lab) {
        // V1 looks for three denied requests or application entries across both log channels in one minute.
        db.sql("""
                WITH suspicious AS (
                  SELECT e.id,e.event_timestamp,e.data->>'sourceAddress' src,e.data->>'channel' channel
                  FROM events e WHERE practice_run_id=? AND data->>'origin'='SYNTHETIC'
                    AND data->>'resource'='/training/reports' AND data->>'httpStatus'='403'
                ), windows AS (
                  SELECT a.src,min(b.event_timestamp) first_at,max(b.event_timestamp) last_at,array_agg(b.id) ids
                  FROM suspicious a JOIN suspicious b ON b.src=a.src
                    AND b.event_timestamp BETWEEN a.event_timestamp-interval '60 seconds' AND a.event_timestamp
                  GROUP BY a.id,a.src HAVING count(*)>=3 AND count(DISTINCT b.channel)=2
                ), groups AS (
                  SELECT src,min(first_at) first_at,max(last_at) last_at FROM windows GROUP BY src
                ), alerts AS (
                  INSERT INTO security_alerts(exercise_id,service_id,assessment_id,practice_run_id,source_ip,
                    first_event_at,last_event_at,detected_at,severity,status,detection_reason)
                  SELECT ?,?,?,?,src,first_at,last_at,clock_timestamp(),'HIGH','OPEN',
                    'Nhiều lượt truy cập bị từ chối trên cùng tài nguyên trong hai nguồn log.' FROM groups
                  ON CONFLICT(practice_run_id,source_ip,service_id) WHERE practice_run_id IS NOT NULL
                    DO UPDATE SET first_event_at=least(security_alerts.first_event_at,excluded.first_event_at),
                       last_event_at=greatest(security_alerts.last_event_at,excluded.last_event_at)
                  RETURNING id,source_ip
                )
                INSERT INTO security_alert_events(alert_id,event_id)
                  SELECT a.id,unnest(w.ids) FROM alerts a JOIN windows w ON w.src=a.source_ip ON CONFLICT DO NOTHING
                """).param(run).param(lab.exerciseId()).param(lab.serviceId()).param(lab.assessmentId()).param(run).update();
    }
    private record Context(long assetId,long serviceId,long assessmentId,long exerciseId) {}
}
