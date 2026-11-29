package com.cyberrange.backend.lab.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.lab.dto.WebPractice.*;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Session;
import com.cyberrange.backend.lab.repository.WebPracticeRepository;
import com.cyberrange.backend.lab.repository.WebSessionRepository;
import com.cyberrange.backend.lab.repository.WebStudentWorkRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class WebPracticeService {
    private final WebPracticeRepository runs;
    private final WebSessionRepository labs;
    private final WebStudentWorkRepository work;
    public WebPracticeService(WebPracticeRepository runs, WebSessionRepository labs, WebStudentWorkRepository work) {
        this.runs=runs;
        this.labs=labs;
        this.work=work;
    }
    public Session start(long assessment) {
        labs.lockAssessment(assessment);
        Session current=labs.latest(assessment);
        if(current==null || current.status().equals("STOPPED")) {
            if(runs.hasSubmission(assessment)) throw new BusinessException("Assessment đã có bài nộp. Hãy xử lý bài này trước; lượt mới cần Assessment mới.");
            labs.start(assessment);
        }
        return labs.latest(assessment);
    }
    public void stop(long assessment) {
        labs.lockAssessment(assessment);
        labs.stop(assessment);
    }
    public UUID approve(long assessment, Approval request,long actor) {
        labs.lockAssessment(assessment);
        runs.requireRunning(assessment);
        ready(assessment,request.sessionId());
        return runs.approve(assessment,request,actor);
    }
    private void ready(long assessment,UUID id) {
        Session session=labs.latest(assessment);
        if(session==null || !session.id().equals(id) || !session.ready())
            throw new BusinessException("Phiên Lab của Assessment chưa READY.");
    }
    @Transactional(readOnly = true)
    public List<Assignment> assignments(long actor) {
        return runs.assignments(actor).stream().map(this::describeAssignment).toList();
    }

    private Assignment describeAssignment(WebPracticeRepository.AssignmentRow row) {
        String status=row.status();
        String exerciseStatus=row.exerciseStatus();
        String runState=row.runState();
        UUID runId=row.runId();
        boolean ready=Session.isReady(status,row.desiredRunning(),row.heartbeatFresh(),row.health());
        String labStatus=ready ? "READY" : status==null ? "NOT_STARTED"
                : "RUNNING".equals(status) ? row.desiredRunning() ? "NOT_READY" : "STOPPING" : status;
        boolean reviewOnly="PUBLISHED".equals(runState) || Set.of("STOPPED","COMPLETED","CANCELLED").contains(exerciseStatus);
        boolean canEnter=runId!=null && ready && "RUNNING".equals(exerciseStatus) && !reviewOnly;
        String reason;
        if (reviewOnly) reason="Lượt đã kết thúc. Bạn có thể xem lại nếu lượt đã được duyệt.";
        else if (!row.hasAssessment()) reason="Chờ giảng viên khởi tạo Assessment cho đội BLUE.";
        else if (status==null) reason="Chờ giảng viên khởi động Web Lab.";
        else if ("STOPPED".equals(labStatus)) reason="Web Lab đã dừng.";
        else if ("STOPPING".equals(labStatus)) reason="Web Lab đang dừng.";
        else if (!ready) reason="Chờ Web Lab đạt READY.";
        else if (!"RUNNING".equals(exerciseStatus)) reason="Chờ giảng viên chuyển Exercise sang RUNNING.";
        else if (runId==null) reason="Chờ giảng viên duyệt lượt cho đội của bạn.";
        else reason=null;
        return new Assignment(row.exerciseId(),row.exercise(),row.scenario(),row.role(),row.team(),
                exerciseStatus,labStatus,runId,runState,reason,canEnter);
    }

    public Workspace workspace(UUID id,long actor,boolean staff) {
        Item run=runs.get(id,actor,staff,false);
        Session session=labs.latest(run.assessmentId());
        boolean blueData=staff || "BLUE".equals(run.role());
        return new Workspace(run,session!=null && session.id().equals(run.sessionId())?session:null,
                "WHITE".equals(run.role())?null:runs.connection(id),
                blueData?runs.tasks(run.assessmentId()):List.of(),blueData?runs.alerts(id):List.of(),blueData?runs.draft(id):null);
    }
    public void action(UUID id,long actor,String action) {
        Item run=runs.get(id,actor,false,true);
        runs.requireRunning(run.assessmentId());
        ready(run.assessmentId(),run.sessionId());
        if(action.equals("acknowledge")) {
            role(run,"BLUE");
            active(run);
            runs.acknowledge(id,actor);
        } else {
            role(run,"RED");
            if(action.equals("activate") && run.state().equals("ACTIVE")) return;
            if(!run.state().equals("APPROVED")) throw new BusinessException("Lượt phải đang chờ RED kích hoạt.");
            if(action.equals("probe")) runs.requestProbe(id,actor);
            else if(action.equals("activate")) {
                if (work.available()) {
                    var read=work.read(id,actor);
                    if (read==null || read.httpStatus()==null || read.httpStatus()!=200 || read.eventId()==null) {
                        throw new BusinessException("Đọc danh mục và đợi Collector xác nhận nhật ký trước khi kích hoạt.");
                    }
                }
                runs.activate(id,actor);
            }
            else throw new IllegalArgumentException("Unknown action");
        }
    }
    public void draft(UUID id,long actor,Draft draft) {
        Item run=runs.get(id,actor,false,true);
        role(run,"BLUE");
        active(run);
        runs.requireRunning(run.assessmentId());
        runs.save(id,draft);
    }
    public List<Log> logs(UUID id,long actor,boolean staff,int page,LogFilter filter) {
        Item run=runs.get(id,actor,staff,false);
        if(!staff && !"BLUE".equals(run.role())) throw new AccessDeniedException("Log dành cho đội điều tra.");
        if(page<0) throw new IllegalArgumentException("Invalid page");
        return runs.logs(run,page,filter);
    }
    private static void active(Item run) {
        if(!Set.of("ACTIVE","RETURNED").contains(run.state())) throw new BusinessException("Lượt chưa mở cho điều tra.");
    }
    public static void role(Item run,String expected) {
        if(!expected.equals(run.role())) throw new AccessDeniedException("Thao tác ngoài vai trò được phân công.");
    }
}
