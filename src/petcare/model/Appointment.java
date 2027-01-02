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

    private static final double MAX_BASE_FEE = 1_000_000_000_000.0;

    // Basic appointment information.
    private final String id;
    private final LocalDateTime bookingDate;
    private final String ownerId;
    private final String microchipNumber;
    private final String assignedVetId;

    // Details that can change during the appointment.
    private final LocalDateTime appointmentDate;
    private Priority priority;
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    // Stores the names of attached documents.
    private final ArrayList<String> documents = new ArrayList<>();

    // The fee is calculated by the service layer.
    private final double baseFee;
    private double fee;

    // Creates a new Scheduled appointment after checking its information.
    public Appointment(
            String id, LocalDateTime bookingDate, String ownerId,
            String microchipNumber, String assignedVetId,
            LocalDateTime appointmentDate, Priority priority,
            double baseFee, double fee) {
        requireValidSchedule(bookingDate, appointmentDate, priority);
        requireValidIds(id, ownerId, microchipNumber, assignedVetId);
        requireValidBaseFee(baseFee);

        this.id = id;
        this.bookingDate = bookingDate;
        this.ownerId = ownerId;
        this.microchipNumber = microchipNumber;
        this.assignedVetId = assignedVetId;
        this.appointmentDate = appointmentDate;
        this.priority = priority;
        this.baseFee = baseFee;
        this.fee = fee;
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

    public Priority getPriority() {
        return priority;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public boolean isDischarged() {
        return status == AppointmentStatus.DISCHARGED;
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
        if (isDischarged()) {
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
        if (status != AppointmentStatus.SCHEDULED) {
            throw new InvalidStatusTransitionException(
                    "Only a Scheduled appointment can move to InTreatment.");
        }
        status = AppointmentStatus.IN_TREATMENT;
    }

    // Discharges the appointment and stores the final fee.
    public void discharge(double finalFee) {
        checkCanDischarge();
        fee = finalFee;
        status = AppointmentStatus.DISCHARGED;
    }

    public void checkCanDischarge() {
        if (status != AppointmentStatus.IN_TREATMENT) {
            throw new InvalidStatusTransitionException(
                    "Only an InTreatment appointment can be discharged.");
        }
    }

    // Priority management

    // Checks the upgrade rules, in the order the clinic requires.
    public void checkPriorityUpgrade(Priority newPriority) {
        if (isDischarged()) {
            throw new InvalidPriorityUpgradeException(
                    "Cannot change priority after discharge.");
        }

        requirePriority(newPriority);

        if (!newPriority.isHigherThan(priority)) {
            throw new InvalidPriorityUpgradeException(
                    "Priority can only be upgraded.");
        }

        checkDateRules(bookingDate, appointmentDate,
                newPriority == Priority.EMERGENCY);
    }

    public void upgradePriority(Priority newPriority, double newFee) {
        checkPriorityUpgrade(newPriority);
        priority = newPriority;
        fee = newFee;
    }

    // Validation

    // Also used by the booking service, so the date rules are written once.
    public static void checkDateRules(
            LocalDateTime bookingDate, LocalDateTime appointmentDate,
            boolean emergency) {
        if (appointmentDate == null || appointmentDate.toLocalDate()
                .isBefore(bookingDate.toLocalDate())) {
            throw new InvalidAppointmentDateException(
                    "Appointment date cannot be before the booking day.");
        }
        if (emergency && !appointmentDate.toLocalDate()
                .equals(bookingDate.toLocalDate())) {
            throw new InvalidAppointmentDateException(
                    "Emergency appointments must be on the booking date.");
        }
    }

    private static void requireValidSchedule(
            LocalDateTime bookingDate, LocalDateTime appointmentDate,
            Priority priority) {
        if (bookingDate == null) {
            throw new InvalidInputException("Booking date cannot be empty.");
        }
        checkDateRules(bookingDate, appointmentDate,
                priority == Priority.EMERGENCY);
        requirePriority(priority);
    }

    private static void requirePriority(Priority priority) {
        if (priority == null) {
            throw new InvalidInputException("Priority cannot be empty.");
        }
    }

    private static void requireValidIds(
            String id, String ownerId, String microchip, String vetId) {
        InputRules.requireAppointmentId(id);
        InputRules.requireOwnerId(ownerId);
        InputRules.requireMicrochip(microchip);
        InputRules.requireStaffId(vetId);
    }

    private static void requireValidBaseFee(double baseFee) {
        if (baseFee <= 0 || !Double.isFinite(baseFee)) {
            throw new InvalidInputException(
                    "Base fee must be greater than zero.");
        }
        // Larger amounts cannot be rounded to two decimals correctly.
        if (baseFee > MAX_BASE_FEE) {
            throw new InvalidInputException("Base fee is too large.");
        }
    }
}
