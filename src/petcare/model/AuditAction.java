package petcare.model;

/**
 * The kinds of change written to the audit log.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public enum AuditAction {
    ADD,
    UPDATE,
    STATUS_CHANGE,
    PRIORITY_CHANGE,
    DOCUMENT_ADDED,
    SOFT_DELETE,
    RESTORE
}
