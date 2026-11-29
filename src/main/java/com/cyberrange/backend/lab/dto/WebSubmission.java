package com.cyberrange.backend.lab.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import com.cyberrange.backend.lab.dto.WebPractice.Alert;
import com.cyberrange.backend.lab.dto.WebPractice.Draft;
import com.cyberrange.backend.lab.dto.WebPractice.Item;
import com.cyberrange.backend.lab.dto.WebPractice.Task;
import com.cyberrange.backend.lab.dto.WebLabRuntime.Session;

public final class WebSubmission {
    private WebSubmission() {}

    public record Review(@Size(max=2000) String comment, @DecimalMin("0") @Digits(integer=3,fraction=2) BigDecimal points,
                         @Positive Integer version) {}

    public record Grade(long scoreId, String task, String criterion, BigDecimal maximum, BigDecimal awarded,
                        String source, String reason, List<Long> evidenceIds) {}

    public record SubmissionEvidence(long id, String type, String verification, int version, long reportId,
                                     OffsetDateTime recordedAt, List<Long> selectedEvents) {}

    public record Detail(Item run, Session lab, Draft draft, List<Task> tasks, List<Alert> alerts,
                         List<SubmissionEvidence> evidence,
                         List<Grade> grades, BigDecimal raw, BigDecimal maximum, BigDecimal normalized,
                         int version, OffsetDateTime submittedAt, String feedback, Long studentDetectionSeconds,
                         Long responseSeconds, int reportFieldsComplete, int reportFieldsTotal) {}
}
