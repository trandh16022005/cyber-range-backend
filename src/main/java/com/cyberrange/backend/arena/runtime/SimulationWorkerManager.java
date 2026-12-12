package com.cyberrange.backend.arena.runtime;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class SimulationWorkerManager {

    private record Workers(
            Process service,
            Process collector
    ) {}

    private final Map<UUID, Workers> active =
            new HashMap<>();

    private final Path sourceRoot = Path.of(
            "cyber-range-arena", "ssh", "workers"
    ).toAbsolutePath().normalize();

    public synchronized void ensureRunning(
            UUID sessionId,
            Path directory
    ) throws IOException {

        Workers existing = active.get(sessionId);

        if (existing != null
                && existing.service().isAlive()
                && existing.collector().isAlive()) {
            return;
        }

        stop(sessionId);

        // Refuse to start over an unclean runtime directory.
        for (String name : new String[]{
                "heartbeat.tmp", "receipt.tmp"
        }) {
            if (Files.exists(
                    directory.resolve(name),
                    LinkOption.NOFOLLOW_LINKS)) {
                throw new IllegalStateException(
                        "Unclean worker temporary resource");
            }
        }

        Files.deleteIfExists(
                directory.resolve("telemetry.log"));
        Files.deleteIfExists(
                directory.resolve("collector.receipt"));

        Process collector = null;
        Process service = null;

        try {
            collector = launch(
                    "SimulatedCollectorWorker.java",
                    sessionId,
                    directory
            );

            service = launch(
                    "SimulatedServiceWorker.java",
                    sessionId,
                    directory
            );

            active.put(
                    sessionId,
                    new Workers(service, collector)
            );

        } catch (IOException | RuntimeException exception) {

            terminate(service);
            terminate(collector);

            throw exception;
        }
    }

    private Process launch(
            String filename,
            UUID sessionId,
            Path directory
    ) throws IOException {

        Path source = sourceRoot.resolve(filename);

        if (!Files.isRegularFile(
                source, LinkOption.NOFOLLOW_LINKS)) {
            throw new IllegalStateException(
                    "Worker source unavailable: " + filename);
        }

        boolean windows = System.getProperty("os.name")
                .toLowerCase(java.util.Locale.ROOT)
                .contains("windows");

        Path java = Path.of(
                System.getProperty("java.home"),
                "bin",
                windows ? "java.exe" : "java"
        );

        return new ProcessBuilder(
                java.toString(),
                source.toString(),
                directory.toString(),
                sessionId.toString(),
                Long.toString(ProcessHandle.current().pid())
        )
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
    }

    public synchronized boolean serviceAlive(UUID id) {
        Workers workers = active.get(id);

        return workers != null
                && workers.service().isAlive();
    }

    public synchronized boolean collectorAlive(UUID id) {
        Workers workers = active.get(id);

        return workers != null
                && workers.collector().isAlive();
    }

    public synchronized boolean stopped(UUID id) {
        return !serviceAlive(id) && !collectorAlive(id);
    }

    public synchronized void stop(UUID id) {

        Workers workers = active.get(id);

        if (workers == null) {
            return;
        }

        terminate(workers.service());
        terminate(workers.collector());

        active.remove(id);
    }

    private void terminate(Process process) {

        if (process == null || !process.isAlive()) {
            return;
        }

        try {
            process.destroy();

            if (!process.waitFor(3, TimeUnit.SECONDS)) {

                process.destroyForcibly();

                if (!process.waitFor(3, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Worker termination failed");
                }
            }

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Worker termination interrupted",
                    exception
            );
        }
    }

    @PreDestroy
    public synchronized void shutdown() {

        for (UUID id : java.util.List.copyOf(active.keySet())) {
            stop(id);
        }
    }
}