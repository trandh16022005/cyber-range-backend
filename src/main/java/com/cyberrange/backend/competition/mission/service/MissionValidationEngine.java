package com.cyberrange.backend.competition.mission.service;

import com.cyberrange.backend.competition.mission.dto.*;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
public class MissionValidationEngine {

    public MissionValidationResult validate(
            MissionAnswerRequest answer,
            JsonNode expected
    ) {

        if (answer == null
                || expected == null
                || !expected.isObject()) {

            return rejected();
        }

        if (answer.recordId() == null
                || answer.category() == null
                || answer.justification() == null) {

            return rejected();
        }

        String expectedRecord =
                expected.path("recordId").asText();

        String expectedCategory =
                expected.path("category").asText();

        int minimumLength = expected
                .path("minimumJustificationLength")
                .asInt(30);

        boolean correctRecord =
                expectedRecord.equals(
                        answer.recordId().trim());

        boolean correctCategory =
                expectedCategory.equalsIgnoreCase(
                        answer.category().trim());

        boolean validJustification =
                answer.justification().trim().length()
                        >= minimumLength
                && answer.justification().length() <= 4000;

        if (!correctRecord
                || !correctCategory
                || !validJustification) {

            return rejected();
        }

        return new MissionValidationResult(
                true,
                "Structured answer validated. "
                + "Awaiting WHITE Team review."
        );
    }

    private MissionValidationResult rejected() {

        return new MissionValidationResult(
                false,
                "Answer validation failed. "
                + "Review the dataset and your findings."
        );
    }
}