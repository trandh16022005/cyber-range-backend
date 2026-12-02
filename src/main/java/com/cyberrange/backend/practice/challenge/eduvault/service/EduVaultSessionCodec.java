package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultSession;
import com.cyberrange.backend.practice.challenge.eduvault.model.EduVaultSessionStage;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
public class EduVaultSessionCodec {

    private static final Set<String> SESSION_FIELDS =
            Set.of(
                    "schemaVersion",
                    "stage",
                    "evidence",
                    "remediationStates",
                    "remediationAudit",
                    "verifiedMissions",
                    "revealedHints",
                    "revision"
            );

    private final JsonMapper jsonMapper;

    private final EduVaultSessionEngine sessionEngine =
            new EduVaultSessionEngine();

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public EduVaultSessionCodec(
            JsonMapper jsonMapper
    ) {

        this.jsonMapper = Objects.requireNonNull(
                jsonMapper,
                "JSON mapper is required."
        );
    }

    // =========================================================
    // ENCODE SESSION
    // =========================================================

    @SuppressWarnings("unchecked")
    public Map<String, Object> encode(
            EduVaultSession session
    ) {

        Objects.requireNonNull(
                session,
                "EduVault session is required."
        );

        sessionEngine.validateIntegrity(session);

        // Explicit persistence fields.
        // Never serialize the entire session directly.

        Map<String, Object> payload =
                new LinkedHashMap<>();

        payload.put(
                "schemaVersion",
                session.schemaVersion()
        );

        payload.put(
                "stage",
                session.stage().name()
        );

        payload.put(
                "evidence",
                session.evidence()
        );

        payload.put(
                "remediationStates",
                session.remediationStates()
        );

        payload.put(
                "remediationAudit",
                session.remediationAudit()
        );

        payload.put(
                "verifiedMissions",
                session.verifiedMissions()
        );

        payload.put(
                "revealedHints",
                session.revealedHints()
        );

        payload.put(
                "revision",
                session.revision()
        );

        Map<String, Object> encoded =
                jsonMapper.convertValue(
                        payload,
                        LinkedHashMap.class
                );

        validatePayload(encoded);

        return new LinkedHashMap<>(encoded);
    }

    // =========================================================
    // DECODE SESSION
    // =========================================================

    public EduVaultSession decode(
            Map<String, Object> data
    ) {

        validatePayload(data);

        EduVaultSession session =
                jsonMapper.convertValue(
                        new LinkedHashMap<>(data),
                        EduVaultSession.class
                );

        if (session == null) {

            throw new IllegalStateException(
                    "Unable to decode EduVault session."
            );
        }

        sessionEngine.validateIntegrity(session);

        return session;
    }

    // =========================================================
    // VALIDATE PAYLOAD
    // =========================================================

    private void validatePayload(
            Map<String, Object> data
    ) {

        if (data == null || data.isEmpty()) {

            throw new IllegalStateException(
                    "EduVault session data is missing."
            );
        }

        // Reject both missing and unexpected fields.

        if (!SESSION_FIELDS.equals(data.keySet())) {

            throw new IllegalStateException(
                    "Invalid EduVault session fields."
            );
        }

        for (String field : SESSION_FIELDS) {

            if (data.get(field) == null) {

                throw new IllegalStateException(
                        "Missing EduVault session field: "
                                + field
                );
            }
        }

        // Validate schema version before conversion.

        long schemaVersion = requireInteger(
                data.get("schemaVersion"),
                "schemaVersion"
        );

        if (schemaVersion
                != EduVaultSession.SCHEMA_VERSION) {

            throw new IllegalStateException(
                    "Unsupported EduVault session version."
            );
        }

        // Validate revision before Jackson can coerce it.

        long revision = requireInteger(
                data.get("revision"),
                "revision"
        );

        if (revision < 0) {

            throw new IllegalStateException(
                    "Invalid EduVault session revision."
            );
        }

        // Validate session stage.

        Object stageValue = data.get("stage");

        if (!(stageValue instanceof String stage)) {

            throw new IllegalStateException(
                    "Invalid EduVault session stage."
            );
        }

        try {

            EduVaultSessionStage.valueOf(stage);

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    "Unknown EduVault session stage.",
                    exception
            );
        }

        // Validate collection fields.

        requireList(data, "evidence");

        requireList(data, "remediationStates");

        requireList(data, "remediationAudit");

        requireList(data, "verifiedMissions");

        requireList(data, "revealedHints");
    }

    // =========================================================
    // STRICT INTEGER VALIDATION
    // =========================================================

    private long requireInteger(
            Object value,
            String field
    ) {

        if (!(value instanceof Number number)) {

            throw new IllegalStateException(
                    "Invalid numeric field: " + field
            );
        }

        try {

            return new BigDecimal(
                    number.toString()
            ).longValueExact();

        } catch (
                ArithmeticException
                | NumberFormatException exception
        ) {

            throw new IllegalStateException(
                    "Invalid integer field: " + field,
                    exception
            );
        }
    }

    // =========================================================
    // LIST VALIDATION
    // =========================================================

    private void requireList(
            Map<String, Object> data,
            String field
    ) {

        if (!(data.get(field) instanceof List<?>)) {

            throw new IllegalStateException(
                    "Invalid session list: " + field
            );
        }
    }
}
