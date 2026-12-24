package petcare.model;

import java.time.LocalDateTime;

/**
 * One line of the audit log. It cannot be changed after it is made.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class LogEntry {

    private final LocalDateTime timestamp;
    private final String userId;
    private final AuditAction action;
    private final String targetId;

    public LogEntry(
            LocalDateTime timestamp,
            String userId,
            AuditAction action,
            String targetId
    ) {
        this.timestamp = timestamp;
        this.userId = userId;
        this.action = action;
        this.targetId = targetId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public AuditAction getAction() {
        return action;
    }

    public String getTargetId() {
        return targetId;
    }
}
