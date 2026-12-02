package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.util.Objects;

public record EduVaultValidationCheck(

        String checkCode,

        String actionCode,

        String title,

        String description,

        boolean passed,

        String message

) {

    public EduVaultValidationCheck {

        Objects.requireNonNull(checkCode);
        Objects.requireNonNull(actionCode);
        Objects.requireNonNull(title);
        Objects.requireNonNull(description);
        Objects.requireNonNull(message);
    }
}
