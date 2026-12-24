package petcare.repository;

import petcare.exception.DataAccessException;
import petcare.model.LogEntry;
import petcare.persistence.LogFileHandler;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps the audit log in memory and writes new entries to file.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AuditLogRepository implements AuditLogManageable {

    private final LogFileHandler fileHandler;
    private final ArrayList<LogEntry> entries;

    public AuditLogRepository(LogFileHandler fileHandler) throws IOException {
        this.fileHandler = fileHandler;
        this.entries = fileHandler.loadEntries();
    }

    @Override
    public void append(LogEntry entry) {
        try {
            fileHandler.appendEntry(entry);
        } catch (IOException e) {
            throw new DataAccessException(
                    "Could not write the audit log: " + e.getMessage());
        }
        entries.add(entry);
    }

    @Override
    public List<LogEntry> getAll() {
        return new ArrayList<>(entries);
    }
}
