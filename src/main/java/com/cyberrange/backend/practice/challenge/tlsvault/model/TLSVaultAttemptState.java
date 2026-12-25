package com.cyberrange.backend.practice.challenge.tlsvault.model;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record TLSVaultAttemptState(
        int schemaVersion,
        UUID datasetId,
        long revision,
        List<MissionProgress> missions
) {
    public static final int SCHEMA_VERSION = 1;
    public static final int TOTAL_MISSIONS = 3;
    public static final int MAX_SCORE = 100;

    public enum Mission {
        HTTPS_ANALYSIS(25),
        CRYPTOGRAPHIC_RECOVERY(45),
        SECURE_COMMUNICATION(30);

        private final int maxScore;

        Mission(int maxScore) {
            this.maxScore = maxScore;
        }

        public int maxScore() {
            return maxScore;
        }
    }

    public enum MissionStatus {
        LOCKED,
        AVAILABLE,
        IN_PROGRESS,
        COMPLETED
    }

    public record MissionProgress(
            Mission mission,
            MissionStatus status,
            int attempts,
            int hintMask
    ) {
        public MissionProgress {
            Objects.requireNonNull(mission);
            Objects.requireNonNull(status);

            if (attempts < 0 || hintMask < 0 || hintMask > 7) {
                throw new IllegalArgumentException(
                        "Invalid TLSVault mission counters."
                );
            }

            if (status == MissionStatus.LOCKED
                    && (attempts != 0 || hintMask != 0)) {
                throw new IllegalArgumentException(
                        "Locked mission cannot contain activity."
                );
            }

            if (status == MissionStatus.COMPLETED && attempts == 0) {
                throw new IllegalArgumentException(
                        "Completed mission requires an attempt."
                );
            }
        }

        public int hintsUsed() {
            return Integer.bitCount(hintMask);
        }

        public int hintPenalty() {
            int penalty = 0;

            if ((hintMask & 1) != 0) penalty += 1;
            if ((hintMask & 2) != 0) penalty += 2;
            if ((hintMask & 4) != 0) penalty += 3;

            return penalty;
        }

        public int awardedScore() {
            return status == MissionStatus.COMPLETED
                    ? mission.maxScore() - hintPenalty()
                    : 0;
        }
    }

    public TLSVaultAttemptState {
        if (schemaVersion != SCHEMA_VERSION || revision < 0) {
            throw new IllegalArgumentException(
                    "Invalid TLSVault state version or revision."
            );
        }

        Objects.requireNonNull(datasetId);
        missions = List.copyOf(missions);

        if (missions.size() != TOTAL_MISSIONS) {
            throw new IllegalArgumentException(
                    "TLSVault requires exactly three missions."
            );
        }

        Mission[] expected = Mission.values();
        boolean previousCompleted = true;

        for (int i = 0; i < missions.size(); i++) {
            MissionProgress progress = missions.get(i);

            if (progress.mission() != expected[i]) {
                throw new IllegalArgumentException(
                        "Invalid TLSVault mission order."
                );
            }

            if (!previousCompleted
                    && progress.status() != MissionStatus.LOCKED) {
                throw new IllegalArgumentException(
                        "Sequential mission access violation."
                );
            }

            if (previousCompleted
                    && progress.status() == MissionStatus.LOCKED) {
                throw new IllegalArgumentException(
                        "Next mission must be available."
                );
            }

            previousCompleted =
                    progress.status() == MissionStatus.COMPLETED;
        }
    }

    public static TLSVaultAttemptState initial(UUID datasetId) {
        return new TLSVaultAttemptState(
                SCHEMA_VERSION,
                datasetId,
                0,
                List.of(
                        new MissionProgress(
                                Mission.HTTPS_ANALYSIS,
                                MissionStatus.AVAILABLE,
                                0, 0
                        ),
                        new MissionProgress(
                                Mission.CRYPTOGRAPHIC_RECOVERY,
                                MissionStatus.LOCKED,
                                0, 0
                        ),
                        new MissionProgress(
                                Mission.SECURE_COMMUNICATION,
                                MissionStatus.LOCKED,
                                0, 0
                        )
                )
        );
    }

    public int totalScore() {
        return missions.stream()
                .mapToInt(MissionProgress::awardedScore)
                .sum();
    }

    public long completedMissions() {
        return missions.stream()
                .filter(m -> m.status() == MissionStatus.COMPLETED)
                .count();
    }

    public boolean completed() {
        return completedMissions() == TOTAL_MISSIONS;
    }
}