package petcare.persistence;

import petcare.model.AuditAction;
import petcare.model.LogEntry;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and adds to the audit log file: timestamp|userId|action|targetId
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class LogFileHandler {

    private static final Path LOGS_PATH = Path.of("data", "logs.txt");

    // Loads every entry. Bad lines are reported and skipped.
    public ArrayList<LogEntry> loadEntries() throws IOException {
        ArrayList<LogEntry> entries = new ArrayList<>();

        if (!Files.exists(LOGS_PATH)) {
            return entries;
        }

        int lineNumber = 0;

        for (String line :
                Files.readAllLines(LOGS_PATH, StandardCharsets.UTF_8)) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            try {
                String[] data = line.split("\\|", -1);

                if (data.length != 4) {
                    throw new IllegalArgumentException("Wrong field count.");
                }

                entries.add(new LogEntry(
                        LocalDateTime.parse(data[0]),
                        data[1],
                        AuditAction.valueOf(data[2]),
                        data[3]));

            } catch (RuntimeException e) {
                System.out.println("Invalid entry at logs.txt line "
                        + lineNumber + ": " + e.getMessage());
            }
        }
        return entries;
    }

    // Only adds to the end, so old entries are never rewritten.
    public void appendEntry(LogEntry entry) throws IOException {
        String line = String.join("|",
                entry.getTimestamp().toString(),
                entry.getUserId(),
                entry.getAction().name(),
                entry.getTargetId());

        Files.createDirectories(LOGS_PATH.getParent());
        Files.write(LOGS_PATH, List.of(line), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
