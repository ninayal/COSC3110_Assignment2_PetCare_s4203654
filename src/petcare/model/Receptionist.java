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
        System.out.println("  PetCare > RECEPTIONIST");
        System.out.println("  Welcome, " + getFullName()
                + " - registration, bookings and priorities");
    }
}
