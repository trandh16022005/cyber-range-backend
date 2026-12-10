package com.cyberrange.backend.runtime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

final class TrainingEnvironmentMonitor implements AutoCloseable {

    private static final Logger LOG =
            LoggerFactory.getLogger(
                    TrainingEnvironmentMonitor.class);

    static final long CHECK_INTERVAL_SECONDS = 15;

    record Snapshot(
            TrainingEnvironmentStatus status,
            Instant checkedAt,
            String message
    ) {}

    private final RuntimeTools coreTools;

    private final ScheduledExecutorService scheduler;

    private volatile Snapshot snapshot = new Snapshot(
            TrainingEnvironmentStatus.CHECKING,
            null,
            "Training environment has not been checked."
    );

    private boolean started;

    private volatile boolean closed;

    TrainingEnvironmentMonitor(RuntimeTools coreTools) {

        this.coreTools = Objects.requireNonNull(coreTools);

        this.scheduler =
                Executors.newSingleThreadScheduledExecutor(task -> {

                    Thread thread = new Thread(
                            task,
                            "training-environment-monitor"
                    );

                    thread.setDaemon(true);

                    return thread;
                });
    }

    synchronized void start() {

        if (closed) {
            throw new IllegalStateException(
                    "Environment monitor is closed.");
        }

        if (started) {
            return;
        }

        scheduler.scheduleWithFixedDelay(
                this::refresh,
                0,
                CHECK_INTERVAL_SECONDS,
                TimeUnit.SECONDS
        );

        started = true;

        LOG.info(
                "Training environment monitor started. Interval: {} seconds.",
                CHECK_INTERVAL_SECONDS
        );
    }

    Snapshot current() {
        return snapshot;
    }

    synchronized Snapshot refresh() {

        if (closed) {
            return snapshot;
        }

        TrainingEnvironmentStatus previous =
                snapshot.status();

        Snapshot next;

        try {

            coreTools.trainingPreflight();

            next = new Snapshot(
                    TrainingEnvironmentStatus.AVAILABLE,
                    Instant.now(),
                    "Training environment checks passed."
            );

        } catch (RuntimeException error) {

            next = new Snapshot(
                    TrainingEnvironmentStatus.UNAVAILABLE,
                    Instant.now(),
                    "Training environment checks failed. Review runtime logs."
            );

            if (previous != TrainingEnvironmentStatus.UNAVAILABLE) {

                LOG.warn(
                        "Training environment unavailable: {}",
                        error.getClass().getSimpleName()
                );
            }
        }

        if (closed) {
            return snapshot;
        }

        snapshot = next;

        if (previous != next.status()) {

            LOG.info(
                    "Training environment status: {} -> {}",
                    previous,
                    next.status()
            );
        }

        return next;
    }

    @Override
    public void close() {

        if (closed) {
            return;
        }

        closed = true;

        scheduler.shutdownNow();

        LOG.info("Training environment monitor stopped.");
    }
}
