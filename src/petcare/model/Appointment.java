package petcare.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Represents an appointment booked for a pet at the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Appointment {
    // Appointment information
    private final String id;
    private final LocalDateTime bookingDate;
    private final String ownerId;
    private final String microchipNumber;
    // Appointment details
    private final LocalDateTime appointmentDate;
    private String priority;

    // Attached document filenames
    private final ArrayList<String> documents;

    // Fee information
    private final double baseFee;
    private double fee;

    // Current appointment status
    private String status;

    // Constructor
    public Appointment(
            String id,
            LocalDateTime bookingDate,
            String ownerId,
            String microchipNumber,
            LocalDateTime appointmentDate,
            String priority,
            double baseFee) {

        // Validate appointment ID
        if (id == null || !id.matches("a-[0-9]{10}")) {
            throw new IllegalArgumentException("Invalid appointment ID.");
        }

        // Validate booking date
        if (bookingDate == null) {
            throw new IllegalArgumentException(
                    "Booking date cannot be null.");
        }

        // Validate owner ID
        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        // Validate microchip number
        if (microchipNumber == null ||
                !microchipNumber.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Microchip number must contain exactly 10 digits.");
        }

        // Validate appointment date
        if (appointmentDate == null ||
                appointmentDate.toLocalDate()
                        .isBefore(bookingDate.toLocalDate())) {
            throw new IllegalArgumentException(
                    "Appointment date cannot be before booking date.");
        }

        // Validate priority
        validatePriority(priority);

        // Emergency appointments must be on the booking date
        if (priority.equals("Emergency") &&
                !appointmentDate.toLocalDate()
                        .equals(bookingDate.toLocalDate())) {
            throw new IllegalArgumentException(
                    "Emergency appointments must be on the booking date.");
        }

        // Validate base fee
        if (baseFee <= 0 || !Double.isFinite(baseFee)) {
            throw new IllegalArgumentException(
                    "Base fee must be greater than zero.");
        }

        // Initialize appointment information
        this.id = id;
        this.bookingDate = bookingDate;
        this.ownerId = ownerId;
        this.microchipNumber = microchipNumber;
        this.appointmentDate = appointmentDate;
        this.priority = priority;
        this.baseFee = baseFee;

        // Set initial values
        this.documents = new ArrayList<>();
        this.status = "Scheduled";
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

        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Document filename cannot be empty.");
        }

        // Check exact appointment ID and microchip prefix
        if (!filename.startsWith(prefix)) {
            throw new IllegalArgumentException(
                    "Document must start with Appointment ID and microchip number.");
        }

        // Extract the document name
        String documentName = filename.substring(prefix.length());

        // Validate document name and PDF extension
        if (!documentName.matches(
                "[A-Za-z0-9][A-Za-z0-9 _-]*\\.pdf")) {

            throw new IllegalArgumentException(
                    "Document must follow the format: "
                            + "AppointmentID_MicrochipNumber_DocumentName.pdf");
        }

        // Prevent duplicate document filenames
        if (documents.contains(filename)) {
            throw new IllegalArgumentException(
                    "Document already exists.");
        }

        documents.add(filename);
    }

    // Update appointment status
    public void updateStatus(String newStatus) {

        if ("Scheduled".equals(status) &&
                "InTreatment".equals(newStatus)) {

            status = newStatus;

        } else if ("InTreatment".equals(status) &&
                "Discharged".equals(newStatus)) {

            status = newStatus;

        } else {
            throw new IllegalArgumentException(
                    "Invalid appointment status update.");
        }
    }

    // Upgrade appointment priority
    public void upgradePriority(String newPriority) {

        validatePriority(newPriority);

        if (status.equals("Discharged")) {
            throw new IllegalArgumentException(
                    "Cannot change priority after discharge.");
        }

        if (getPriorityLevel(newPriority) <=
                getPriorityLevel(priority)) {

            throw new IllegalArgumentException(
                    "Priority can only be upgraded.");
        }

        if (newPriority.equals("Emergency") &&
                !appointmentDate.toLocalDate()
                        .equals(bookingDate.toLocalDate())) {

            throw new IllegalArgumentException(
                    "Emergency appointments must be on the booking date.");
        }

        // Update priority and recalculate fee
        priority = newPriority;
        fee = calculateFee(baseFee, priority);
    }

    // Validate appointment priority
    private void validatePriority(String priority) {

        if (priority == null ||
                !(priority.equals("Routine") ||
                        priority.equals("Urgent") ||
                        priority.equals("Emergency"))) {

            throw new IllegalArgumentException(
                    "Invalid appointment priority.");
        }
    }

    // Return priority level
    private int getPriorityLevel(String priority) {

        switch (priority) {
            case "Routine":
                return 1;
            case "Urgent":
                return 2;
            case "Emergency":
                return 3;
            default:
                throw new IllegalArgumentException(
                        "Invalid priority.");
        }
    }

    // Calculate final fee based on priority
    private double calculateFee(double baseFee, String priority) {

        double finalFee;

        switch (priority) {
            case "Routine":
                finalFee = baseFee;
                break;

            case "Urgent":
                finalFee = baseFee * 1.25;
                break;

            case "Emergency":
                finalFee = baseFee * 1.50;
                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid appointment priority.");
        }

        return Math.round(finalFee * 100.0) / 100.0;
    }
}
