package com.cyberrange.backend.arena.runtime;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class DockerRuntimeObserver {

    public record Observation(
            UUID sessionId,
            boolean running,
            boolean healthy,
            boolean logsReadable,
            Instant checkedAt
    ) {}

    private record CommandResult(
            int exitCode,
            String output
    ) {
        boolean successful() {
            return exitCode == 0;
        }
    }

    private String containerName(UUID sessionId) {
        return "cyber-range-arena-" + sessionId + "-target";
    }

    public Observation inspect(UUID sessionId) {

        String container = containerName(sessionId);

        CommandResult state = execute(List.of(
                "docker", "inspect",
                "--format",
                "{{.State.Running}}|{{if .State.Health}}{{.State.Health.Status}}{{else}}unknown{{end}}|{{index .Config.Labels \"cyberrange.arena.session\"}}",
                container
        ));

        if (!state.successful()) {
            return unavailable(sessionId);
        }

        String[] fields = state.output()
                .strip()
                .split("\\|", -1);

        if (fields.length != 3
                || !sessionId.toString().equals(fields[2])) {
            return unavailable(sessionId);
        }

        boolean running = "true".equals(fields[0]);
        boolean healthy = running
                && "healthy".equals(fields[1]);

        boolean logsReadable = running
                && execute(List.of(
                        "docker", "logs",
                        "--tail", "20",
                        container
                )).successful();

        return new Observation(
                sessionId,
                running,
                healthy,
                logsReadable,
                Instant.now()
        );
    }

    public boolean resourcesAbsent(UUID sessionId) {

        CommandResult containers = execute(List.of(
                "docker", "ps", "-a",
                "--filter",
                "label=cyberrange.arena.session=" + sessionId,
                "--format", "{{.ID}}"
        ));

        CommandResult networks = execute(List.of(
                "docker", "network", "ls",
                "--filter",
                "label=cyberrange.arena.session=" + sessionId,
                "--format", "{{.ID}}"
        ));

        CommandResult volumes = execute(List.of(
                "docker", "volume", "ls",
                "--filter",
                "label=cyberrange.arena.session=" + sessionId,
                "--format", "{{.Name}}"
        ));

        CommandResult namedContainer = execute(List.of(
                "docker", "ps", "-a",
                "--filter",
                "name=^/" + containerName(sessionId) + "$",
                "--format", "{{.ID}}"
        ));

        return containers.successful()
                && containers.output().isBlank()
                && networks.successful()
                && networks.output().isBlank()
                && volumes.successful()
                && volumes.output().isBlank()
                && namedContainer.successful()
                && namedContainer.output().isBlank();
    }

    private Observation unavailable(UUID sessionId) {
        return new Observation(
                sessionId,
                false,
                false,
                false,
                Instant.now()
        );
    }

    private CommandResult execute(List<String> command) {

        Path output = null;
        Process process = null;

        try {
            output = Files.createTempFile(
                    "arena-observer-", ".log");

            process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .redirectOutput(output.toFile())
                    .start();

            if (!process.waitFor(8, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return new CommandResult(-1, "");
            }

            if (Files.size(output) > 65536) {
                return new CommandResult(-1, "");
            }

            return new CommandResult(
                    process.exitValue(),
                    Files.readString(output)
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();
            return new CommandResult(-1, "");

        } catch (IOException exception) {

            return new CommandResult(-1, "");

        } finally {

            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }

            if (output != null) {
                try {
                    Files.deleteIfExists(output);
                } catch (IOException ignored) {
                    // Temporary output cleanup.
                }
            }
        }
    }
}