package com.cyberrange.backend.practice.challenge.rootquest.data;

import java.util.List;

public final class RootQuestRewardData {

    private static final String FLAG =
            "FLAG{ROOTQUEST_VIRTUAL_WORKSPACE_COMPLETED}";

    private static final List<String> HINTS =
            List.of(
                    """
                    Read the current checkpoint description
                    before selecting an action.
                    """.strip(),

                    """
                    Complete all six simulation checkpoints
                    to unlock the virtual administrator workspace.
                    """.strip(),

                    """
                    Explore the unlocked virtual directories
                    using ls, cd and cat.
                    """.strip()
            );

    private static final String WRITEUP = """
            RootQuest - Challenge Summary

            You completed all six guided simulation
            checkpoints and unlocked the virtual
            administrator workspace.

            You then explored the virtual file system,
            located the challenge flag and submitted it.

            Security takeaway:

            Incorrect privilege policies can undermine
            access control boundaries.

            Administrators should apply least privilege,
            review authorization policies regularly
            and monitor privileged activity.

            All interactions in RootQuest operate
            exclusively on simulated application state.
            """.strip();

    private RootQuestRewardData() {
    }

    public static boolean matchesFlag(String submittedFlag) {

        return FLAG.equals(submittedFlag);
    }

    public static String flagContent() {

        return FLAG;
    }

    public static String hint(int number) {

        if (number < 1 || number > HINTS.size()) {

            throw new IllegalArgumentException(
                    "Invalid hint number."
            );
        }

        return HINTS.get(number - 1);
    }

    public static String writeup() {

        return WRITEUP;
    }
}