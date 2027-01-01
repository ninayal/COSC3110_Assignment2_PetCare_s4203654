package petcare.service;

import petcare.model.AuditAction;
import petcare.model.InputRules;
import petcare.model.LogEntry;
import petcare.model.Role;
import petcare.repository.AuditLogManageable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/**
 * Writes the audit log and lets the manager read it.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AuditService {

    private final AuditLogManageable log;
    private final AuthService auth;

    public AuditService(AuditLogManageable log, AuthService auth) {
        this.log = log;
        this.auth = auth;
    }

    // Called by other services only after a change has succeeded.
    void record(AuditAction action, String targetId) {
        log.append(new LogEntry(
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS),
                auth.getCurrentUser().getUserId(),
                action,
                targetId));
    }

    public List<LogEntry> getEntries() {
        auth.require(Role.MANAGER);
        return newestFirst(log.getAll());
    }

    public List<LogEntry> getEntriesByUser(String userId) {
        auth.require(Role.MANAGER);
        InputRules.requireUserId(userId);
        return newestFirst(log.filter(
                entry -> entry.getUserId().equals(userId)));
    }

    public List<LogEntry> getEntriesByDate(LocalDate date) {
        auth.require(Role.MANAGER);
        return newestFirst(log.filter(
                entry -> entry.getTimestamp().toLocalDate().equals(date)));
    }

    private List<LogEntry> newestFirst(List<LogEntry> entries) {
        return entries.stream()
                .sorted(Comparator.comparing(LogEntry::getTimestamp)
                        .reversed())
                .toList();
    }
}
