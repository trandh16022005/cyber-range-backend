package com.cyberrange.backend.practice.challenge.rootquest.service;

import com.cyberrange.backend.practice.challenge.rootquest.data.RootQuestData;
import com.cyberrange.backend.practice.challenge.rootquest.data.RootQuestSteps;
import com.cyberrange.backend.practice.challenge.rootquest.data.RootQuestRewardData;

import com.cyberrange.backend.practice.challenge.rootquest.dto.RevealedHint;
import com.cyberrange.backend.practice.challenge.rootquest.dto.RootQuestSessionResponse;

import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestSession;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestStage;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestStep;
import com.cyberrange.backend.practice.challenge.rootquest.model.VirtualPrivilege;

import com.cyberrange.backend.practice.entity.PracticeLabAttempt;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class RootQuestSessionMapper {

    public RootQuestSessionResponse toResponse(
            PracticeLabAttempt attempt,
            RootQuestSession session
    ) {

        VirtualPrivilege privilege =
                session.stage().hasVirtualRootAccess()
                        ? VirtualPrivilege.ROOT
                        : VirtualPrivilege.USER;

        RootQuestStep step = null;

        if (session.stage() == RootQuestStage.IN_PROGRESS) {

            step = RootQuestSteps
                    .find(session.currentStep())
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Invalid session step."
                            )
                    );
        }

        BigDecimal score =
                attempt == null || attempt.getScore() == null
                        ? BigDecimal.ZERO.setScale(2)
                        : attempt.getScore();

        BigDecimal maxScore =
                attempt == null
                        ? RootQuestData.MAX_SCORE
                        : attempt.getMaxScore();

        String prompt =
                privilege.getUsername()
                        + "@"
                        + RootQuestData.HOSTNAME
                        + ":"
                        + session.currentDirectory()
                        + privilege.getPromptSymbol();

        List<RevealedHint> hintContents =
                session.revealedHints()
                        .stream()
                        .map(number ->
                                new RevealedHint(
                                        number,
                                        RootQuestRewardData.hint(number)
                                )
                        )
                        .toList();

        boolean completed =
                attempt != null
                        && attempt.isCompleted()
                        && session.stage()
                        == RootQuestStage.COMPLETED;

        String writeup = completed
                ? RootQuestRewardData.writeup()
                : null;

        return new RootQuestSessionResponse(
                attempt == null ? null : attempt.getId(),
                session.revision(),
                session.stage(),
                privilege.getUsername(),
                privilege.getUid(),
                privilege.name(),
                session.currentDirectory(),
                prompt,
                session.currentStep(),
                RootQuestData.TOTAL_STEPS,
                step == null ? null : step.title(),
                step == null ? null : step.description(),
                step == null ? List.of() : step.actions(),
                session.history(),
                session.revealedHints(),
                session.stage()
                        == RootQuestStage.FLAG_DISCOVERED,
                score,
                maxScore,
                hintContents,
                writeup
        );
    }
}