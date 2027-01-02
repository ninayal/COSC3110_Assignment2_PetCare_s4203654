package petcare.service;

import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityConstraintException;
import petcare.exception.EntityNotFoundException;
import petcare.exception.InvalidAppointmentDateException;
import petcare.exception.InvalidStatusTransitionException;
import petcare.exception.UnauthorizedAccessException;
import petcare.model.Appointment;
import petcare.model.AppointmentStatus;
import petcare.model.AuditAction;
import petcare.model.InputRules;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Priority;
import petcare.model.Role;
import petcare.model.User;
import petcare.model.Veterinarian;
import petcare.repository.AppointmentManageable;
import petcare.repository.UserManageable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/**
 * Business rules for appointments.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentService {

    private final AppointmentManageable appointments;
    private final UserManageable users;
    private final OwnerService ownerService;
    private final PetService petService;
    private final PricingService pricing;
    private final AuthService auth;
    private final AuditService audit;

    public AppointmentService(
            AppointmentManageable appointments,
            UserManageable users,
            OwnerService ownerService,
            PetService petService,
            PricingService pricing,
            AuthService auth,
            AuditService audit
    ) {
        this.appointments = appointments;
        this.users = users;
        this.ownerService = ownerService;
        this.petService = petService;
        this.pricing = pricing;
        this.auth = auth;
        this.audit = audit;
    }

    public List<Appointment> getAllAppointments() {
        auth.require(Role.MANAGER, Role.VET, Role.RECEPTIONIST);
        return appointments.getAll();
    }

    // The logged in owner's billing history, newest first.
    public List<Appointment> getOwnAppointments() {
        Owner owner = ownerService.getOwnProfile();

        return appointments.filter(appointment -> appointment.getOwnerId()
                        .equals(owner.getOwnerId()))
                .stream()
                .sorted(Comparator
                        .comparing(Appointment::getAppointmentDate)
                        .reversed())
                .toList();
    }

    public List<Veterinarian> getActiveVeterinarians() {
        auth.require(Role.MANAGER, Role.VET, Role.RECEPTIONIST);
        return users.getByType(Veterinarian.class).stream()
                .filter(Veterinarian::isActive)
                .toList();
    }

    // Books an appointment. Date rules are checked before other rules.
    public Appointment bookAppointment(
            String id, String ownerId, String microchipNumber,
            String vetId, LocalDateTime appointmentDate,
            String priorityText, double baseFee) {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
        LocalDateTime bookingDate =
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Pet pet = petService.findPetByMicrochip(microchipNumber);

        // Order required by the clinic: date rules, then input rules.
        checkBookingDates(bookingDate, appointmentDate,
                Priority.EMERGENCY.toString().equals(priorityText), pet);
        checkIdFormats(id, ownerId, microchipNumber, vetId);
        checkBookingParties(id, ownerId, pet, vetId);

        Priority priority = Priority.fromLabel(priorityText);
        Appointment appointment = new Appointment(
                id, bookingDate, ownerId, microchipNumber, vetId,
                appointmentDate, priority, baseFee,
                pricing.getPriorityFee(baseFee, priority));
        appointments.add(appointment);
        audit.record(AuditAction.ADD, id);
        return appointment;
    }

    // The ID must be new, and the owner, pet and vet must all be active.
    private void checkBookingParties(
            String id, String ownerId, Pet pet, String vetId) {
        if (appointments.getById(id) != null) {
            throw new DuplicateEntityException(
                    "Appointment ID already exists.");
        }
        if (ownerService.findOwnerById(ownerId) == null) {
            throw new EntityNotFoundException(
                    "Owner does not exist or is inactive.");
        }
        if (pet == null) {
            throw new EntityNotFoundException(
                    "Pet does not exist or is inactive.");
        }
        if (!pet.getOwnerId().equals(ownerId)) {
            throw new EntityConstraintException(
                    "Pet does not belong to this owner.");
        }
        if (getActiveVeterinarians().stream()
                .noneMatch(vet -> vet.getStaffId().equals(vetId))) {
            throw new EntityNotFoundException(
                    "Veterinarian does not exist or is inactive.");
        }
    }

    private void checkBookingDates(
            LocalDateTime bookingDate, LocalDateTime appointmentDate,
            boolean emergency, Pet pet) {
        Appointment.checkDateRules(bookingDate, appointmentDate, emergency);

        if (pet != null && !pet.isCoveredOn(appointmentDate)) {
            throw new InvalidAppointmentDateException(
                    "Appointment must be before the wellness plan "
                            + "expiry date.");
        }
    }

    private void checkIdFormats(
            String id, String ownerId, String microchipNumber, String vetId) {
        InputRules.requireAppointmentId(id);
        InputRules.requireOwnerId(ownerId);
        InputRules.requireMicrochip(microchipNumber);
        InputRules.requireStaffId(vetId);
    }

    public void updateAppointmentStatus(
            String appointmentId, AppointmentStatus newStatus) {
        Appointment appointment = requireOwnCase(appointmentId);

        if (newStatus == AppointmentStatus.IN_TREATMENT) {
            appointment.startTreatment();
            appointments.update(appointment);
        } else if (newStatus == AppointmentStatus.DISCHARGED) {
            discharge(appointment);
        } else {
            throw new InvalidStatusTransitionException(
                    "Status can only move forward one step.");
        }
        audit.record(AuditAction.STATUS_CHANGE, appointmentId);
    }

    // Read before discharging, because the visit then adds to the spending.
    public LoyaltyTier getTierForDischarge(String appointmentId) {
        Appointment appointment = requireOwnCase(appointmentId);
        Owner owner =
                ownerService.findAnyOwnerById(appointment.getOwnerId());

        if (owner == null) {
            throw new EntityNotFoundException("Owner not found.");
        }
        return pricing.getTier(owner.getTotalDischargedSpending());
    }

    // The base fee after the priority multiplier, before any discount.
    public double getPriorityFee(Appointment appointment) {
        return pricing.getPriorityFee(
                appointment.getBaseFee(), appointment.getPriority());
    }

    // The discount uses the tier the owner had before this visit.
    private void discharge(Appointment appointment) {
        appointment.checkCanDischarge();

        Owner owner =
                ownerService.findAnyOwnerById(appointment.getOwnerId());

        if (owner == null) {
            throw new EntityNotFoundException("Owner not found.");
        }

        appointment.discharge(pricing.getFinalFee(
                appointment.getBaseFee(), appointment.getPriority(),
                owner.getTotalDischargedSpending()));
        appointments.update(appointment);
        owner.addDischargedSpending(appointment.getFee());
    }

    public void upgradeAppointmentPriority(
            String appointmentId, Priority newPriority) {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
        Appointment appointment = requireAppointment(appointmentId);

        appointment.checkPriorityUpgrade(newPriority);
        appointment.upgradePriority(newPriority, pricing.getPriorityFee(
                appointment.getBaseFee(), newPriority));
        appointments.update(appointment);
        audit.record(AuditAction.PRIORITY_CHANGE, appointmentId);
    }

    public void addAppointmentDocument(
            String appointmentId, String documentName) {
        Appointment appointment = requireOwnCase(appointmentId);

        appointment.addDocument(documentName);
        appointments.update(appointment);
        audit.record(AuditAction.DOCUMENT_ADDED, appointmentId);
    }

    // Works out every owner's spending after the data is loaded.
    public void loadSpending() {
        appointments.getAll().forEach(this::recordSpending);
    }

    private void recordSpending(Appointment appointment) {
        Owner owner =
                ownerService.findAnyOwnerById(appointment.getOwnerId());

        if (owner != null && appointment.isDischarged()) {
            owner.addDischargedSpending(appointment.getFee());
        }
    }

    // Staff can read any appointment, an owner only their own.
    public Appointment requireAppointment(String appointmentId) {
        User user = auth.getCurrentUser();
        InputRules.requireAppointmentId(appointmentId);
        Appointment appointment = appointments.getById(appointmentId);

        if (appointment == null) {
            throw new EntityNotFoundException("Appointment not found.");
        }
        if (!user.canView(appointment)) {
            throw new UnauthorizedAccessException(
                    "You can only view your own appointments.");
        }
        return appointment;
    }

    // Managers may change any case, vets only their own.
    private Appointment requireOwnCase(String appointmentId) {
        auth.require(Role.MANAGER, Role.VET);
        Appointment appointment = requireAppointment(appointmentId);

        if (!auth.getCurrentUser().canTreat(appointment)) {
            throw new UnauthorizedAccessException(
                    "This appointment is assigned to another veterinarian.");
        }
        return appointment;
    }
}
