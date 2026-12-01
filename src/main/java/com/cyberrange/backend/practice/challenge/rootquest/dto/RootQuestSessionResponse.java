package com.cyberrange.backend.practice.challenge.rootquest.dto;

import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestAction;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestStage;
import com.cyberrange.backend.practice.challenge.rootquest.model.TerminalHistoryEntry;

import java.math.BigDecimal;
import java.util.List;

public record RootQuestSessionResponse(

        Long attemptId,

        long revision,

        RootQuestStage stage,

        String currentUser,

        int uid,

        String privilege,

        String currentDirectory,

        String prompt,

        int currentStep,

        int totalSteps,

        String stepTitle,

        String stepDescription,

        List<RootQuestAction> availableActions,

        List<TerminalHistoryEntry> history,

        List<Integer> revealedHints,

        boolean flagSubmissionEnabled,

        BigDecimal score,

        BigDecimal maxScore,

        List<RevealedHint> hintContents,

        String writeup
) {
}