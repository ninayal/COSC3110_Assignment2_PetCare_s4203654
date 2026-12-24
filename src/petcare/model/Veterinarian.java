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
        System.out.println("=== VETERINARIAN: " + getFullName() + " ===");
        System.out.println("- Triage queue");
        System.out.println("- Update status of my appointments");
        System.out.println("- Attach documents to my appointments");
        System.out.println("- Search pets and appointments");
    }
}
