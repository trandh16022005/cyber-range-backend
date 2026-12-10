package com.cyberrange.backend.match.service;

import com.cyberrange.backend.match.enums.MatchStatus;
import com.cyberrange.backend.match.repository.MatchRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MatchRecoveryService
        implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MatchRecoveryService.class
            );

    private final MatchRepository matches;
    private final MatchLifecycleService lifecycle;
    private final MatchSchedulerGate gate;

    public MatchRecoveryService(
            MatchRepository matches,
            MatchLifecycleService lifecycle,
            MatchSchedulerGate gate
    ) {
        this.matches = matches;
        this.lifecycle = lifecycle;
        this.gate = gate;
    }

    @Override
    public void run(ApplicationArguments args) {

        gate.close();

        log.info("Starting match clock recovery");

        try {

            var runningIds =
                    matches.findIdsByStatus(
                            MatchStatus.RUNNING
                    );

            for (Long matchId : runningIds) {

                lifecycle.recoverAfterRestart(matchId);

                log.info(
                        "Recovered match {}",
                        matchId
                );
            }

            if (!matches.findIdsByStatus(
                    MatchStatus.RUNNING
            ).isEmpty()) {

                throw new IllegalStateException(
                        "Running matches remain after recovery"
                );
            }

            gate.markReady();

            log.info(
                    "Match clock recovery completed"
            );

        } catch (RuntimeException exception) {

            gate.close();

            log.error(
                    "Match clock recovery failed",
                    exception
            );

            throw exception;
        }
    }

    @EventListener(ContextClosedEvent.class)
    public void onContextClosed() {
        gate.close();
    }
}
