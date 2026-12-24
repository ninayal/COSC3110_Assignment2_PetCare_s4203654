package petcare.model;

import petcare.exception.EntityConstraintException;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Represents an appointment booked for a pet at the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Appointment {

    private static final String ROUTINE = "Routine";
    private static final String URGENT = "Urgent";
    private static final String EMERGENCY = "Emergency";

    private static final String SCHEDULED = "Scheduled";
    private static final String IN_TREATMENT = "InTreatment";
    private static final String DISCHARGED = "Discharged";

    private static final double URGENT_SURCHARGE = 1.25;
    private static final double EMERGENCY_SURCHARGE = 1.50;

    // Basic appointment information.
    private final String id;
    private final LocalDateTime bookingDate;
    private final String ownerId;
    private final String microchipNumber;

    // Details that can change during the appointment.
    private final LocalDateTime appointmentDate;
    private String priority;
    private String status;

    // Stores the names of attached documents.
    private final ArrayList<String> documents;

    // Stores the appointment fee.
    private final double baseFee;
    private double fee;

    // Creates an appointment after checking its information.
    public Appointment(
            String id,
            LocalDateTime bookingDate,
            String ownerId,
            String microchipNumber,
            LocalDateTime appointmentDate,
            String priority,
            double baseFee
    ) {
        validateId(id);
        validateBookingDate(bookingDate);
        validateOwnerId(ownerId);
        validateMicrochipNumber(microchipNumber);
        validateAppointmentDate(bookingDate, appointmentDate);
        validatePriority(priority);
        validateEmergencyDate(bookingDate, appointmentDate, priority);
        validateBaseFee(baseFee);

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

    public String getStatus() {
        return status;
    }

    public double getBaseFee() {
        return baseFee;
    }

    public double getFee() {
        return fee;
    }

    // Returns a copy so the original document list cannot be changed directly.
    public ArrayList<String> getDocuments() {
        return new ArrayList<>(documents);
    }

    // Document management

    // Adds a PDF document with the required filename format.
    public void addDocument(String filename) {
        if (DISCHARGED.equals(status)) {
            throw new EntityConstraintException(
                    "Cannot attach documents after discharge.");
        }

        String prefix = id + "_" + microchipNumber + "_";

        if (filename == null
                || filename.isBlank()
                || !filename.equals(filename.trim())
                || !filename.startsWith(prefix)
                || !filename.endsWith(".pdf")
                || filename.length() <= prefix.length() + 4
                || filename.contains("/")
                || filename.contains("\\")
                || filename.contains("|")
                || filename.contains(";")
                || filename.contains("\n")
                || filename.contains("\r")) {

            throw new IllegalArgumentException(
                    "Invalid document filename format."
            );
        }

        if (documents.contains(filename)) {
            throw new IllegalArgumentException("Document already exists.");
        }

        documents.add(filename);
    }

    // Status management

    // Moves the appointment to the next allowed status.
    public void updateStatus(String newStatus) {
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException(
                    "Appointment status cannot be null or blank."
            );
        }

        if (SCHEDULED.equals(status) && IN_TREATMENT.equals(newStatus)) {
            status = newStatus;

        } else if (IN_TREATMENT.equals(status)
                && DISCHARGED.equals(newStatus)) {
            status = newStatus;

        } else {
            throw new IllegalArgumentException(
                    "Invalid appointment status update."
            );
        }
    }

    // Priority management

    // Upgrades the priority without allowing it to be downgraded.
    public void upgradePriority(String newPriority) {
        validatePriority(newPriority);

        if (DISCHARGED.equals(status)) {
            throw new IllegalArgumentException(
                    "Cannot change priority after discharge."
            );
        }

        if (getPriorityLevel(newPriority) <= getPriorityLevel(priority)) {
            throw new IllegalArgumentException(
                    "Priority can only be upgraded."
            );
        }

        validateEmergencyDate(bookingDate, appointmentDate, newPriority);

        priority = newPriority;

        // Recalculates the fee using the original base fee.
        fee = calculateFee(baseFee, priority);
    }

    // Private validation methods

    private void validateId(String id) {
        if (id == null || !id.matches("a-[0-9]{10}")) {
            throw new IllegalArgumentException("Invalid appointment ID.");
        }
    }

    private void validateBookingDate(LocalDateTime bookingDate) {
        if (bookingDate == null) {
            throw new IllegalArgumentException(
                    "Booking date cannot be null."
            );
        }
    }

    private void validateOwnerId(String ownerId) {
        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }
    }

    private void validateMicrochipNumber(String microchipNumber) {
        if (microchipNumber == null
                || !microchipNumber.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Microchip number must contain exactly 10 digits."
            );
        }
    }

    private void validateAppointmentDate(
            LocalDateTime bookingDate,
            LocalDateTime appointmentDate
    ) {
        if (appointmentDate == null
                || appointmentDate.isBefore(bookingDate)) {
            throw new IllegalArgumentException(
                    "Appointment date cannot be before booking date."
            );
        }
    }

    private void validatePriority(String priority) {
        if (!ROUTINE.equals(priority)
                && !URGENT.equals(priority)
                && !EMERGENCY.equals(priority)) {
            throw new IllegalArgumentException(
                    "Invalid appointment priority."
            );
        }
    }

    private void validateEmergencyDate(
            LocalDateTime bookingDate,
            LocalDateTime appointmentDate,
            String priority
    ) {
        if (EMERGENCY.equals(priority)
                && !appointmentDate.toLocalDate()
                .equals(bookingDate.toLocalDate())) {
            throw new IllegalArgumentException(
                    "Emergency appointments must be on the booking date."
            );
        }
    }

    private void validateBaseFee(double baseFee) {
        if (baseFee <= 0 || !Double.isFinite(baseFee)) {
            throw new IllegalArgumentException(
                    "Base fee must be greater than zero."
            );
        }
    }

    // Private business logic

    // Gets the numerical level for each priority.
    private int getPriorityLevel(String priority) {
        switch (priority) {
            case ROUTINE:
                return 1;

            case URGENT:
                return 2;

            case EMERGENCY:
                return 3;

            default:
                throw new IllegalArgumentException("Invalid priority.");
        }
    }

    // Calculates the final fee based on the appointment priority.
    private double calculateFee(double baseFee, String priority) {
        double finalFee;

        switch (priority) {
            case ROUTINE:
                finalFee = baseFee;
                break;

            case URGENT:
                finalFee = baseFee * URGENT_SURCHARGE;
                break;

            case EMERGENCY:
                finalFee = baseFee * EMERGENCY_SURCHARGE;
                break;

            default:
                throw new IllegalArgumentException("Invalid priority.");
        }

        return Math.round(finalFee * 100.0) / 100.0;
    }
}
