package petcare.model;

import petcare.exception.EntityConstraintException;

/**
 * Represents the manager of the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ClinicManager extends Staff {

    public ClinicManager(
            String userId,
            String username,
            String password,
            String fullName,
            String email,
            UserStatus status,
            String staffId,
            String shiftSchedule
    ) {
        super(userId, username, password, fullName, email, Role.MANAGER,
                status, staffId, shiftSchedule);
    }

    // The clinic must always keep one manager.
    @Override
    public void checkCanDeactivate(ClinicRecords records) {
        if (records.countActiveManagers() == 1) {
            throw new EntityConstraintException(
                    "Cannot deactivate the last active manager.");
        }
    }

    @Override
    public boolean canTreat(Appointment appointment) {
        return true;
    }

    @Override
    public void displayDashboard() {
        System.out.println("  PetCare > CLINIC MANAGER");
        System.out.println("  Welcome, " + getFullName()
                + " - full access to records, reports and audit");
    }
}
