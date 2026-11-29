package petcare.model;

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

    // Appointment information
    private final String id;
    private final LocalDateTime bookingDate;
    private final String ownerId;
    private final String microchipNumber;

    // Appointment details
    private final LocalDateTime appointmentDate;
    private String priority;
    private String status;

    // Attached document filenames
    private final ArrayList<String> documents;

    // Fee information
    private final double baseFee;
    private double fee;

    /**
     * Creates a new appointment after validating its information.
     *
     * @param id              appointment identifier
     * @param bookingDate     date the appointment was booked
     * @param ownerId         registered owner identifier
     * @param microchipNumber pet microchip number
     * @param appointmentDate scheduled appointment date
     * @param priority        appointment priority
     * @param baseFee         original appointment fee
     */
    public Appointment(String id, LocalDateTime bookingDate, String ownerId, String microchipNumber, LocalDateTime appointmentDate, String priority, double baseFee) {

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

    // ==============================
    // GETTERS
    // ==============================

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

    /**
     * Returns a copy of the attached document filenames.
     *
     * @return document collection copy
     */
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

    // ==============================
    // DOCUMENT MANAGEMENT
    // ==============================

    /**
     * Adds a PDF document using the required filename format.
     * <p>
     * The filename must start with the appointment ID and
     * microchip number, followed by a document name and .pdf.
     *
     * @param filename PDF document filename
     */
    public void addDocument(String filename) {

        String prefix = id + "_" + microchipNumber + "_";

        if (filename == null || !filename.startsWith(prefix) || !filename.endsWith(".pdf") || filename.length() <= prefix.length() + 4) {

            throw new IllegalArgumentException("Invalid document filename format.");
        }

        if (documents.contains(filename)) {
            throw new IllegalArgumentException("Document already exists.");
        }

        documents.add(filename);
    }

    // ==============================
    // STATUS MANAGEMENT
    // ==============================

    /**
     * Updates the appointment status following the required sequence.
     * <p>
     * Scheduled -> InTreatment -> Discharged
     *
     * @param newStatus requested appointment status
     */
    public void updateStatus(String newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException("Appointment status cannot be null.");
        }

        if (SCHEDULED.equals(status) && IN_TREATMENT.equals(newStatus)) {

            status = newStatus;

        } else if (IN_TREATMENT.equals(status) && DISCHARGED.equals(newStatus)) {

            status = newStatus;

        } else {
            throw new IllegalArgumentException("Invalid appointment status update.");
        }
    }

    // ==============================
    // PRIORITY MANAGEMENT
    // ==============================

    /**
     * Upgrades appointment priority without allowing downgrades.
     * <p>
     * Routine -> Urgent -> Emergency
     *
     * @param newPriority requested priority
     */
    public void upgradePriority(String newPriority) {

        validatePriority(newPriority);

        if (DISCHARGED.equals(status)) {
            throw new IllegalArgumentException("Cannot change priority after discharge.");
        }

        if (getPriorityLevel(newPriority) <= getPriorityLevel(priority)) {

            throw new IllegalArgumentException("Priority can only be upgraded.");
        }

        validateEmergencyDate(bookingDate, appointmentDate, newPriority);

        priority = newPriority;

        // Recalculate from original base fee
        fee = calculateFee(baseFee, priority);
    }

    // ==============================
    // PRIVATE VALIDATION METHODS
    // ==============================

    private void validateId(String id) {

        if (id == null || !id.matches("a-[0-9]{10}")) {
            throw new IllegalArgumentException("Invalid appointment ID.");
        }
    }

    private void validateBookingDate(LocalDateTime bookingDate) {

        if (bookingDate == null) {
            throw new IllegalArgumentException("Booking date cannot be null.");
        }
    }

    private void validateOwnerId(String ownerId) {

        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }
    }

    private void validateMicrochipNumber(String microchipNumber) {

        if (microchipNumber == null || !microchipNumber.matches("[0-9]{10}")) {

            throw new IllegalArgumentException("Microchip number must contain exactly 10 digits.");
        }
    }

    private void validateAppointmentDate(LocalDateTime bookingDate, LocalDateTime appointmentDate) {

        if (appointmentDate == null || appointmentDate.toLocalDate().isBefore(bookingDate.toLocalDate())) {

            throw new IllegalArgumentException("Appointment date cannot be before booking date.");
        }
    }

    private void validatePriority(String priority) {

        if (!ROUTINE.equals(priority) && !URGENT.equals(priority) && !EMERGENCY.equals(priority)) {

            throw new IllegalArgumentException("Invalid appointment priority.");
        }
    }

    private void validateEmergencyDate(LocalDateTime bookingDate, LocalDateTime appointmentDate, String priority) {

        if (EMERGENCY.equals(priority) && !appointmentDate.toLocalDate().equals(bookingDate.toLocalDate())) {

            throw new IllegalArgumentException("Emergency appointments must be on the booking date.");
        }
    }

    private void validateBaseFee(double baseFee) {

        if (baseFee <= 0 || !Double.isFinite(baseFee)) {
            throw new IllegalArgumentException("Base fee must be greater than zero.");
        }
    }

    // ==============================
    // PRIVATE BUSINESS LOGIC
    // ==============================

    /**
     * Returns the numerical priority level.
     *
     * @param priority appointment priority
     * @return priority level
     */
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

    /**
     * Calculates the final fee based on appointment priority.
     *
     * @param baseFee  original appointment fee
     * @param priority appointment priority
     * @return calculated fee rounded to two decimal places
     */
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
