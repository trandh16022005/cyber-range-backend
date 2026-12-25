package com.cyberrange.backend.practice.challenge.tlsvault.service;

import java.util.Set;

import com.cyberrange.backend.practice.challenge.tlsvault.crypto.*;
import com.cyberrange.backend.practice.challenge.tlsvault.dataset.*;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState;
import com.cyberrange.backend.practice.challenge.tlsvault.model.TLSVaultAttemptState.Mission;

public final class TLSVaultMissionSelfTest {

    private TLSVaultMissionSelfTest() {}

    public static void main(String[] args) {

        var rsa = new TLSVaultRsaEngine();
        var aes = new TLSVaultAesEngine();
        var hash = new TLSVaultHashEngine();

        var generator =
                new TLSVaultDatasetGenerator(aes, hash, rsa);

        var validator =
                new TLSVaultMissionValidator(rsa, hash);

        var engine = new TLSVaultMissionEngine();
        var keys = new TLSVaultMissionKeyEngine();
        var hints = new TLSVaultHintEngine();

        var dataset = generator.generate();

        require(
                !dataset.datasetId().equals(
                        generator.generate().datasetId()
                ),
                "Unique dataset identity"
        );

        for (int i = 0; i < 100; i++) {
            var sample = generator.generate();

            requireQuiet(
                    hash.verify(
                            aes.decryptTrainingMessage(
                                    sample.envelope()
                            ),
                            sample.trustedDigest()
                    )
            );
        }

        System.out.println(
                "PASS: 100 generated dataset integrity checks"
        );

        var initial =
                TLSVaultAttemptState.initial(dataset.datasetId());

        require(initial.totalScore() == 0,
                "Initial score");

        expectRejected(
                () -> engine.submit(
                        initial,
                        Mission.CRYPTOGRAPHIC_RECOVERY,
                        true
                ),
                "Locked mission rejected"
        );

        expectRejected(
                () -> keys.finalFlag(initial),
                "Premature final flag rejected"
        );

        expectRejected(
                () -> engine.useHint(
                        initial,
                        Mission.HTTPS_ANALYSIS,
                        3
                ),
                "Hint sequence enforced"
        );

        var wrongAnswer =
                new TLSVaultMissionValidator.ProtocolAnswer(
                        Set.of("NT-001"),
                        Set.of("NT-002"),
                        false
                );

        require(
                !validator.validateProtocol(dataset, wrongAnswer),
                "Incorrect protocol answer rejected"
        );

        var failed = engine.submit(
                initial,
                Mission.HTTPS_ANALYSIS,
                false
        );

        require(failed.totalScore() == 0,
                "Incorrect submission awards no points");

        var hinted = engine.useHint(
                failed,
                Mission.HTTPS_ANALYSIS,
                1
        );

        require(
                engine.useHint(
                        hinted,
                        Mission.HTTPS_ANALYSIS,
                        1
                ).equals(hinted),
                "Duplicate hint is idempotent"
        );

        require(
                !hints.getHint(
                        Mission.HTTPS_ANALYSIS, 1
                ).isBlank(),
                "Hint content available"
        );

        var protocolAnswer =
                new TLSVaultMissionValidator.ProtocolAnswer(
                        Set.of("NT-003"),
                        Set.of("NT-004"),
                        true
                );

        require(
                validator.validateProtocol(
                        dataset, protocolAnswer
                ),
                "Mission 01 validation"
        );

        var state1 = engine.submit(
                hinted,
                Mission.HTTPS_ANALYSIS,
                true
        );

        require(state1.totalScore() == 24,
                "Mission 01 score with hint penalty");

        require(
                keys.missionKey(
                        state1,
                        Mission.HTTPS_ANALYSIS
                ).equals("PROTOCOL_VERIFIED"),
                "Mission 01 key unlocked"
        );

        expectRejected(
                () -> engine.submit(
                        state1,
                        Mission.HTTPS_ANALYSIS,
                        true
                ),
                "Duplicate completion rejected"
        );

        var exercise = dataset.rsa();

        var result = rsa.calculate(
                exercise.p(),
                exercise.q(),
                exercise.e(),
                exercise.message()
        );

        String plaintext =
                aes.decryptTrainingMessage(dataset.envelope());

        var cryptoAnswer =
                new TLSVaultMissionValidator.CryptoAnswer(
                        result.n(),
                        result.phi(),
                        result.d(),
                        result.ciphertext(),
                        result.recoveredMessage(),
                        plaintext,
                        hash.sha256(plaintext)
                );

        require(
                validator.validateCrypto(dataset, cryptoAnswer),
                "Mission 02 validation"
        );

        var state2 = engine.submit(
                state1,
                Mission.CRYPTOGRAPHIC_RECOVERY,
                true
        );

        require(state2.totalScore() == 69,
                "Mission 02 cumulative score");

        var invalidPolicy =
                new TLSVaultMissionValidator.PolicyAnswer(
                        "CERT-002",
                        true, true, true,
                        true, true, true
                );

        require(
                !validator.validatePolicy(
                        dataset, invalidPolicy
                ),
                "Expired certificate rejected"
        );

        var policyAnswer =
                new TLSVaultMissionValidator.PolicyAnswer(
                        "CERT-001",
                        true, true, true,
                        true, true, true
                );

        require(
                validator.validatePolicy(
                        dataset, policyAnswer
                ),
                "Mission 03 validation"
        );

        var completed = engine.submit(
                state2,
                Mission.SECURE_COMMUNICATION,
                true
        );

        require(completed.completed(),
                "All missions completed");

        require(completed.totalScore() == 99,
                "Final score equals 99/100");

        require(
                keys.finalFlag(completed)
                    .startsWith("FLAG{TLSVAULT_"),
                "Final flag unlocked"
        );

        System.out.println(
                "TLSVAULT MISSION SELF-TEST: PASS"
        );
    }

    private static void requireQuiet(boolean condition) {
        if (!condition) {
            throw new IllegalStateException(
                    "Dataset integrity check failed."
            );
        }
    }

    private static void require(
            boolean condition, String label
    ) {
        if (!condition) {
            throw new IllegalStateException("FAIL: " + label);
        }

        System.out.println("PASS: " + label);
    }

    private static void expectRejected(
            Runnable action, String label
    ) {
        try {
            action.run();
        } catch (IllegalStateException expected) {
            System.out.println("PASS: " + label);
            return;
        }

        throw new IllegalStateException("FAIL: " + label);
    }
}
