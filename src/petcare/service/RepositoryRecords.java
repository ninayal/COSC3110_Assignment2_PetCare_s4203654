package petcare.service;

import petcare.model.ClinicManager;
import petcare.model.ClinicRecords;
import petcare.model.User;
import petcare.repository.AppointmentManageable;
import petcare.repository.PetManageable;
import petcare.repository.UserManageable;

/**
 * Answers the account questions from the stored records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class RepositoryRecords implements ClinicRecords {

    private final UserManageable users;
    private final PetManageable pets;
    private final AppointmentManageable appointments;

    public RepositoryRecords(
            UserManageable users, PetManageable pets,
            AppointmentManageable appointments) {
        this.users = users;
        this.pets = pets;
        this.appointments = appointments;
    }

    @Override
    public boolean hasActivePets(String ownerId) {
        return !pets.filter(pet ->
                        pet.getOwnerId().equals(ownerId) && pet.isActive())
                .isEmpty();
    }

    @Override
    public boolean hasOpenAppointments(String vetStaffId) {
        return !appointments.filter(appointment ->
                        appointment.getAssignedVetId().equals(vetStaffId)
                                && !appointment.isDischarged())
                .isEmpty();
    }

    @Override
    public long countActiveManagers() {
        return users.getByType(ClinicManager.class).stream()
                .filter(User::isActive)
                .count();
    }
}
