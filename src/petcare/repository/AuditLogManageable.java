package petcare.repository;

import petcare.model.LogEntry;
import java.util.List;
import java.util.function.Predicate;

/**
 * Storage contract for the audit log. It can only append and query.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public interface AuditLogManageable {

    void append(LogEntry entry);

    List<LogEntry> getAll();

    default List<LogEntry> filter(Predicate<LogEntry> condition) {
        return getAll().stream().filter(condition).toList();
    }
}
