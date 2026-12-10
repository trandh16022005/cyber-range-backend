package com.cyberrange.backend.match.service;

import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
@ConditionalOnProperty(
        name = "cyber-range.match.scheduler.enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class MatchExpirationScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MatchExpirationScheduler.class
            );

    private final MatchRepository matches;
    private final MatchLifecycleService lifecycle;
    private final MatchSchedulerGate gate;

    public MatchExpirationScheduler(
            MatchRepository matches,
            MatchLifecycleService lifecycle,
            MatchSchedulerGate gate
    ) {
        this.matches = matches;
        this.lifecycle = lifecycle;
        this.gate = gate;
    }

    @Scheduled(
            fixedDelayString =
                    "${cyber-range.match.scheduler.interval-ms:1000}"
    )
    public void expireMatches() {

        processRunningMatches(
                "expiration",
                id -> lifecycle.expireIfDue(id)
        );
    }

    @Scheduled(
            fixedDelayString =
                    "${cyber-range.match.scheduler.checkpoint-interval-ms:5000}"
    )
    public void checkpointMatches() {

        processRunningMatches(
                "checkpoint",
                lifecycle::persistClockCheckpoint
        );
    }

    private void processRunningMatches(
            String operation,
            Consumer<Long> handler
    ) {
        if (!gate.isReady()) {
            return;
        }

        try {

            var ids = matches.findIdsByStatus(
                    MatchStatus.RUNNING
            );

            for (Long id : ids) {

                if (!gate.isReady()) {
                    return;
                }

                try {
                    handler.accept(id);
                } catch (RuntimeException exception) {

                    log.error(
                            "Match {} failed for match {}",
                            operation,
                            id,
                            exception
                    );
                }
            }

        } catch (RuntimeException exception) {

            log.error(
                    "Match scheduler query failed: {}",
                    operation,
                    exception
            );
        }
    }
}
