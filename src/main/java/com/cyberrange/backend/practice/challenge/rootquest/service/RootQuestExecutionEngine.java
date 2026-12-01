package com.cyberrange.backend.practice.challenge.rootquest.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.practice.challenge.rootquest.data.RootQuestData;
import com.cyberrange.backend.practice.challenge.rootquest.data.RootQuestSteps;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestAction;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestExecutionResult;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestSession;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestStage;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestStep;
import com.cyberrange.backend.practice.challenge.rootquest.model.TerminalHistoryEntry;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class RootQuestExecutionEngine {

    private static final int MAX_HISTORY_ENTRIES = 200;

    public RootQuestExecutionResult execute(
            RootQuestSession session,
            String actionId
    ) {

        if (session.stage() != RootQuestStage.IN_PROGRESS) {

            throw new BusinessException(
                    "RootQuest execution is not available "
                            + "in the current stage."
            );
        }

        RootQuestStep step = RootQuestSteps
                .find(session.currentStep())
                .orElseThrow(() ->
                        new BusinessException(
                                "Invalid RootQuest step."
                        )
                );

        RootQuestAction selectedAction = step.actions()
                .stream()
                .filter(action ->
                        action.id().equals(actionId)
                )
                .findFirst()
                .orElseThrow(() ->
                        new BusinessException(
                                "Action is not available "
                                        + "for the current step."
                        )
                );

        boolean successful =
                step.expectedActionId().equals(actionId);

        int nextStep = session.currentStep();

        RootQuestStage nextStage = session.stage();

        String output;

        if (successful) {

            output = step.successOutput();

            if (nextStep == RootQuestData.TOTAL_STEPS) {

                nextStage = RootQuestStage.ROOT_ACCESS;

            } else {

                nextStep++;
            }

        } else {

            output = """
                    [SIM] Checkpoint not completed.
                    Select another available action.
                    """.strip();
        }

        List<TerminalHistoryEntry> history =
                new ArrayList<>(session.history());

        long nextSequence = history.isEmpty()
                ? 1
                : history.getLast().sequence() + 1;

        String prompt =
                "student@"
                        + RootQuestData.HOSTNAME
                        + ":"
                        + session.currentDirectory()
                        + "$";

        history.add(
                new TerminalHistoryEntry(
                        nextSequence,
                        prompt,
                        selectedAction.label(),
                        output,
                        successful,
                        Instant.now()
                )
        );

        if (history.size() > MAX_HISTORY_ENTRIES) {

            history = new ArrayList<>(
                    history.subList(
                            history.size() - MAX_HISTORY_ENTRIES,
                            history.size()
                    )
            );
        }

        RootQuestSession updatedSession =
                new RootQuestSession(
                        session.schemaVersion(),
                        nextStage,
                        nextStep,
                        session.currentDirectory(),
                        history,
                        session.revealedHints(),
                        session.revision() + 1
                );

        return new RootQuestExecutionResult(
                successful,
                output,
                updatedSession
        );
    }
}