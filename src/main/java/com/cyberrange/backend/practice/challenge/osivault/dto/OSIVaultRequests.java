package com.cyberrange.backend.practice.challenge.osivault.dto;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionAnswer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.Map;

public final class OSIVaultRequests {

    private OSIVaultRequests() {
    }

    // ==================================================
    // ATTEMPT REQUEST
    // ==================================================

    public record AttemptRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision

    ) {
    }

    // ==================================================
    // MISSION ANSWER
    // ==================================================

    public record MissionAnswerRequest(

            @Size(max = 256)
            List<
                    @NotBlank
                    @Size(max = 128)
                            String
                    > selectedIds,

            @Size(max = 256)
            List<
                    @NotBlank
                    @Size(max = 128)
                            String
                    > orderedIds,

            @Size(max = 16384)
            String text,

            @Size(max = 64)
            Map<
                    @NotBlank
                    @Size(max = 128)
                            String,

                    @NotNull
                    @Size(max = 16384)
                            String
                    > fields

    ) {

        public OSIVaultMissionAnswer toModel() {

            return new OSIVaultMissionAnswer(
                    selectedIds,
                    orderedIds,
                    text,
                    fields
            );
        }
    }

    // ==================================================
    // MISSION SUBMISSION
    // ==================================================

    public record MissionSubmissionRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotNull
            @Valid
            MissionAnswerRequest answer

    ) {
    }

    // ==================================================
    // HINT REQUEST
    // ==================================================

    public record HintRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotNull
            @Min(1)
            @Max(3)
            Integer level

    ) {
    }
}
