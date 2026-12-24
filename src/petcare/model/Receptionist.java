package petcare.model;

/**
 * Represents a receptionist who handles registration and bookings.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Receptionist extends Staff {

    public Receptionist(
            String userId,
            String username,
            String password,
            String fullName,
            String email,
            UserStatus status,
            String staffId,
            String shiftSchedule
    ) {
        super(userId, username, password, fullName, email, Role.RECEPTIONIST,
                status, staffId, shiftSchedule);
    }

    @Override
    public void displayDashboard() {
        System.out.println("=== RECEPTIONIST: " + getFullName() + " ===");
        System.out.println("- Owners and pets");
        System.out.println("- Book appointments");
        System.out.println("- Upgrade priority");
        System.out.println("- Wellness plan alerts");
        System.out.println("- Search records");
    }
}
