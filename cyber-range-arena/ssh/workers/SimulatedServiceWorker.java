import java.nio.file.*;
import java.time.Instant;
import java.util.UUID;

public final class SimulatedServiceWorker {

    public static void main(String[] args) throws Exception {

        if (args.length != 3) {
            throw new IllegalArgumentException("Invalid arguments");
        }

        Path directory = Path.of(args[0])
                .toAbsolutePath().normalize();

        UUID sessionId = UUID.fromString(args[1]);

        Path marker = directory.resolve("session.id");
        Path receipt = directory.resolve("collector.receipt");

        ProcessHandle parent = ProcessHandle.of(
                Long.parseLong(args[2])
        ).orElseThrow();

        while (parent.isAlive()) {

            requireOwnership(directory, marker, sessionId);

            String heartbeat = String.join(
                    "|",
                    sessionId.toString(),
                    UUID.randomUUID().toString(),
                    Instant.now().toString(),
                    "SIMULATED",
                    "SERVICE_HEARTBEAT"
            );

            publish(directory, "telemetry.log", heartbeat);

            System.out.println("HEARTBEAT: " + heartbeat);

            long deadline = System.nanoTime()
                    + 5_000_000_000L;

            boolean acknowledged = false;

            while (parent.isAlive() && System.nanoTime() < deadline) {

                requireOwnership(directory, marker, sessionId);

                if (Files.isRegularFile(
                        receipt, LinkOption.NOFOLLOW_LINKS)
                        && Files.size(receipt) <= 4096
                        && heartbeat.equals(Files.readString(receipt))) {

                    acknowledged = true;
                    break;
                }

                Thread.sleep(100);
            }

            if (!acknowledged) {
                System.err.println("ACK_TIMEOUT");
                System.exit(2);
            }

            System.out.println("ACKNOWLEDGED: " + heartbeat);

            Thread.sleep(1000);
        }
    }

    private static void requireOwnership(
            Path directory,
            Path marker,
            UUID sessionId
    ) throws Exception {

        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)
                || Files.isSymbolicLink(directory)
                || !Files.isRegularFile(marker, LinkOption.NOFOLLOW_LINKS)
                || !Files.readString(marker).equals(sessionId.toString())) {

            throw new IllegalStateException("Invalid session ownership");
        }
    }

    private static void publish(
            Path directory,
            String name,
            String value
    ) throws Exception {

        Path temporary = directory.resolve("heartbeat.tmp");

        try {
            Files.writeString(
                    temporary, value,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE,
                    LinkOption.NOFOLLOW_LINKS
            );

            Files.move(
                    temporary,
                    directory.resolve(name),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}