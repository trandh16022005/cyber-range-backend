import java.nio.file.*;
import java.time.Instant;
import java.util.UUID;

public final class SimulatedCollectorWorker {

    public static void main(String[] args) throws Exception {

        if (args.length != 3) {
            throw new IllegalArgumentException("Invalid arguments");
        }

        Path directory = Path.of(args[0])
                .toAbsolutePath().normalize();

        UUID sessionId = UUID.fromString(args[1]);

        Path marker = directory.resolve("session.id");
        Path telemetry = directory.resolve("telemetry.log");

        String previous = "";

        ProcessHandle parent = ProcessHandle.of(
                Long.parseLong(args[2])
        ).orElseThrow();

        while (parent.isAlive()) {

            if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)
                    || Files.isSymbolicLink(directory)
                    || !Files.isRegularFile(marker, LinkOption.NOFOLLOW_LINKS)
                    || !Files.readString(marker).equals(sessionId.toString())) {

                throw new IllegalStateException("Invalid session ownership");
            }

            if (Files.isRegularFile(
                    telemetry, LinkOption.NOFOLLOW_LINKS)
                    && Files.size(telemetry) <= 4096) {

                String record = Files.readString(telemetry);

                if (!record.equals(previous)
                        && valid(record, sessionId)) {

                    Path temporary = directory.resolve("receipt.tmp");

                    try {
                        Files.writeString(
                                temporary, record,
                                StandardOpenOption.CREATE_NEW,
                                StandardOpenOption.WRITE,
                                LinkOption.NOFOLLOW_LINKS
                        );

                        Files.move(
                                temporary,
                                directory.resolve("collector.receipt"),
                                StandardCopyOption.ATOMIC_MOVE,
                                StandardCopyOption.REPLACE_EXISTING
                        );
                    } finally {
                        Files.deleteIfExists(temporary);
                    }

                    previous = record;

                    System.out.println("COLLECTED: " + record);
                }
            }

            Thread.sleep(100);
        }
    }

    private static boolean valid(String record, UUID sessionId) {

        try {
            String[] fields = record.split("\\|", -1);

            if (fields.length != 5
                    || !sessionId.equals(UUID.fromString(fields[0]))
                    || !"SIMULATED".equals(fields[3])
                    || !"SERVICE_HEARTBEAT".equals(fields[4])) {

                return false;
            }

            UUID.fromString(fields[1]);

            Instant timestamp = Instant.parse(fields[2]);
            Instant now = Instant.now();

            return !timestamp.isAfter(now)
                    && !timestamp.isBefore(now.minusSeconds(5));

        } catch (RuntimeException exception) {
            return false;
        }
    }
}