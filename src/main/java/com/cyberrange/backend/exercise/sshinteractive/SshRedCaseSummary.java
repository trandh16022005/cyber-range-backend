package com.cyberrange.backend.exercise.sshinteractive;

import java.util.List;

public record SshRedCaseSummary(

        String code,

        String title,

        String category,

        String description,

        List<String> learningObjectives

) {

    public SshRedCaseSummary {

        learningObjectives =
                List.copyOf(learningObjectives);
    }

    public static SshRedCaseSummary from(
            SshDefensiveCase item
    ) {

        return new SshRedCaseSummary(

                item.code(),

                item.title(),

                item.category().name(),

                item.description(),

                item.learningObjectives()
        );
    }
}
