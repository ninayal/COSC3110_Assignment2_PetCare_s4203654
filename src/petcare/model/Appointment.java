package petcare.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Represents an appointment booked for a pet at the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Appointment {

    // Priority constants
    public static final String ROUTINE = "Routine";
    public static final String URGENT = "Urgent";
    public static final String EMERGENCY = "Emergency";

    // Status constants
    public static final String SCHEDULED = "Scheduled";
    public static final String IN_TREATMENT = "InTreatment";
    public static final String DISCHARGED = "Discharged";

    // Priority levels
    private static final int ROUTINE_LEVEL = 1;
    private static final int URGENT_LEVEL = 2;
    private static final int EMERGENCY_LEVEL = 3;

    // Fee multipliers
    private static final double ROUTINE_MULTIPLIER = 1.0;
    private static final double URGENT_MULTIPLIER = 1.25;
    private static final double EMERGENCY_MULTIPLIER = 1.50;
    private static final double MONEY_PRECISION = 100.0;

    // Appointment information
    private final String id;
    private final LocalDateTime bookingDate;
    private final String ownerId;
    private final String microchipNumber;

    // Appointment details
    private final LocalDateTime appointmentDate;
    private String priority;
    private final ArrayList<String> documents;

    // Fee information
    private final double baseFee;
    private double fee;

    // Current appointment status
    private String status;

    public Appointment(String id, LocalDateTime bookingDate, String ownerId, String microchipNumber, LocalDateTime appointmentDate, String priority, double baseFee) {

        if (id == null || !id.matches("a-[0-9]{10}")) {
            throw new IllegalArgumentException("Invalid appointment ID.");
        }

        if (bookingDate == null) {
            throw new IllegalArgumentException("Booking date cannot be null.");
        }

        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        if (microchipNumber == null || !microchipNumber.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Microchip number must contain exactly 10 digits.");
        }

        if (appointmentDate == null || appointmentDate.toLocalDate().isBefore(bookingDate.toLocalDate())) {
            throw new IllegalArgumentException("Appointment date cannot be before booking date.");
        }

        validatePriority(priority);

        if (EMERGENCY.equals(priority) && !appointmentDate.toLocalDate().equals(bookingDate.toLocalDate())) {
            throw new IllegalArgumentException("Emergency appointments must be on the booking date.");
        }

        if (baseFee <= 0 || !Double.isFinite(baseFee)) {
            throw new IllegalArgumentException("Base fee must be greater than zero.");
        }

        this.id = id;
        this.bookingDate = bookingDate;
        this.ownerId = ownerId;
        this.microchipNumber = microchipNumber;
        this.appointmentDate = appointmentDate;
        this.priority = priority;
        this.baseFee = baseFee;

        this.documents = new ArrayList<>();
        this.status = SCHEDULED;
        this.fee = calculateFee(baseFee, priority);
    }

    // Getters
    public String getId() {
        return id;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getMicrochipNumber() {
        return microchipNumber;
    }

    public LocalDateTime getAppointmentDate() {
        return appointmentDate;
    }

    public String getPriority() {
        return priority;
    }

    public ArrayList<String> getDocuments() {
        return new ArrayList<>(documents);
    }

    public double getBaseFee() {
        return baseFee;
    }

    public double getFee() {
        return fee;
    }

    public String getStatus() {
        return status;
    }

    // Add a document to the appointment
    public void addDocument(String filename) {
        String prefix = id + "_" + microchipNumber + "_";

        if (filename == null || !filename.startsWith(prefix) || !filename.endsWith(".pdf") || filename.length() <= prefix.length() + 4) {
            throw new IllegalArgumentException("Invalid document filename format.");
        }

        documents.add(filename);
    }

    // Update appointment status
    public void updateStatus(String newStatus) {
        if (SCHEDULED.equals(status) && IN_TREATMENT.equals(newStatus)) {
            status = newStatus;

        } else if (IN_TREATMENT.equals(status) && DISCHARGED.equals(newStatus)) {
            status = newStatus;

        } else {
            throw new IllegalArgumentException("Invalid appointment status update.");
        }
    }

    // Upgrade appointment priority
    public void upgradePriority(String newPriority) {
        validatePriority(newPriority);

        if (DISCHARGED.equals(status)) {
            throw new IllegalArgumentException("Cannot change priority after discharge.");
        }

        if (getPriorityLevel(newPriority) <= getPriorityLevel(priority)) {
            throw new IllegalArgumentException("Priority can only be upgraded.");
        }

        if (EMERGENCY.equals(newPriority) && !appointmentDate.toLocalDate().equals(bookingDate.toLocalDate())) {
            throw new IllegalArgumentException("Emergency appointments must be on the booking date.");
        }

        priority = newPriority;
        fee = calculateFee(baseFee, priority);
    }

    // Check if the priority is valid
    private void validatePriority(String priority) {
        if (priority == null || !(ROUTINE.equals(priority) || URGENT.equals(priority) || EMERGENCY.equals(priority))) {
            throw new IllegalArgumentException("Invalid appointment priority.");
        }
    }

    // Return a number based on priority level
    private int getPriorityLevel(String priority) {
        switch (priority) {
            case ROUTINE:
                return ROUTINE_LEVEL;
            case URGENT:
                return URGENT_LEVEL;
            case EMERGENCY:
                return EMERGENCY_LEVEL;
            default:
                throw new IllegalArgumentException("Invalid priority.");
        }
    }

    // Calculate the final fee based on priority
    private double calculateFee(double baseFee, String priority) {
        double multiplier;

        switch (priority) {
            case ROUTINE:
                multiplier = ROUTINE_MULTIPLIER;
                break;
            case URGENT:
                multiplier = URGENT_MULTIPLIER;
                break;
            case EMERGENCY:
                multiplier = EMERGENCY_MULTIPLIER;
                break;
            default:
                throw new IllegalArgumentException("Invalid priority.");
        }

        double finalFee = baseFee * multiplier;

        return Math.round(finalFee * MONEY_PRECISION) / MONEY_PRECISION;
    }
}
