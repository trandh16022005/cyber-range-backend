package com.cyberrange.backend.practice.challenge.winwall;

import com.cyberrange.backend.practice.challenge.winwall.data.WinWallData;
import com.cyberrange.backend.practice.challenge.winwall.model.WinWallRule;
import com.cyberrange.backend.practice.challenge.winwall.model.WinWallSession;
import com.cyberrange.backend.practice.challenge.winwall.service.WinWallFlagService;
import com.cyberrange.backend.practice.challenge.winwall.service.WinWallSessionCodec;
import com.cyberrange.backend.practice.challenge.winwall.service.WinWallValidator;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WinWallCoreTest {

    private final WinWallFlagService flagService =
            new WinWallFlagService();

    private final WinWallSessionCodec codec =
            new WinWallSessionCodec(
                    JsonMapper.builder().build()
            );

    // ==========================================
    // INITIAL SESSION
    // ==========================================

    @Test
    void initialSessionHasCorrectVersion() {

        assertEquals(
                WinWallSession.SCHEMA_VERSION,
                WinWallSession.initial().schemaVersion()
        );
    }

    @Test
    void initialRevisionIsZero() {

        assertEquals(
                0L,
                WinWallSession.initial().revision()
        );
    }

    @Test
    void initialSessionHasThreeProfiles() {

        assertEquals(
                3,
                WinWallSession.initial().profiles().size()
        );
    }

    @Test
    void initialSessionHasThreeRules() {

        assertEquals(
                3,
                WinWallSession.initial().rules().size()
        );
    }

    @Test
    void initialHintIsHidden() {

        assertFalse(
                WinWallSession.initial().hintRevealed()
        );
    }

    @Test
    void initialConfigurationIsUnchecked() {

        assertFalse(
                WinWallSession.initial().configurationChecked()
        );
    }

    @Test
    void initialConfigurationDoesNotPass() {

        assertFalse(
                WinWallValidator.validate(
                        WinWallSession.initial()
                ).passed()
        );
    }

    @Test
    void validatorReturnsFourChecks() {

        assertEquals(
                4,
                WinWallValidator.validate(
                        WinWallSession.initial()
                ).checks().size()
        );
    }

    // ==========================================
    // SESSION REVISION
    // ==========================================

    @Test
    void configurationUpdateIncrementsRevision() {

        WinWallSession initial = WinWallSession.initial();

        WinWallSession updated =
                initial.updateConfiguration(
                        initial.profiles(),
                        initial.rules()
                );

        assertEquals(
                initial.revision() + 1,
                updated.revision()
        );
    }

    @Test
    void configurationUpdateInvalidatesCheck() {

        WinWallSession checked =
                WinWallSession.initial().markChecked(true);

        WinWallSession updated =
                checked.updateConfiguration(
                        checked.profiles(),
                        checked.rules()
                );

        assertFalse(updated.configurationChecked());
    }

    @Test
    void checkingIncrementsRevision() {

        WinWallSession initial = WinWallSession.initial();

        WinWallSession checked =
                initial.markChecked(false);

        assertEquals(
                initial.revision() + 1,
                checked.revision()
        );
    }

    @Test
    void revealingHintIncrementsRevision() {

        WinWallSession initial = WinWallSession.initial();

        WinWallSession updated = initial.revealHint();

        assertTrue(updated.hintRevealed());

        assertEquals(
                initial.revision() + 1,
                updated.revision()
        );
    }

    @Test
    void revealingHintTwiceIsIdempotent() {

        WinWallSession revealed =
                WinWallSession.initial().revealHint();

        assertEquals(
                revealed,
                revealed.revealHint()
        );
    }

    @Test
    void configurationUpdatePreservesHint() {

        WinWallSession revealed =
                WinWallSession.initial().revealHint();

        WinWallSession updated =
                revealed.updateConfiguration(
                        revealed.profiles(),
                        revealed.rules()
                );

        assertTrue(updated.hintRevealed());
    }

    @Test
    void sessionUpdatesDoNotModifyOriginalSession() {

        WinWallSession initial = WinWallSession.initial();

        WinWallSession updated = initial.revealHint();

        assertFalse(initial.hintRevealed());

        assertTrue(updated.hintRevealed());

        assertEquals(0L, initial.revision());
    }

    // ==========================================
    // MODEL VALIDATION
    // ==========================================

    @Test
    void unsupportedSchemaIsRejected() {

        WinWallSession initial = WinWallSession.initial();

        assertThrows(
                IllegalArgumentException.class,
                () -> new WinWallSession(
                        999,
                        0,
                        initial.profiles(),
                        initial.rules(),
                        false,
                        false
                )
        );
    }

    @Test
    void negativeRevisionIsRejected() {

        WinWallSession initial = WinWallSession.initial();

        assertThrows(
                IllegalArgumentException.class,
                () -> new WinWallSession(
                        WinWallSession.SCHEMA_VERSION,
                        -1,
                        initial.profiles(),
                        initial.rules(),
                        false,
                        false
                )
        );
    }

    @Test
    void missingProfilesAreRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new WinWallSession(
                        WinWallSession.SCHEMA_VERSION,
                        0,
                        Map.of(),
                        WinWallData.initialRules(),
                        false,
                        false
                )
        );
    }

    @Test
    void duplicateRuleIdsAreRejected() {

        WinWallSession initial = WinWallSession.initial();

        var rules = new ArrayList<>(initial.rules());

        rules.add(initial.rules().getFirst());

        assertThrows(
                IllegalArgumentException.class,
                () -> new WinWallSession(
                        WinWallSession.SCHEMA_VERSION,
                        0,
                        initial.profiles(),
                        rules,
                        false,
                        false
                )
        );
    }

    @Test
    void sessionRulesAreImmutable() {

        WinWallSession initial = WinWallSession.initial();

        assertThrows(
                UnsupportedOperationException.class,
                () -> initial.rules().clear()
        );
    }

    @Test
    void sessionProfilesAreImmutable() {

        WinWallSession initial = WinWallSession.initial();

        assertThrows(
                UnsupportedOperationException.class,
                () -> initial.profiles().clear()
        );
    }

    @Test
    void disablingRuleDoesNotModifyOriginalRule() {

        WinWallRule original =
                WinWallSession.initial().rules().getFirst();

        WinWallRule updated = original.withEnabled(false);

        assertTrue(original.enabled());

        assertFalse(updated.enabled());

        assertEquals(original.id(), updated.id());
    }

    // ==========================================
    // SESSION CODEC
    // ==========================================

    @Test
    void initialSessionRoundTrip() {

        WinWallSession original = WinWallSession.initial();

        WinWallSession decoded =
                codec.decode(codec.encode(original));

        assertEquals(original, decoded);
    }

    @Test
    void modifiedSessionRoundTrip() {

        WinWallSession original =
                WinWallSession.initial()
                        .revealHint()
                        .markChecked(false);

        assertEquals(
                original,
                codec.decode(codec.encode(original))
        );
    }

    @Test
    void emptySessionDataIsRejected() {

        assertThrows(
                IllegalStateException.class,
                () -> codec.decode(Map.of())
        );
    }

    @Test
    void nullSessionDataIsRejected() {

        assertThrows(
                IllegalStateException.class,
                () -> codec.decode(null)
        );
    }

    @Test
    void unsupportedStoredVersionIsRejected() {

        Map<String, Object> data =
                codec.encode(WinWallSession.initial());

        data.put("schemaVersion", 999);

        assertThrows(
                IllegalStateException.class,
                () -> codec.decode(data)
        );
    }

    @Test
    void encodedSessionDoesNotContainFlag() {

        Map<String, Object> data =
                codec.encode(WinWallSession.initial());

        assertFalse(data.containsKey("flag"));

        assertFalse(data.containsKey("flagDigest"));
    }

    // ==========================================
    // FLAG SERVICE
    // ==========================================

    @Test
    void generatedFlagHasExpectedFormat() {

        String flag = flagService.generateFlag();

        assertTrue(
                flag.matches(
                        "FLAG\\{WINWALL_[0-9a-f]{48}\\}"
                )
        );
    }

    @Test
    void generatedFlagsAreUniqueInSample() {

        Set<String> flags = new HashSet<>();

        for (int index = 0; index < 100; index++) {

            assertTrue(
                    flags.add(flagService.generateFlag())
            );
        }
    }

    @Test
    void correctFlagIsAccepted() {

        String flag = flagService.generateFlag();

        String digest =
                flagService.digest(5L, 100L, flag);

        assertTrue(
                flagService.verify(
                        5L,
                        100L,
                        flag,
                        digest
                )
        );
    }

    @Test
    void incorrectFlagIsRejected() {

        String digest = flagService.digest(
                5L,
                100L,
                flagService.generateFlag()
        );

        assertFalse(
                flagService.verify(
                        5L,
                        100L,
                        "INVALID_FLAG",
                        digest
                )
        );
    }

    @Test
    void flagIsBoundToUser() {

        String flag = flagService.generateFlag();

        String digest =
                flagService.digest(5L, 100L, flag);

        assertFalse(
                flagService.verify(
                        6L,
                        100L,
                        flag,
                        digest
                )
        );
    }

    @Test
    void flagIsBoundToAttempt() {

        String flag = flagService.generateFlag();

        String digest =
                flagService.digest(5L, 100L, flag);

        assertFalse(
                flagService.verify(
                        5L,
                        101L,
                        flag,
                        digest
                )
        );
    }

    @Test
    void missingDigestIsRejected() {

        assertFalse(
                flagService.verify(
                        5L,
                        100L,
                        flagService.generateFlag(),
                        null
                )
        );
    }

    @Test
    void nullFlagIsRejected() {

        assertFalse(
                flagService.verify(
                        5L,
                        100L,
                        null,
                        "digest"
                )
        );
    }

    @Test
    void oversizedFlagIsRejected() {

        assertFalse(
                flagService.verify(
                        5L,
                        100L,
                        "X".repeat(201),
                        "digest"
                )
        );
    }

    @Test
    void digestDoesNotContainPlaintextFlag() {

        String flag = flagService.generateFlag();

        String digest =
                flagService.digest(5L, 100L, flag);

        assertEquals(64, digest.length());

        assertFalse(digest.contains(flag));
    }

    @Test
    void replacementDigestRejectsPreviousFlag() {

        String oldFlag = flagService.generateFlag();

        String newFlag = flagService.generateFlag();

        String digest =
                flagService.digest(5L, 100L, newFlag);

        assertFalse(
                flagService.verify(
                        5L,
                        100L,
                        oldFlag,
                        digest
                )
        );

        assertTrue(
                flagService.verify(
                        5L,
                        100L,
                        newFlag,
                        digest
                )
        );
    }

    // ==========================================
    // CHALLENGE METADATA
    // ==========================================

    @Test
    void challengeHasFourObjectives() {

        assertEquals(
                4,
                WinWallData.OBJECTIVES.size()
        );
    }

    @Test
    void challengeHasOneHint() {

        assertEquals(
                1,
                WinWallData.TOTAL_HINTS
        );
    }

    @Test
    void challengeMaximumScoreIsOneHundred() {

        assertEquals(
                0,
                WinWallData.MAX_SCORE.compareTo(
                        new BigDecimal("100.00")
                )
        );
    }
}