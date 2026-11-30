package com.cyberrange.backend.practice.challenge.netwatch.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.practice.challenge.netwatch.data.NetWatchData;
import com.cyberrange.backend.practice.challenge.netwatch.dto.NetWatchResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.InvestigationRequest;
import com.cyberrange.backend.practice.challenge.netwatch.dto.InvestigationResponse;
import com.cyberrange.backend.practice.challenge.netwatch.dto.FlagSubmissionRequest;
import com.cyberrange.backend.practice.challenge.netwatch.dto.FlagSubmissionResponse;
import com.cyberrange.backend.practice.service.PracticeLabService;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class NetWatchService {

    private final PracticeLabService practiceLabService;

    public NetWatchService(
            PracticeLabService practiceLabService
    ) {
        this.practiceLabService = practiceLabService;
    }

    // ==================================================
    // CHALLENGE AVAILABILITY
    // ==================================================

    private void ensureChallengeAvailable() {

        practiceLabService.getLabBySlug(
                NetWatchData.LAB_SLUG
        );
    }

    // ==================================================
    // GET CHALLENGE
    // ==================================================

    public NetWatchResponse getChallenge() {

        ensureChallengeAvailable();

        return NetWatchData.getChallenge();
    }

    // ==================================================
    // GET HINT
    // ==================================================

    public String getHint(int number) {

        ensureChallengeAvailable();

        List<String> hints = NetWatchData.getHints();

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

        boolean correctAsset =
                NetWatchData.EXPECTED_ASSET_ID.equals(
                        request.assetId()
                );

        boolean correctConnection =
                NetWatchData.EXPECTED_CONNECTION_ID.equals(
                        request.connectionId()
                );

        boolean correctPacket =
                request.packetId() != null
                        && NetWatchData.EXPECTED_PACKET_IDS.contains(
                        request.packetId()
                );

        boolean correctAlert =
                NetWatchData.EXPECTED_ALERT_ID.equals(
                        request.alertId()
                );

        boolean correctClassification =
                NetWatchData.EXPECTED_CLASSIFICATION.equals(
                        request.incidentClassification()
                );

        boolean correct =
                correctAsset
                        && correctConnection
                        && correctPacket
                        && correctAlert
                        && correctClassification;

        if (!correct) {

            return new InvestigationResponse(
                    false,
                    "INCORRECT",
                    "Your selected evidence does not fully support "
                            + "the reported incident. Review the network "
                            + "records and corporate policy before "
                            + "trying again.",
                    null
            );
        }

        return new InvestigationResponse(
                true,
                "FLAG_UNLOCKED",
                "Your investigation correctly identifies the "
                        + "unauthorized outbound connection and "
                        + "its supporting evidence.",
                NetWatchData.FLAG
        );
    }

    // ==================================================
    // VERIFY FLAG
    // ==================================================

    public FlagSubmissionResponse submitFlag(
            FlagSubmissionRequest request
    ) {

        ensureChallengeAvailable();

        boolean correct = NetWatchData.FLAG.equals(
                request.flag()
        );

        if (!correct) {

            return new FlagSubmissionResponse(
                    false,
                    "INVALID_FLAG",
                    "Incorrect flag. Please try again.",
                    new BigDecimal("0.00"),
                    NetWatchData.MAX_SCORE,
                    null
            );
        }

        return new FlagSubmissionResponse(
                true,
                "COMPLETED",
                "Congratulations! You have successfully "
                        + "completed Operation NetWatch.",
                NetWatchData.MAX_SCORE,
                NetWatchData.MAX_SCORE,
                NetWatchData.WRITEUP
        );
    }
}