package com.cyberrange.backend.exercise.sshinteractive;

import java.util.List;
import java.util.Objects;

public record SshDefensiveCase(

        String code,

        String title,

        SshDefensiveCaseCategory category,

        String description,

        List<String> learningObjectives,

        List<String> reviewCriteria

) {

    public SshDefensiveCase {

        Objects.requireNonNull(code);
        Objects.requireNonNull(title);
        Objects.requireNonNull(category);
        Objects.requireNonNull(description);

        learningObjectives =
                List.copyOf(learningObjectives);

        reviewCriteria =
                List.copyOf(reviewCriteria);

        if (code.isBlank()
                || title.isBlank()
                || description.isBlank()
                || learningObjectives.isEmpty()
                || reviewCriteria.isEmpty()) {

            throw new IllegalArgumentException(
                    "Incomplete defensive case definition"
            );
        }
    }
}
