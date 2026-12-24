package petcare.model;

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

    @Override
    public void displayDashboard() {
        System.out.println("=== CLINIC MANAGER: " + getFullName() + " ===");
        System.out.println("- Accounts, owners and pets");
        System.out.println("- Appointments and triage queue");
        System.out.println("- Wellness plan alerts");
        System.out.println("- Reports");
        System.out.println("- Audit log");
    }
}
