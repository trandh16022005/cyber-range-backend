package com.cyberrange.backend.practice.challenge.osivault.dto;

import com.cyberrange.backend.practice.challenge.osivault.model.OSIVaultMissionAnswer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

public final class OSIVaultFinalRequests {

    private OSIVaultFinalRequests() {
    }

    // ==================================================
    // REQUEST LIMITS
    // ==================================================

    public static final int MAX_RECORD_IDS = 256;

    public static final int MAX_RECORD_ID_LENGTH = 128;

    public static final int MAX_TEXT_LENGTH = 16384;

    public static final int MAX_FIELDS = 64;

    public static final int MAX_FIELD_NAME_LENGTH = 128;

    public static final int MAX_FIELD_VALUE_LENGTH = 16384;

    public static final int MAX_FLAG_LENGTH = 256;

    public static final int MIN_HINT_LEVEL = 1;

    public static final int MAX_HINT_LEVEL = 3;

    // ==================================================
    // FINAL PHASE ANSWER
    // ==================================================

    public record FinalAnswerRequest(

            @Size(max = MAX_RECORD_IDS)
            List<
                    @NotBlank
                    @Size(max = MAX_RECORD_ID_LENGTH)
                            String
                    > selectedIds,

            @Size(max = MAX_RECORD_IDS)
            List<
                    @NotBlank
                    @Size(max = MAX_RECORD_ID_LENGTH)
                            String
                    > orderedIds,

            @Size(max = MAX_TEXT_LENGTH)
            String text,

            @Size(max = MAX_FIELDS)
            Map<
                    @NotBlank
                    @Size(max = MAX_FIELD_NAME_LENGTH)
                            String,

                    @NotNull
                    @Size(max = MAX_FIELD_VALUE_LENGTH)
                            String
                    > fields

    ) {

        public OSIVaultMissionAnswer toModel() {

            return new OSIVaultMissionAnswer(

                    selectedIds == null
                            ? List.of()
                            : selectedIds,

                    orderedIds == null
                            ? List.of()
                            : orderedIds,

                    text == null
                            ? ""
                            : text,

                    fields == null
                            ? Map.of()
                            : fields
            );
        }
    }

    // ==================================================
    // FINAL PHASE SUBMISSION
    // ==================================================

    public record FinalPhaseSubmissionRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotNull
            @Valid
            FinalAnswerRequest answer

    ) {
    }

    // ==================================================
    // FINAL PHASE HINT
    // ==================================================

    public record FinalHintRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotNull
            @Min(MIN_HINT_LEVEL)
            @Max(MAX_HINT_LEVEL)
            Integer level

    ) {
    }

    // ==================================================
    // FINAL FLAG ISSUANCE
    // ==================================================

    public record FinalFlagIssueRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision

    ) {
    }

    // ==================================================
    // FINAL FLAG SUBMISSION
    // ==================================================

    public record FinalFlagSubmissionRequest(

            @NotNull
            @Positive
            Long attemptId,

            @NotNull
            @PositiveOrZero
            Long revision,

            @NotBlank
            @Size(max = MAX_FLAG_LENGTH)
            String flag

    ) {
    }
}
