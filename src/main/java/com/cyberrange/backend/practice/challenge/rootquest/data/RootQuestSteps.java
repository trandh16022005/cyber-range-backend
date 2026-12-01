package com.cyberrange.backend.practice.challenge.rootquest.data;

import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestAction;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestStep;

import java.util.List;
import java.util.Optional;

public final class RootQuestSteps {

    private static final List<RootQuestStep> STEPS =
            List.of(

                    new RootQuestStep(
                            1,
                            "Initialize Workspace",
                            "Select the assigned training workspace.",
                            List.of(
                                    new RootQuestAction(
                                            "A101",
                                            "sim open archive"
                                    ),
                                    new RootQuestAction(
                                            "A102",
                                            "sim open rootquest"
                                    ),
                                    new RootQuestAction(
                                            "A103",
                                            "sim open network"
                                    )
                            ),
                            "A102",
                            "[SIM] RootQuest workspace initialized."
                    ),

                    new RootQuestStep(
                            2,
                            "Select Scenario",
                            "Activate the assigned scenario card.",
                            List.of(
                                    new RootQuestAction(
                                            "A201",
                                            "sim select storage"
                                    ),
                                    new RootQuestAction(
                                            "A202",
                                            "sim select network"
                                    ),
                                    new RootQuestAction(
                                            "A203",
                                            "sim select sudo-policy"
                                    )
                            ),
                            "A203",
                            "[SIM] Scenario card activated."
                    ),

                    new RootQuestStep(
                            3,
                            "Load Challenge",
                            "Load the active simulation challenge.",
                            List.of(
                                    new RootQuestAction(
                                            "A301",
                                            "sim load challenge"
                                    ),
                                    new RootQuestAction(
                                            "A302",
                                            "sim load archive"
                                    ),
                                    new RootQuestAction(
                                            "A303",
                                            "sim load tutorial"
                                    )
                            ),
                            "A301",
                            "[SIM] Challenge state loaded."
                    ),

                    new RootQuestStep(
                            4,
                            "Complete Checkpoint",
                            "Select the active challenge checkpoint.",
                            List.of(
                                    new RootQuestAction(
                                            "A401",
                                            "sim checkpoint previous"
                                    ),
                                    new RootQuestAction(
                                            "A402",
                                            "sim checkpoint current"
                                    ),
                                    new RootQuestAction(
                                            "A403",
                                            "sim checkpoint unrelated"
                                    )
                            ),
                            "A402",
                            "[SIM] Challenge checkpoint completed."
                    ),

                    new RootQuestStep(
                            5,
                            "Validate Completion",
                            "Validate the completed simulation state.",
                            List.of(
                                    new RootQuestAction(
                                            "A501",
                                            "sim validate archive"
                                    ),
                                    new RootQuestAction(
                                            "A502",
                                            "sim validate tutorial"
                                    ),
                                    new RootQuestAction(
                                            "A503",
                                            "sim validate challenge"
                                    )
                            ),
                            "A503",
                            "[SIM] Challenge state validated."
                    ),

                    new RootQuestStep(
                            6,
                            "Unlock Virtual Workspace",
                            "Claim the virtual challenge reward.",
                            List.of(
                                    new RootQuestAction(
                                            "A601",
                                            "sim claim reward"
                                    ),
                                    new RootQuestAction(
                                            "A602",
                                            "sim view archive"
                                    ),
                                    new RootQuestAction(
                                            "A603",
                                            "sim view tutorial"
                                    )
                            ),
                            "A601",
                            """
                            [SIM] All checkpoints completed.
                            [SIM] Virtual administrator workspace unlocked.
                            """
                    )
            );

    static {

        if (STEPS.size() != RootQuestData.TOTAL_STEPS) {
            throw new IllegalStateException(
                    "Invalid RootQuest step configuration"
            );
        }

        for (int index = 0; index < STEPS.size(); index++) {

            if (STEPS.get(index).number() != index + 1) {

                throw new IllegalStateException(
                        "Invalid RootQuest step sequence"
                );
            }
        }
    }

    private RootQuestSteps() {
    }

    public static Optional<RootQuestStep> find(
            int stepNumber
    ) {

        if (stepNumber < 1
                || stepNumber > STEPS.size()) {

            return Optional.empty();
        }

        return Optional.of(
                STEPS.get(stepNumber - 1)
        );
    }
}