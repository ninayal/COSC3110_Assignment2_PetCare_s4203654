package petcare.model;

import petcare.exception.InvalidInputException;

/**
 * How urgent an appointment is, listed from lowest to highest.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public enum Priority {

    ROUTINE("Routine"),
    URGENT("Urgent"),
    EMERGENCY("Emergency");

    // The spelling used on screen and in the data file.
    private final String label;

    Priority(String label) {
        this.label = label;
    }

    // The spelling must match exactly, so "urgent" is not accepted.
    public static Priority fromLabel(String text) {
        for (Priority priority : values()) {
            if (priority.label.equals(text)) {
                return priority;
            }
        }
        throw new InvalidInputException(
                "Priority must be Routine, Urgent or Emergency.");
    }

    public boolean isHigherThan(Priority other) {
        return compareTo(other) > 0;
    }

    @Override
    public String toString() {
        return label;
    }
}
