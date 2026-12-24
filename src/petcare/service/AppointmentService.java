package petcare.service;

import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityConstraintException;
import petcare.exception.EntityNotFoundException;
import petcare.exception.InvalidAppointmentDateException;
import petcare.exception.InvalidStatusTransitionException;
import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.User;
import petcare.model.Veterinarian;
import petcare.repository.AppointmentManageable;
import petcare.repository.UserManageable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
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

    public AppointmentService(
            AppointmentManageable appointments,
            UserManageable users,
            OwnerService ownerService,
            PetService petService,
            PricingService pricing
    ) {
        this.appointments = appointments;
        this.users = users;
        this.ownerService = ownerService;
        this.petService = petService;
        this.pricing = pricing;
    }

    public List<Appointment> getAllAppointments() {
        return appointments.getAll();
    }

    public Appointment findAppointmentById(String appointmentId) {
        return appointments.getById(appointmentId);
    }

    public List<Veterinarian> getActiveVeterinarians() {
        ArrayList<Veterinarian> vets = new ArrayList<>();

        for (User user : users.getAll()) {
            if (user instanceof Veterinarian vet && vet.isActive()) {
                vets.add(vet);
            }
        }
        return vets;
    }

    // Books an appointment. Date rules are checked before other rules.
    public Appointment bookAppointment(
            String id, String ownerId, String microchipNumber,
            String vetId, LocalDateTime appointmentDate,
            String priority, double baseFee) {
        LocalDateTime bookingDate =
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Pet pet = petService.findPetByMicrochip(microchipNumber);

        checkBookingDates(bookingDate, appointmentDate, priority, pet);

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

        Appointment appointment = new Appointment(
                id, bookingDate, ownerId, microchipNumber, vetId,
                appointmentDate, priority, baseFee,
                pricing.getPriorityFee(baseFee, priority));
        appointments.add(appointment);
        return appointment;
    }

    private void checkBookingDates(
            LocalDateTime bookingDate, LocalDateTime appointmentDate,
            String priority, Pet pet) {
        if (appointmentDate.toLocalDate()
                .isBefore(bookingDate.toLocalDate())) {
            throw new InvalidAppointmentDateException(
                    "Appointment date cannot be before the booking day.");
        }
        if ("Emergency".equals(priority) && !appointmentDate.toLocalDate()
                .equals(bookingDate.toLocalDate())) {
            throw new InvalidAppointmentDateException(
                    "Emergency appointments must be on the booking date.");
        }
        if (pet != null && !appointmentDate
                .isBefore(pet.getWellnessPlanExpiryDate())) {
            throw new InvalidAppointmentDateException(
                    "Appointment must be before the wellness plan expiry date.");
        }
    }

    public void updateAppointmentStatus(
            String appointmentId, String newStatus) {
        Appointment appointment = requireAppointment(appointmentId);

        if ("InTreatment".equals(newStatus)) {
            appointment.startTreatment();
            appointments.update(appointment);
        } else if ("Discharged".equals(newStatus)) {
            discharge(appointment);
        } else {
            throw new InvalidStatusTransitionException(
                    "Status can only move forward one step.");
        }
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
            String appointmentId, String newPriority) {
        Appointment appointment = requireAppointment(appointmentId);

        appointment.checkPriorityUpgrade(newPriority);
        appointment.upgradePriority(newPriority, pricing.getPriorityFee(
                appointment.getBaseFee(), newPriority));
        appointments.update(appointment);
    }

    public void addAppointmentDocument(
            String appointmentId, String documentName) {
        Appointment appointment = requireAppointment(appointmentId);

        appointment.addDocument(documentName);
        appointments.update(appointment);
    }

    // Works out every owner's spending after the data is loaded.
    public void loadSpending() {
        appointments.getAll().forEach(this::recordSpending);
    }

    private void recordSpending(Appointment appointment) {
        Owner owner =
                ownerService.findAnyOwnerById(appointment.getOwnerId());

        if (owner != null && "Discharged".equals(appointment.getStatus())) {
            owner.addDischargedSpending(appointment.getFee());
        }
    }

    public Appointment requireAppointment(String appointmentId) {
        Appointment appointment = appointments.getById(appointmentId);

        if (appointment == null) {
            throw new EntityNotFoundException("Appointment not found.");
        }
        return appointment;
    }
}
