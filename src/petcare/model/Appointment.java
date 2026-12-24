package petcare.model;

import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityConstraintException;
import petcare.exception.InvalidAppointmentDateException;
import petcare.exception.InvalidInputException;
import petcare.exception.InvalidPriorityUpgradeException;
import petcare.exception.InvalidStatusTransitionException;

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

    // Basic appointment information.
    private final String id;
    private final LocalDateTime bookingDate;
    private final String ownerId;
    private final String microchipNumber;
    private final String assignedVetId;

    // Details that can change during the appointment.
    private final LocalDateTime appointmentDate;
    private String priority;
    private String status;

    // Stores the names of attached documents.
    private final ArrayList<String> documents;

    // The fee is calculated by the service layer.
    private final double baseFee;
    private double fee;

    // Creates a new Scheduled appointment after checking its information.
    public Appointment(
            String id,
            LocalDateTime bookingDate,
            String ownerId,
            String microchipNumber,
            String assignedVetId,
            LocalDateTime appointmentDate,
            String priority,
            double baseFee,
            double fee
    ) {
        validateBookingDate(bookingDate);
        validateAppointmentDate(bookingDate, appointmentDate);
        validatePriority(priority);
        validateEmergencyDate(bookingDate, appointmentDate, priority);
        validateId(id);
        validateOwnerId(ownerId);
        validateMicrochipNumber(microchipNumber);
        validateVetId(assignedVetId);
        validateBaseFee(baseFee);

        this.id = id;
        this.bookingDate = bookingDate;
        this.ownerId = ownerId;
        this.microchipNumber = microchipNumber;
        this.assignedVetId = assignedVetId;
        this.appointmentDate = appointmentDate;
        this.priority = priority;
        this.baseFee = baseFee;
        this.fee = fee;
        this.documents = new ArrayList<>();
        this.status = SCHEDULED;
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

    public String getAssignedVetId() {
        return assignedVetId;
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

    // Adds a PDF named AppointmentId_MicrochipNumber_DocName.pdf.
    public void addDocument(String filename) {
        if (DISCHARGED.equals(status)) {
            throw new EntityConstraintException(
                    "Cannot attach documents after discharge.");
        }

        String pattern = id + "_" + microchipNumber + "_[A-Za-z0-9-]+\\.pdf";

        if (filename == null || !filename.matches(pattern)) {
            throw new InvalidInputException(
                    "Document name may only use letters, digits and hyphens, "
                            + "and must end with .pdf.");
        }

        if (documents.contains(filename)) {
            throw new DuplicateEntityException("Document already exists.");
        }

        documents.add(filename);
    }

    // Status management

    // Moves a Scheduled appointment into treatment.
    public void startTreatment() {
        if (!SCHEDULED.equals(status)) {
            throw new InvalidStatusTransitionException(
                    "Only a Scheduled appointment can move to InTreatment.");
        }
        status = IN_TREATMENT;
    }

    // Discharges the appointment and stores the final fee.
    public void discharge(double finalFee) {
        checkCanDischarge();
        fee = finalFee;
        status = DISCHARGED;
    }

    public void checkCanDischarge() {
        if (!IN_TREATMENT.equals(status)) {
            throw new InvalidStatusTransitionException(
                    "Only an InTreatment appointment can be discharged.");
        }
    }

    // Priority management

    // Checks the upgrade rules, in the order the clinic requires.
    public void checkPriorityUpgrade(String newPriority) {
        if (DISCHARGED.equals(status)) {
            throw new InvalidPriorityUpgradeException(
                    "Cannot change priority after discharge.");
        }

        validatePriority(newPriority);

        if (getPriorityLevel(newPriority) <= getPriorityLevel(priority)) {
            throw new InvalidPriorityUpgradeException(
                    "Priority can only be upgraded.");
        }

        validateEmergencyDate(bookingDate, appointmentDate, newPriority);
    }

    public void upgradePriority(String newPriority, double newFee) {
        checkPriorityUpgrade(newPriority);
        priority = newPriority;
        fee = newFee;
    }

    // Private validation methods

    private void validateId(String id) {
        if (id == null || !id.matches("a-[0-9]{10}")) {
            throw new InvalidInputException("Invalid appointment ID.");
        }
    }

    private void validateBookingDate(LocalDateTime bookingDate) {
        if (bookingDate == null) {
            throw new InvalidInputException("Booking date cannot be empty.");
        }
    }

    private void validateOwnerId(String ownerId) {
        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {
            throw new InvalidInputException("Invalid owner ID.");
        }
    }

    private void validateMicrochipNumber(String microchipNumber) {
        if (microchipNumber == null
                || !microchipNumber.matches("[0-9]{10}")) {
            throw new InvalidInputException(
                    "Microchip number must contain exactly 10 digits.");
        }
    }

    private void validateVetId(String vetId) {
        if (vetId == null || !vetId.matches("s-[0-9]{5}")) {
            throw new InvalidInputException("Invalid veterinarian ID.");
        }
    }

    // The appointment can be any time on or after the booking day.
    private void validateAppointmentDate(
            LocalDateTime bookingDate,
            LocalDateTime appointmentDate
    ) {
        if (appointmentDate == null || appointmentDate.toLocalDate()
                .isBefore(bookingDate.toLocalDate())) {
            throw new InvalidAppointmentDateException(
                    "Appointment date cannot be before the booking day.");
        }
    }

    private void validatePriority(String priority) {
        if (!ROUTINE.equals(priority)
                && !URGENT.equals(priority)
                && !EMERGENCY.equals(priority)) {
            throw new InvalidInputException(
                    "Priority must be Routine, Urgent or Emergency.");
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
            throw new InvalidAppointmentDateException(
                    "Emergency appointments must be on the booking date.");
        }
    }

    private void validateBaseFee(double baseFee) {
        if (baseFee <= 0 || !Double.isFinite(baseFee)) {
            throw new InvalidInputException(
                    "Base fee must be greater than zero.");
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
                throw new InvalidInputException("Invalid priority.");
        }
    }
}
