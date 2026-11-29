package com.cyberrange.backend.event.service;

import com.cyberrange.backend.assessment.service.*;
import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.event.dto.WebLogRecord;
import com.cyberrange.backend.lab.dto.WebPractice.*;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Health;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Heartbeat;
import com.cyberrange.backend.lab.dto.WebSubmission.Review;
import com.cyberrange.backend.lab.repository.*;
import com.cyberrange.backend.lab.service.WebPracticeService;
import com.cyberrange.backend.lab.service.WebStudentWorkService;
import com.cyberrange.backend.lab.dto.WebStudentWork.NoteInput;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@EnabledIfEnvironmentVariable(named="DATABASE_URL",matches="jdbc:postgresql://127\\.0\\.0\\.1:(?:55439|55440|55840)/cyber_range_test")
class WebPracticeIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcClient db;
    @Autowired AssessmentService assessments;
    @Autowired AutomatedScoringService scoring;
    @Autowired WebPracticeService practice;
    @Autowired WebStudentWorkService studentWork;
    @Autowired WebStudentWorkRepository studentWorkRepository;
    @Autowired WebPracticeRepository runs;
    @Autowired WebSessionRepository sessions;
    @Autowired WebObservationService collector;
    @Autowired WebSubmissionService submissions;

    @ParameterizedTest
    @CsvSource({"ALL,25.00","PARTIAL,20.00","WRONG,10.00"})
    void scoresOnlySubmittedVersionAndPreservesPublishedReview(String choice,BigDecimal expected) {
        long exercise=db.sql("""
                INSERT INTO exercises(scenario_id,cyber_range_id,name,status)
                SELECT s.id,c.id,'Web transaction test','CREATED' FROM scenarios s CROSS JOIN cyber_ranges c
                WHERE s.type='WEB_ATTACK' AND c.name='Web Training Range' RETURNING id
                """).query(Long.class).single();
        long staff=db.sql("SELECT id FROM users WHERE username='ssh-fixture-admin'").query(Long.class).single();
        long blueTeam=db.sql("INSERT INTO teams(name) VALUES ('Web test BLUE') RETURNING id").query(Long.class).single();
        long redTeam=db.sql("INSERT INTO teams(name) VALUES ('Web test RED') RETURNING id").query(Long.class).single();
        long blue=learner("BLUE",exercise,blueTeam);
        long red=learner("RED",exercise,redTeam);
        long assessment=assessments.initializeAssessments(exercise,blueTeam).getFirst().id();
        var session=practice.start(assessment);
        assertFalse(session.ready());
        sessions.heartbeat(session.id(),new Heartbeat("RUNNING",new Health(true,true,true,true,true,true,true,null)));
        db.sql("UPDATE exercises SET status='RUNNING' WHERE id=?").param(exercise).update();
        UUID run=practice.approve(assessment,new Approval(session.id(),redTeam),staff);
        assertFalse(sessions.jobs().stream().anyMatch(j->run.equals(j.runId())));
        practice.action(run,red,"probe");
        var connection=runs.connection(run);
        sessions.jobs().stream().filter(j->j.id().equals(session.id()) && connection.request().equals(j.connectionRequest())).findFirst().orElseThrow();
        runs.recordProbe(session.id(),connection.request(),true);
        assertThrows(BusinessException.class,()->practice.action(run,red,"activate"));
        var read=studentWork.read(run,red,true);
        assertEquals(read.id(),studentWork.read(run,red,true).id());
        studentWorkRepository.complete(session.id(),read.id(),200);
        assertThrows(BusinessException.class,()->practice.action(run,red,"activate"));
        collector.ingest(session.id(),List.of(new WebLogRecord("catalog-"+read.id(),"ACCESS",OffsetDateTime.now().minusSeconds(1),
                "/catalog","GET",200,"OBSERVED","127.0.0.1","Training Portal",null)));
        assertNotNull(studentWork.read(run,red,false).eventId());
        practice.action(run,red,"activate");
        long white=learner("WHITE",exercise,blueTeam);
        var note=new NoteInput("ACTIVATED","Observed the controlled scenario start.");
        assertThrows(AccessDeniedException.class,()->studentWork.save(run,red,note,false));
        assertThrows(AccessDeniedException.class,()->submissions.result(run,white,false));
        assertNull(practice.workspace(run,white,false).draft());
        assertNull(studentWork.save(run,white,note,false).notes().getFirst().submittedAt());
        assertTrue(studentWork.observation(run,staff,true).notes().isEmpty());
        assertNotNull(studentWork.save(run,white,note,true).notes().getFirst().submittedAt());
        assertThrows(BusinessException.class,()->studentWork.save(run,white,note,false));
        assertEquals(note.note(),studentWork.save(run,white,new NoteInput("ACTIVATED","Changed"),true).notes().getFirst().note());
        assertEquals(1,studentWork.observation(run,staff,true).notes().size());
        var start=OffsetDateTime.now().minusSeconds(4);
        var records=new ArrayList<WebLogRecord>();
        records.add(new WebLogRecord("service","ACCESS",start,"/health","GET",200,"OBSERVED","127.0.0.1","Training Portal",null));
        for(int i=0;i<3;i++) records.add(new WebLogRecord("row-"+i,i==1?"APPLICATION":"ACCESS",start.plusSeconds(i),"/training/reports",
                "GET",403,"SYNTHETIC","192.0.2.25","Training Portal",run));
        collector.ingest(session.id(),records);
        collector.ingest(session.id(),records);
        assertEquals(1,runs.alerts(run).size());
        var logs=practice.logs(run,blue,false,0,new LogFilter(null,null,null,null,null));
        assertEquals(5,logs.size());
        var reference=logs.stream().filter(l->l.alertId()!=null).map(Log::id).toList();
        long noise=logs.stream().filter(l->l.alertId()==null).findFirst().orElseThrow().id();
        List<Long> selected=switch(choice) {
            case "ALL" -> reference;
            case "PARTIAL" -> List.of(reference.get(0),reference.get(1),noise);
            default -> List.of(noise);
        };
        practice.action(run,blue,"acknowledge");
        Draft draft=new Draft(selected,"WRONG".equals(choice)?"NORMAL":"ACCESS_ANOMALY","Training Portal","Investigation",
                "Incident","Timeline","Conclusion","Recommendations");
        practice.draft(run,blue,draft);
        submissions.submit(run,blue,draft);
        submissions.submit(run,blue,draft);
        assertEquals(1,submissions.result(run,blue,false).version());
        var submitted=submissions.result(run,blue,false);
        assertNull(submitted.raw());
        assertEquals(2,submitted.evidence().size());
        assertTrue(submitted.evidence().stream().allMatch(e -> e.version()==1 && e.selectedEvents().equals(selected)));
        submissions.review(run,staff,"return",new Review("Please revise",null,1));
        submissions.submit(run,blue,draft);
        assertThrows(BusinessException.class,()->submissions.review(run,staff,"publish",new Review(null,null,2)));
        submissions.review(run,staff,"confirm",new Review("Reviewed report",BigDecimal.TEN,2));
        scoring.evaluate(assessment);
        var manualGrade=submissions.result(run,staff,true).grades().stream()
                .filter(grade->"MANUAL".equals(grade.source())).findFirst().orElseThrow();
        assertEquals(0,BigDecimal.TEN.compareTo(manualGrade.awarded()));
        submissions.review(run,staff,"publish",new Review(null,null,2));
        assertThrows(BusinessException.class,()->submissions.review(run,staff,"return",new Review("Late review",null,2)));
        scoring.evaluate(assessment);
        var result=submissions.result(run,blue,false);
        assertEquals(0,expected.compareTo(result.raw()));
        assertEquals(0,expected.multiply(BigDecimal.valueOf(4)).compareTo(result.normalized()));
        assertEquals(2,result.version());
        assertEquals(2,db.sql("SELECT count(*) FROM practice_submissions WHERE run_id=?").param(run).query(Integer.class).single());
    }
    @Test
    void enforcesRoleMembershipAndProbeThroughHttp() throws Exception {
        long exercise=db.sql("""
                INSERT INTO exercises(scenario_id,cyber_range_id,name,status)
                SELECT s.id,c.id,'Web access control test','CREATED' FROM scenarios s CROSS JOIN cyber_ranges c
                WHERE s.type='WEB_ATTACK' AND c.name='Web Training Range' RETURNING id
                """).query(Long.class).single();
        long blueTeam=db.sql("INSERT INTO teams(name) VALUES ('Web HTTP Blue') RETURNING id").query(Long.class).single();
        long redTeam=db.sql("INSERT INTO teams(name) VALUES ('Web HTTP Red') RETURNING id").query(Long.class).single();
        long blue=learner("BLUE",exercise,blueTeam);
        long red=learner("RED",exercise,redTeam);
        long staff=db.sql("SELECT id FROM users WHERE username='ssh-fixture-admin'").query(Long.class).single();
        long assessment=assessments.initializeAssessments(exercise,blueTeam).getFirst().id();
        var session=practice.start(assessment);
        sessions.heartbeat(session.id(),new Heartbeat("RUNNING",new Health(true,true,true,true,true,true,true,null)));
        db.sql("UPDATE exercises SET status='RUNNING' WHERE id=?").param(exercise).update();
        String assignments="/api/v1/web-practice";
        String overview=assignments+"/assignments";
        for (long actor : List.of(blue,red)) {
            mvc.perform(get(overview).with(student(actor))).andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].labStatus").value("READY"))
                    .andExpect(jsonPath("$.data[0].runId").doesNotExist())
                    .andExpect(jsonPath("$.data[0].canEnter").value(false));
        }
        mvc.perform(get(overview).with(student(staff))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
        mvc.perform(get(assignments).with(student(blue))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
        mvc.perform(get(assignments).with(student(red))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());

        String approvalPath="/api/v1/assessments/"+assessment+"/web-practice";
        String approvalBody=String.format("{\"sessionId\":\"%s\",\"redTeamId\":%d}",session.id(),redTeam);
        mvc.perform(post(approvalPath).with(student(blue)).contentType("application/json").content(approvalBody))
                .andExpect(status().isForbidden());
        var instructor=jwt().jwt(j->j.subject(Long.toString(staff)).claim("role","INSTRUCTOR"))
                .authorities(new SimpleGrantedAuthority("ROLE_INSTRUCTOR"));
        String wrongSession=String.format("{\"sessionId\":\"%s\",\"redTeamId\":%d}",UUID.randomUUID(),redTeam);
        mvc.perform(post(approvalPath).with(instructor).contentType("application/json").content(wrongSession))
                .andExpect(status().isConflict());
        String wrongTeam=String.format("{\"sessionId\":\"%s\",\"redTeamId\":%d}",session.id(),blueTeam);
        mvc.perform(post(approvalPath).with(instructor).contentType("application/json").content(wrongTeam))
                .andExpect(status().isConflict());
        mvc.perform(post(approvalPath).with(instructor).contentType("application/json").content(approvalBody))
                .andExpect(status().isOk());
        UUID run=runs.assessmentRuns(assessment).getFirst().id();
        String path=assignments+"/"+run;
        mvc.perform(get(overview).with(student(blue))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].role").value("BLUE"))
                .andExpect(jsonPath("$.data[0].runId").value(run.toString()))
                .andExpect(jsonPath("$.data[0].canEnter").value(true));
        mvc.perform(get(overview).with(student(red))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].role").value("RED"))
                .andExpect(jsonPath("$.data[0].runId").value(run.toString()));
        long otherRedTeam=db.sql("INSERT INTO teams(name) VALUES ('Web HTTP Other Red') RETURNING id").query(Long.class).single();
        db.sql("INSERT INTO exercise_participants(exercise_id,user_id,team_id,role) VALUES (?,?,?,'RED')")
                .param(exercise).param(staff).param(otherRedTeam).update();
        mvc.perform(get(overview).with(student(staff))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].runId").doesNotExist());
        db.sql("DELETE FROM exercise_participants WHERE exercise_id=? AND user_id=?").param(exercise).param(staff).update();
        mvc.perform(get(assignments).with(student(blue))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(run.toString()))
                .andExpect(jsonPath("$.data[0].role").value("BLUE"));
        mvc.perform(get(assignments).with(student(red))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(run.toString()))
                .andExpect(jsonPath("$.data[0].role").value("RED"));
        mvc.perform(get(assignments).with(student(staff))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        mvc.perform(get(path).with(student(staff))).andExpect(status().isForbidden());
        mvc.perform(get(path+"/logs").with(student(red))).andExpect(status().isForbidden());
        mvc.perform(post(path+"/activate").with(student(blue))).andExpect(status().isForbidden());
        mvc.perform(post(path+"/activate").with(student(red))).andExpect(status().isConflict());
        mvc.perform(post(path+"/probe").with(student(red))).andExpect(status().isOk());
        mvc.perform(post(path+"/review/publish").contentType("application/json").content("{\"version\":1}")
                .with(student(blue))).andExpect(status().isForbidden());
        mvc.perform(get(path+"/logs").with(student(blue))).andExpect(status().isOk());
        assertNull(runs.get(run,red,false,false).activatedAt());
        db.sql("UPDATE training_lab_sessions SET heartbeat_at=now()-interval '31 seconds' WHERE id=?").param(session.id()).update();
        mvc.perform(get(overview).with(student(blue))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].labStatus").value("NOT_READY"))
                .andExpect(jsonPath("$.data[0].canEnter").value(false));
        practice.stop(assessment);
        sessions.heartbeat(session.id(),new Heartbeat("STOPPED",new Health(false,false,false,false,false,false,false,null)));
        mvc.perform(get(overview).with(student(red))).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].labStatus").value("STOPPED"))
                .andExpect(jsonPath("$.data[0].runId").value(run.toString()))
                .andExpect(jsonPath("$.data[0].canEnter").value(false));
    }

    private org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor student(long id) {
        return jwt().jwt(j->j.subject(Long.toString(id)).claim("role","STUDENT"))
                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"));
    }

    private long learner(String role,long exercise,long team) {
        long id=db.sql("""
                INSERT INTO users(role_id,username,email,password_hash,full_name)
                SELECT role_id,?,?,'disabled-test-login',? FROM users WHERE username='ssh-fixture-admin' RETURNING id
                """).param("web-test-"+role).param("web-"+role+"@example.invalid").param(role).query(Long.class).single();
        db.sql("INSERT INTO exercise_participants(exercise_id,user_id,team_id,role) VALUES (?,?,?,?)")
                .param(exercise).param(id).param(team).param(role).update();
        return id;
    }
}
