package petcare.model;

import petcare.exception.EntityConstraintException;

/**
 * Represents a veterinarian who treats pets.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Veterinarian extends Staff {

    public Veterinarian(
            String userId,
            String username,
            String password,
            String fullName,
            String email,
            UserStatus status,
            String staffId,
            String shiftSchedule
    ) {
        super(userId, username, password, fullName, email, Role.VET,
                status, staffId, shiftSchedule);
    }

    // Open cases still need their veterinarian.
    @Override
    public void checkCanDeactivate(ClinicRecords records) {
        if (records.hasOpenAppointments(getStaffId())) {
            throw new EntityConstraintException(
                    "This veterinarian still has appointments "
                            + "that are not discharged.");
        }
    }

    // Vets may only change the appointments assigned to them.
    @Override
    public boolean canTreat(Appointment appointment) {
        return getStaffId().equals(appointment.getAssignedVetId());
    }

    @Override
    public void displayDashboard() {
        System.out.println("  PetCare > VETERINARIAN");
        System.out.println("  Welcome, " + getFullName()
                + " - treat your own cases, view records");
    }
}
