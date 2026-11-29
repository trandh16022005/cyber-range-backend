package com.cyberrange.backend.assessment.service;

import com.cyberrange.backend.common.exception.BusinessException;

public final class SubmissionReviewPolicy {
    private SubmissionReviewPolicy() {}
    public static void requireVersion(Integer confirmed, int current) {
        if (current < 1 || confirmed == null || confirmed != current) {
            throw new BusinessException("Cần xác nhận đúng phiên bản của bài nộp hiện tại.");
        }
    }
}
