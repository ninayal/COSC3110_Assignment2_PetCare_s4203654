package petcare.service;

import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityNotFoundException;
import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.repository.AppointmentManageable;
import java.util.List;

/**
 * Business rules for appointments.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentService {

    private final AppointmentManageable appointments;
    private final OwnerService ownerService;
    private final PetService petService;

    public AppointmentService(
            AppointmentManageable appointments,
            OwnerService ownerService,
            PetService petService
    ) {
        this.appointments = appointments;
        this.ownerService = ownerService;
        this.petService = petService;
    }

    public List<Appointment> getAllAppointments() {
        return appointments.getAll();
    }

    public Appointment findAppointmentById(String appointmentId) {
        return appointments.getById(appointmentId);
    }

    public void addAppointment(Appointment appointment) {
        if (appointments.getById(appointment.getId()) != null) {
            throw new DuplicateEntityException(
                    "Appointment ID already exists.");
        }
        if (ownerService.findOwnerById(appointment.getOwnerId()) == null) {
            throw new EntityNotFoundException("Owner does not exist.");
        }

        Pet pet = petService.findPetByMicrochip(
                appointment.getMicrochipNumber());

        if (pet == null) {
            throw new EntityNotFoundException("Pet does not exist.");
        }
        if (!pet.getOwnerId().equals(appointment.getOwnerId())) {
            throw new IllegalArgumentException(
                    "Pet does not belong to this owner.");
        }
        if (!appointment.getAppointmentDate()
                .isBefore(pet.getWellnessPlanExpiryDate())) {
            throw new IllegalArgumentException(
                    "Appointment must be before the wellness plan expiry date.");
        }
        appointments.add(appointment);
    }

    public void updateAppointmentStatus(
            String appointmentId, String newStatus) {
        Appointment appointment = requireAppointment(appointmentId);

        appointment.updateStatus(newStatus);
        appointments.update(appointment);
        recordSpending(appointment);
    }

    public void upgradeAppointmentPriority(
            String appointmentId, String newPriority) {
        Appointment appointment = requireAppointment(appointmentId);

        appointment.upgradePriority(newPriority);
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

    private Appointment requireAppointment(String appointmentId) {
        Appointment appointment = appointments.getById(appointmentId);

        if (appointment == null) {
            throw new EntityNotFoundException("Appointment not found.");
        }
        return appointment;
    }
}
