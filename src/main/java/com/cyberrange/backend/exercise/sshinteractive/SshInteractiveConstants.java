package com.cyberrange.backend.exercise.sshinteractive;

import java.time.Duration;

public final class SshInteractiveConstants {

    public static final Duration SESSION_DURATION =
            Duration.ofMinutes(20);

    public static final int DURATION_SECONDS = 1200;

    public static final int NORMAL_ACCOUNT_COUNT = 60;

    public static final int NORMAL_SOURCE_COUNT = 100;

    public static final int SCENARIO_IDENTITY_COUNT = 6;

    public static final int INITIAL_OBSERVATION_COUNT = 10000;

    public static final int MAX_PAGE_SIZE = 200;

    private SshInteractiveConstants() {
    }
}
