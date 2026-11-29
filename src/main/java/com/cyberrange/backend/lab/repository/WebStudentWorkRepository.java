package com.cyberrange.backend.lab.repository;

import com.cyberrange.backend.lab.dto.WebStudentWork.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class WebStudentWorkRepository {
    private final JdbcClient db;

    public WebStudentWorkRepository(JdbcClient db) {
        this.db=db;
    }

    public boolean available() {
        return db.sql("SELECT to_regclass('public.web_red_reads') IS NOT NULL AND to_regclass('public.web_observation_notes') IS NOT NULL")
                .query(Boolean.class).single();
    }

    public boolean freshProbe(UUID run,long actor) {
        return db.sql("""
                SELECT coalesce(connection_success AND connection_actor=? AND connection_checked_at > now()-interval '2 minutes',false)
                FROM training_practice_runs WHERE id=?
                """).param(actor).param(run).query(Boolean.class).single();
    }

    public void enqueue(UUID run,long actor) {
        db.sql("""
                INSERT INTO web_red_reads(id,run_id,actor_id) VALUES (?,?,?)
                ON CONFLICT(run_id,actor_id) DO UPDATE SET id=excluded.id,requested_at=excluded.requested_at,
                    http_status=NULL,finished_at=NULL
                WHERE web_red_reads.finished_at IS NULL AND web_red_reads.requested_at < now()-interval '30 seconds'
                    OR web_red_reads.http_status NOT BETWEEN 200 AND 299
                """).param(UUID.randomUUID()).param(run).param(actor).update();
    }

    public RedRead read(UUID run,long actor) {
        return db.sql("""
                SELECT q.id,q.requested_at,q.http_status,q.finished_at,
                       (SELECT e.id FROM events e WHERE e.training_session_id=r.session_id
                           AND e.collector_record_key='catalog-'||q.id::text) event_id,
                       (SELECT count(*) FROM events e WHERE e.practice_run_id=r.id AND e.data->>'origin'='SYNTHETIC') simulation_events
                FROM web_red_reads q JOIN training_practice_runs r ON r.id=q.run_id WHERE q.run_id=? AND q.actor_id=?
                """).param(run).param(actor).query(RedRead.class).optional().orElse(null);
    }

    public List<ReadJob> pending(UUID session) {
        return db.sql("""
                SELECT q.id FROM web_red_reads q JOIN training_practice_runs r ON r.id=q.run_id
                JOIN training_lab_sessions l ON l.id=r.session_id JOIN assessments a ON a.id=l.assessment_id
                JOIN exercises e ON e.id=a.exercise_id
                WHERE l.id=? AND l.desired_running AND e.status='RUNNING' AND r.state='APPROVED'
                    AND q.finished_at IS NULL AND q.requested_at > now()-interval '30 seconds'
                    AND EXISTS (SELECT FROM exercise_participants p WHERE p.exercise_id=e.id
                        AND p.user_id=q.actor_id AND p.role='RED' AND p.team_id=r.red_team_id)
                ORDER BY q.requested_at LIMIT 4
                """).param(session).query(ReadJob.class).list();
    }

    public void complete(UUID session,UUID request,int status) {
        db.sql("""
                UPDATE web_red_reads q SET http_status=?,finished_at=clock_timestamp()
                FROM training_practice_runs r WHERE q.id=? AND q.run_id=r.id AND r.session_id=? AND q.finished_at IS NULL
                """).param(status).param(request).param(session).update();
    }

    public List<Milestone> timeline(UUID run) {
        return db.sql("""
                SELECT milestone.kind,milestone.at FROM training_practice_runs r
                CROSS JOIN LATERAL (VALUES
                    ('ACTIVATED',r.activated_at),
                    ('DETECTED',(SELECT min(detected_at) FROM security_alerts WHERE practice_run_id=r.id)),
                    ('ACKNOWLEDGED',r.acknowledged_at),
                    ('SUBMITTED',(SELECT min(submitted_at) FROM practice_submissions WHERE run_id=r.id)),
                    ('PUBLISHED',(SELECT a.reviewed_at FROM training_lab_sessions l JOIN assessments a ON a.id=l.assessment_id
                                  WHERE l.id=r.session_id AND r.state='PUBLISHED'))
                ) milestone(kind,at) WHERE r.id=? AND milestone.at IS NOT NULL ORDER BY milestone.at
                """).param(run).query(Milestone.class).list();
    }

    public List<Note> notes(UUID run,Long actor,boolean staff) {
        return db.sql("""
                SELECT n.actor_id,u.username author,n.milestone,n.note,n.updated_at,n.submitted_at
                FROM web_observation_notes n JOIN users u ON u.id=n.actor_id
                WHERE n.run_id=? AND ((? AND n.submitted_at IS NOT NULL) OR n.actor_id=CAST(? AS bigint))
                ORDER BY n.updated_at DESC
                """).param(run).param(staff).param(actor).query(Note.class).list();
    }

    public void save(UUID run,long actor,NoteInput input,boolean submit) {
        db.sql("""
                INSERT INTO web_observation_notes(run_id,actor_id,milestone,note,submitted_at)
                VALUES (?,?,?,?,CASE WHEN ? THEN clock_timestamp() END)
                ON CONFLICT(run_id,actor_id) DO UPDATE SET milestone=excluded.milestone,note=excluded.note,
                    updated_at=clock_timestamp(),submitted_at=excluded.submitted_at
                WHERE web_observation_notes.submitted_at IS NULL
                """).param(run).param(actor).param(input.milestone()).param(input.note().trim()).param(submit).update();
    }
}
