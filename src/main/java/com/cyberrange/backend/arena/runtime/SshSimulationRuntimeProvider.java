package com.cyberrange.backend.arena.runtime;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaType;
import com.cyberrange.backend.arena.enums.ArenaComponent;
import com.cyberrange.backend.arena.enums.ArenaComponentStatus;
import com.cyberrange.backend.arena.health.ArenaComponentHealth;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
public class SshSimulationRuntimeProvider
        implements ArenaRuntimeProvider {

    private static final Set<String> OWNED_FILES = Set.of(
            "session.id",
            "service.state",
            "telemetry.log",
            "collector.receipt",
            "health.log",
            "heartbeat.tmp",
            "receipt.tmp"
    );

    private final DockerRuntimeObserver runtimeObserver;
    private final ArenaRuntimeConfiguration configuration;
    private final SimulationWorkerManager workers;
    private final DefensiveSimulationCollector simulationCollector;

    private final Path root = Path.of(
            System.getProperty("user.home"),
            ".cyber-range",
            "arena-simulation"
    ).toAbsolutePath().normalize();

    public SshSimulationRuntimeProvider(DockerRuntimeObserver runtimeObserver, ArenaRuntimeConfiguration configuration,
            SimulationWorkerManager workers,
            DefensiveSimulationCollector simulationCollector
    ) {
        this.runtimeObserver = runtimeObserver;
        this.configuration = configuration;
        this.workers = workers;
        this.simulationCollector = simulationCollector;
    }

    @Override
    public ArenaType type() {
        return ArenaType.SSH;
    }

    private Path directory(ArenaSession session) {

        Path path = root.resolve(
                session.id().toString()
        ).normalize();

        if (!path.startsWith(root)
                || !root.equals(path.getParent())) {
            throw new IllegalStateException(
                    "Invalid session directory");
        }

        return path;
    }

    private void validateDirectory(Path path)
            throws IOException {

        if (Files.isSymbolicLink(root.getParent())
                || Files.isSymbolicLink(root)
                || Files.isSymbolicLink(path)) {

            throw new IllegalStateException(
                    "Symbolic links are not permitted");
        }

        if (Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {

            if (!Files.isDirectory(
                    path, LinkOption.NOFOLLOW_LINKS)) {
                throw new IllegalStateException(
                        "Invalid runtime directory");
            }

            try (var entries = Files.list(path)) {

                for (Path entry : entries.toList()) {

                    if (Files.notExists(
                            entry, LinkOption.NOFOLLOW_LINKS)) {
                        continue;
                    }

                    if (!OWNED_FILES.contains(
                            entry.getFileName().toString())
                            || !Files.isRegularFile(
                                    entry,
                                    LinkOption.NOFOLLOW_LINKS)) {

                        throw new IllegalStateException(
                                "Unexpected runtime resource");
                    }
                }
            }
        }
    }

    private void requireOwnership(
            Path path,
            ArenaSession session
    ) throws IOException {

        validateDirectory(path);

        Path marker = path.resolve("session.id");

        if (!Files.isRegularFile(
                marker, LinkOption.NOFOLLOW_LINKS)
                || !Files.readString(marker).equals(
                        session.id().toString())) {

            throw new IllegalStateException(
                    "Session ownership mismatch");
        }
    }

    private void write(
            Path path,
            String name,
            String value
    ) throws IOException {

        if (!OWNED_FILES.contains(name)
                || "session.id".equals(name)) {
            throw new IllegalArgumentException(
                    "Invalid runtime file");
        }

        Path file = path.resolve(name);

        if (Files.exists(file, LinkOption.NOFOLLOW_LINKS)
                && !Files.isRegularFile(
                        file, LinkOption.NOFOLLOW_LINKS)) {

            throw new IllegalStateException(
                    "Invalid runtime file type");
        }

        Files.writeString(
                file,
                value,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE,
                LinkOption.NOFOLLOW_LINKS
        );
    }

    private String read(Path path, String name)
            throws IOException {

        Path file = path.resolve(name);

        if (!Files.isRegularFile(
                file, LinkOption.NOFOLLOW_LINKS)
                || Files.size(file) > 65536) {

            throw new IllegalStateException(
                    "Invalid runtime data");
        }

        return Files.readString(file);
    }

    @Override
    public synchronized void prepare(
            ArenaSession session
    ) {

        if (!session.desiredRunning()
                || session.released()) {
            return;
        }

        Path path = directory(session);

        try {

            validateDirectory(path);

            if (Files.notExists(
                    path, LinkOption.NOFOLLOW_LINKS)) {

                Files.createDirectories(root);
                Files.createDirectory(path);

                Files.writeString(
                        path.resolve("session.id"),
                        session.id().toString(),
                        StandardOpenOption.CREATE_NEW
                );
            }

            requireOwnership(path, session);

            String identity = session.id().toString();

            if (Files.notExists(
                    path.resolve("service.state"))) {

                write(
                        path,
                        "service.state",
                        identity + "|SIMULATED|OPERATIONAL"
                );
            }

            String state = read(path, "service.state");

            if (!state.equals(
                    identity + "|SIMULATED|OPERATIONAL")) {

                throw new IllegalStateException(
                        "Simulated service unavailable");
            }

            workers.ensureRunning(session.id(), path);

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Simulation preparation failed",
                    exception
            );
        }
    }

    @Override
    public synchronized List<ArenaComponentHealth> inspect(
            ArenaSession session
    ) {

        boolean simulatedService = false;
        boolean simulatedCollector = false;
        boolean logging = false;

        try {
            Path path = directory(session);

            requireOwnership(path, session);

            String telemetry = read(path, "telemetry.log");
            String receipt = read(path, "collector.receipt");

            boolean heartbeatFresh = validRecord(
                    telemetry, session);

            boolean receiptFresh = validRecord(
                    receipt, session);

            simulatedService =
                    workers.serviceAlive(session.id())
                    && heartbeatFresh;

            simulatedCollector =
                    workers.collectorAlive(session.id())
                    && receiptFresh
                    && simulatedService;

            logging = simulatedCollector
                    && telemetry.equals(receipt);

        } catch (IOException | RuntimeException exception) {
            simulatedService = false;
            simulatedCollector = false;
            logging = false;
        }

        return List.of(
                observation(
                        ArenaComponent.TARGET_SERVICE,
                        simulatedService,
                        simulatedService
                                ? "SIMULATED service worker verified"
                                : "SIMULATED service unavailable"
                ),
                observation(
                        ArenaComponent.EVENT_COLLECTOR,
                        simulatedCollector,
                        simulatedCollector
                                ? "SIMULATED collector worker verified"
                                : "SIMULATED collector unavailable"
                ),
                observation(
                        ArenaComponent.LOGGING,
                        logging,
                        logging
                                ? "SIMULATED heartbeat receipt verified"
                                : "SIMULATED receipt not yet verified"
                )
        );
    }

    private boolean validRecord(
            String record,
            ArenaSession session
    ) {

        String[] fields = record.split("\\|", -1);

        if (fields.length != 5
                || !session.id().toString().equals(fields[0])
                || !"SIMULATED".equals(fields[3])
                || !"SERVICE_HEARTBEAT".equals(fields[4])) {
            return false;
        }

        var heartbeat = new SimulatedServiceHeartbeat(
                UUID.fromString(fields[0]),
                UUID.fromString(fields[1]),
                Instant.parse(fields[2]),
                "SIMULATED_OPERATIONAL"
        );

        return simulationCollector.verify(
                session.id(),
                heartbeat,
                session.createdAt(),
                Instant.now(),
                configuration.observationMaxAge()
        );
    }
    private ArenaComponentHealth observation(
            ArenaComponent component,
            boolean available,
            String message
    ) {

        return new ArenaComponentHealth(
                component,
                available
                        ? ArenaComponentStatus.AVAILABLE
                        : ArenaComponentStatus.UNAVAILABLE,
                true,
                Instant.now(),
                message
        );
    }

    @Override
    public synchronized void release(
            ArenaSession session
    ) {

        if (session.desiredRunning()) {
            throw new IllegalStateException(
                    "Release has not been requested");
        }

        Path path = directory(session);

        try {

            validateDirectory(path);

            if (Files.notExists(
                    path, LinkOption.NOFOLLOW_LINKS)) {
                return;
            }

            requireOwnership(path, session);

            workers.stop(session.id());

            if (!workers.stopped(session.id())) {
                throw new IllegalStateException(
                        "Workers are still running");
            }

            for (String name : OWNED_FILES) {

                if (!"session.id".equals(name)) {
                    Files.deleteIfExists(
                            path.resolve(name));
                }
            }

            validateDirectory(path);

            Files.delete(path.resolve("session.id"));
            Files.delete(path);

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Simulation cleanup failed",
                    exception
            );
        }
    }

    @Override
    public synchronized boolean isReleased(
            ArenaSession session
    ) {

        Path path = directory(session);

        try {

            validateDirectory(path);

            return workers.stopped(session.id())
                    && Files.notExists(
                            path, LinkOption.NOFOLLOW_LINKS)
                    && runtimeObserver.resourcesAbsent(
                            session.id());

        } catch (IOException | RuntimeException exception) {

            return false;
        }
    }
}