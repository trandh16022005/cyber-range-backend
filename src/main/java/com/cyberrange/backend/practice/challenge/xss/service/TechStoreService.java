package com.cyberrange.backend.practice.challenge.xss.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.practice.challenge.xss.data.TechStoreData;
import com.cyberrange.backend.practice.challenge.xss.dto.TechStoreResponse;
import com.cyberrange.backend.practice.challenge.xss.dto.InvestigationRequest;
import com.cyberrange.backend.practice.challenge.xss.dto.InvestigationResponse;
import com.cyberrange.backend.practice.challenge.xss.dto.FlagSubmissionRequest;
import com.cyberrange.backend.practice.challenge.xss.dto.FlagSubmissionResponse;
import com.cyberrange.backend.practice.service.PracticeLabService;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TechStoreService {

    private final PracticeLabService practiceLabService;

    public TechStoreService(
            PracticeLabService practiceLabService
    ) {
        this.practiceLabService = practiceLabService;
    }

    // ==================================================
    // CHALLENGE AVAILABILITY
    // ==================================================

    private void ensureChallengeAvailable() {

        practiceLabService.getLabBySlug(
                TechStoreData.LAB_SLUG
        );
    }

    // ==================================================
    // GET CHALLENGE
    // ==================================================

    public TechStoreResponse getChallenge() {

        ensureChallengeAvailable();

        return TechStoreData.getChallenge();
    }

    // ==================================================
    // GET HINT
    // ==================================================

    public String getHint(int number) {

        ensureChallengeAvailable();

        List<String> hints = TechStoreData.getHints();

        if (number < 1 || number > hints.size()) {

            throw new BusinessException(
                    "Invalid hint number. Available hints: 1-"
                            + hints.size()
            );
        }

        return hints.get(number - 1);
    }

    // ==================================================
    // VERIFY INVESTIGATION
    // ==================================================

    public InvestigationResponse investigate(
            InvestigationRequest request
    ) {

        ensureChallengeAvailable();

        boolean correctIncident =
                TechStoreData.EXPECTED_INCIDENT_ID.equals(
                        request.incidentReportId()
                );

        boolean correctHttpRecord =
                TechStoreData.EXPECTED_HTTP_RECORD_ID.equals(
                        request.httpRecordId()
                );

        boolean correctSourceFile =
                TechStoreData.EXPECTED_SOURCE_FILE_ID.equals(
                        request.sourceFileId()
                );

        boolean correctRootCause =
                TechStoreData.EXPECTED_ROOT_CAUSE.equals(
                        request.rootCause()
                );

        boolean correct =
                correctIncident
                        && correctHttpRecord
                        && correctSourceFile
                        && correctRootCause;

        if (!correct) {

            return new InvestigationResponse(
                    false,
                    "INCORRECT",
                    "Your investigation is incorrect. "
                            + "Review the evidence and try again.",
                    null
            );
        }

        return new InvestigationResponse(
                true,
                "FLAG_UNLOCKED",
                "Investigation successful. "
                        + "You have unlocked the flag.",
                TechStoreData.FLAG
        );
    }

    // ==================================================
    // VERIFY FLAG
    // ==================================================

    public FlagSubmissionResponse submitFlag(
            FlagSubmissionRequest request
    ) {

        ensureChallengeAvailable();

        boolean correct = TechStoreData.FLAG.equals(
                request.flag()
        );

        if (!correct) {

            return new FlagSubmissionResponse(
                    false,
                    "INVALID_FLAG",
                    "Incorrect flag. Please try again.",
                    new BigDecimal("0.00"),
                    TechStoreData.MAX_SCORE,
                    null
            );
        }

        return new FlagSubmissionResponse(
                true,
                "COMPLETED",
                "Congratulations! "
                        + "Challenge completed successfully.",
                TechStoreData.MAX_SCORE,
                TechStoreData.MAX_SCORE,
                TechStoreData.WRITEUP
        );
    }
}