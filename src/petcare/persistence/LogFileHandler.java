package petcare.persistence;

import petcare.model.AuditAction;
import petcare.model.LogEntry;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * Reads and adds to the audit log file: timestamp|userId|action|targetId
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class LogFileHandler {

    private final TextDataFile file;

    public LogFileHandler(Consumer<String> warnings) {
        this.file = new TextDataFile("logs.txt", warnings);
    }

    // Loads every entry. Bad lines are reported and skipped.
    public ArrayList<LogEntry> loadEntries() throws IOException {
        ArrayList<LogEntry> entries = new ArrayList<>();
        int lineNumber = 0;

        for (String line : file.readLines()) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            try {
                entries.add(parseEntry(line));
            } catch (RuntimeException e) {
                file.warn("Invalid entry at logs.txt line "
                        + lineNumber + ": " + e.getMessage());
            }
        }
        return entries;
    }

    private LogEntry parseEntry(String line) {
        String[] data = line.split("\\|", -1);

        if (data.length != 4) {
            throw new IllegalArgumentException("Wrong field count.");
        }

        return new LogEntry(
                LocalDateTime.parse(data[0]),
                data[1],
                AuditAction.valueOf(data[2]),
                data[3]);
    }

    public void appendEntry(LogEntry entry) throws IOException {
        file.appendLine(String.join("|",
                entry.getTimestamp().toString(),
                entry.getUserId(),
                entry.getAction().name(),
                entry.getTargetId()));
    }
}
