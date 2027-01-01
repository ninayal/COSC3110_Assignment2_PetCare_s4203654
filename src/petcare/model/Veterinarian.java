package petcare.model;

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

    @Override
    public void displayDashboard() {
        System.out.println("  PetCare > VETERINARIAN");
        System.out.println("  Welcome, " + getFullName()
                + " - treat your own cases, view records");
    }
}
