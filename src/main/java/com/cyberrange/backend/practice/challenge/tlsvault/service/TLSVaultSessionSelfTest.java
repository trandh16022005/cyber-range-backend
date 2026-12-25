package com.cyberrange.backend.practice.challenge.tlsvault.service;

import java.util.LinkedHashMap;
import java.util.UUID;

import tools.jackson.databind.json.JsonMapper;

import com.cyberrange.backend.practice.challenge.tlsvault.crypto.*;
import com.cyberrange.backend.practice.challenge.tlsvault.dataset.*;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultSession;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.Mission;

public final class TLSVaultSessionSelfTest {

    private TLSVaultSessionSelfTest() {}

    public static void main(String[] args) {

        var mapper = JsonMapper.builder().build();

        var stateCodec =
                new TLSVaultAttemptStateCodec(mapper);

        var codec =
                new TLSVaultSessionCodec(
                        mapper,
                        stateCodec
                );

        var aes = new TLSVaultAesEngine();
        var hash = new TLSVaultHashEngine();
        var rsa = new TLSVaultRsaEngine();

        var generator =
                new TLSVaultDatasetGenerator(
                        aes, hash, rsa
                );

        var engine = new TLSVaultMissionEngine();

        var initial = TLSVaultSession.initial(
                generator.generate()
        );

        var restored = roundTrip(
                mapper, codec, initial
        );

        require(
                initial.equals(restored),
                "Initial session JSON round-trip"
        );

        require(
                initial.dataset().equals(restored.dataset()),
                "Dataset preserved after reload"
        );

        require(
                hash.verify(
                        aes.decryptTrainingMessage(
                                restored.dataset().envelope()
                        ),
                        restored.dataset().trustedDigest()
                ),
                "Restored training message integrity"
        );

        var hinted = restored.withState(
                engine.useHint(
                        restored.state(),
                        Mission.HTTPS_ANALYSIS,
                        1
                )
        );

        var state1 = hinted.withState(
                engine.submit(
                        hinted.state(),
                        Mission.HTTPS_ANALYSIS,
                        true
                )
        );

        var resumed = roundTrip(
                mapper, codec, state1
        );

        require(
                resumed.state().revision() == 2,
                "Revision preserved"
        );

        require(
                resumed.state().totalScore() == 24,
                "Score preserved"
        );

        require(
                resumed.state().missions()
                        .getFirst().hintMask() == 1,
                "Hint usage preserved"
        );

        require(
                resumed.state().completedMissions() == 1,
                "Mission progress preserved"
        );

        require(
                resumed.dataset().equals(initial.dataset()),
                "Dataset unchanged during progression"
        );

        var state2 = resumed.withState(
                engine.submit(
                        resumed.state(),
                        Mission.CRYPTOGRAPHIC_RECOVERY,
                        true
                )
        );

        var completed = state2.withState(
                engine.submit(
                        state2.state(),
                        Mission.SECURE_COMMUNICATION,
                        true
                )
        );

        var finalSession = roundTrip(
                mapper, codec, completed
        );

        require(
                finalSession.state().completed(),
                "Completion preserved"
        );

        require(
                finalSession.state().totalScore() == 99,
                "Final score preserved"
        );

        expectRejected(
                () -> new TLSVaultSession(
                        initial.dataset(),
                        TLSVaultAttemptState.initial(
                                UUID.randomUUID()
                        )
                ),
                "Mismatched dataset identity rejected"
        );

        expectRejected(
                () -> completed.withState(initial.state()),
                "Stale revision rejected"
        );

        var invalidVersion = codec.encode(initial);
        invalidVersion.put("version", 999);

        expectRejected(
                () -> codec.decode(invalidVersion),
                "Unsupported version rejected"
        );

        var invalidWorkspace = codec.encode(initial);
        invalidWorkspace.put("workspaceType", "OTHER");

        expectRejected(
                () -> codec.decode(invalidWorkspace),
                "Invalid workspace rejected"
        );

        var missingDataset = codec.encode(initial);
        missingDataset.remove("dataset");

        expectRejected(
                () -> codec.decode(missingDataset),
                "Missing dataset rejected"
        );

        System.out.println(
                "TLSVAULT SESSION SELF-TEST: PASS"
        );
    }

    @SuppressWarnings("unchecked")
    private static TLSVaultSession roundTrip(
            JsonMapper mapper,
            TLSVaultSessionCodec codec,
            TLSVaultSession session
    ) {
        String json = mapper.writeValueAsString(
                codec.encode(session)
        );

        var restoredData = mapper.readValue(
                json,
                LinkedHashMap.class
        );

        return codec.decode(restoredData);
    }

    private static void require(
            boolean condition,
            String label
    ) {
        if (!condition) {
            throw new IllegalStateException(
                    "FAIL: " + label
            );
        }

        System.out.println("PASS: " + label);
    }

    private static void expectRejected(
            Runnable action,
            String label
    ) {
        try {
            action.run();
        } catch (IllegalArgumentException
                 | IllegalStateException expected) {
            System.out.println("PASS: " + label);
            return;
        }

        throw new IllegalStateException(
                "FAIL: " + label
        );
    }
}
