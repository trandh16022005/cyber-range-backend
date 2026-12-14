package com.cyberrange.backend.exercise.sshinteractive;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@ConditionalOnProperty(
        prefix = "cyberrange.ssh-interactive",
        name = "enabled",
        havingValue = "true"
)
public class SshInteractiveExpirationTimer {

    private static final Logger log =
            LoggerFactory.getLogger(
                    SshInteractiveExpirationTimer.class
            );

    private static final int BATCH_SIZE = 100;

    private final SshInteractiveSessionRepository sessions;

    private final SshInteractiveApplicationService service;

    public SshInteractiveExpirationTimer(

            SshInteractiveSessionRepository sessions,

            SshInteractiveApplicationService service

    ) {

        this.sessions = sessions;
        this.service = service;
    }

    @Scheduled(
            fixedDelay = 1000,
            initialDelay = 5000
    )
    public void reconcileExpiredSessions() {

        for (UUID sessionId :
                sessions.findExpiredSessionIds(
                        Instant.now(),
                        BATCH_SIZE
                )) {

            try {

                if (service.reconcileExpired(sessionId)) {

                    log.info(
                            "SSH interactive session expired: {}",
                            sessionId
                    );
                }

            } catch (RuntimeException exception) {

                log.error(
                        "Cannot reconcile interactive session {}",
                        sessionId,
                        exception
                );
            }
        }
    }
}
