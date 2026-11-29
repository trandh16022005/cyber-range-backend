package com.cyberrange.backend.lab.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ServiceUnavailableException;
import com.cyberrange.backend.lab.dto.WebStudentWork.*;
import com.cyberrange.backend.lab.repository.WebPracticeRepository;
import com.cyberrange.backend.lab.repository.WebSessionRepository;
import com.cyberrange.backend.lab.repository.WebStudentWorkRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WebStudentWorkService {
    private final WebPracticeRepository runs;
    private final WebSessionRepository sessions;
    private final WebStudentWorkRepository work;

    public WebStudentWorkService(WebPracticeRepository runs,WebSessionRepository sessions,WebStudentWorkRepository work) {
        this.runs=runs;
        this.sessions=sessions;
        this.work=work;
    }

    private void requireSchema() {
        if (!work.available()) throw new ServiceUnavailableException("Chức năng này cần migration 006.");
    }

    public RedRead read(UUID run,long actor,boolean enqueue) {
        var item=runs.get(run,actor,false,enqueue);
        WebPracticeService.role(item,"RED");
        requireSchema();
        if (enqueue) {
            runs.requireRunning(item.assessmentId());
            var session=sessions.latest(item.assessmentId());
            if (session==null || !session.id().equals(item.sessionId()) || !session.ready()
                    || !"APPROVED".equals(item.state()) || !work.freshProbe(run,actor)) {
                throw new BusinessException("Cần Lab READY và kết nối còn hiệu lực trước khi đọc danh mục.");
            }
            work.enqueue(run,actor);
        }
        return work.read(run,actor);
    }

    public Observation observation(UUID run,long actor,boolean staff) {
        var item=runs.get(run,actor,staff,false);
        if (!staff) WebPracticeService.role(item,"WHITE");
        requireSchema();
        return new Observation(work.timeline(run),work.notes(run,staff?null:actor,staff));
    }

    public Observation save(UUID run,long actor,NoteInput input,boolean submit) {
        WebPracticeService.role(runs.get(run,actor,false,true),"WHITE");
        requireSchema();
        var own=work.notes(run,actor,false);
        if (!own.isEmpty() && own.getFirst().submittedAt()!=null) {
            if (!submit) throw new BusinessException("Phiếu đã nộp.");
            return observation(run,actor,false);
        }
        if (submit && input.note().isBlank()) throw new BusinessException("Nhập nhận xét trước khi nộp.");
        if (work.timeline(run).stream().noneMatch(m->m.kind().equals(input.milestone()))) {
            throw new BusinessException("Chọn một mốc đã xuất hiện trong lượt.");
        }
        work.save(run,actor,input,submit);
        return observation(run,actor,false);
    }
}
