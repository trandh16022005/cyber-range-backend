package com.cyberrange.backend.practice.challenge.osivault.service;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionAnswer;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class OSIVaultAnswerMatcher {

    public boolean matchesSingle(
            OSIVaultMissionAnswer answer,
            String expectedId
    ) {

        return answer.selectedIds().size() == 1
                && Objects.equals(
                expectedId,
                answer.selectedIds().get(0)
        );
    }

    public boolean matchesMultiple(
            OSIVaultMissionAnswer answer,
            List<String> expectedIds
    ) {

        return answer.selectedIds().size()
                == expectedIds.size()
                && new HashSet<>(answer.selectedIds())
                .equals(new HashSet<>(expectedIds));
    }

    public boolean matchesOrder(
            OSIVaultMissionAnswer answer,
            List<String> expectedIds
    ) {

        return answer.orderedIds().equals(expectedIds);
    }

    public boolean matchesText(
            OSIVaultMissionAnswer answer,
            String expectedText
    ) {

        return Objects.equals(
                expectedText,
                answer.text()
        );
    }

    public boolean matchesBinary(
            OSIVaultMissionAnswer answer,
            String expectedBinary
    ) {

        String submitted = answer.text()
                .replaceAll("\\s+", "");

        return !submitted.isEmpty()
                && submitted.matches("[01]+")
                && submitted.equals(expectedBinary);
    }

    public boolean matchesFields(
            OSIVaultMissionAnswer answer,
            Map<String, String> expectedFields
    ) {

        return expectedFields.equals(answer.fields());
    }
}
