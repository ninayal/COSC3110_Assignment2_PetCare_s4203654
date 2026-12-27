package petcare.model;

/**
 * The stages of an appointment, in the order they happen.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public enum AppointmentStatus {

    SCHEDULED("Scheduled"),
    IN_TREATMENT("InTreatment"),
    DISCHARGED("Discharged");

    // The spelling used on screen and in the data file.
    private final String label;

    AppointmentStatus(String label) {
        this.label = label;
    }

    public static AppointmentStatus fromLabel(String text) {
        for (AppointmentStatus status : values()) {
            if (status.label.equals(text)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid appointment status.");
    }

    @Override
    public String toString() {
        return label;
    }
}
