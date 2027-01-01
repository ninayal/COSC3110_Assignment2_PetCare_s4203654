package petcare.model;

import petcare.exception.InvalidInputException;

/**
 * Creates the Staff subclass that matches a role.
 * Used both when loading the file and when a manager adds staff.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public final class StaffFactory {

    private StaffFactory() {
    }

    public static Staff create(
            Role role, String userId, String username, String password,
            String fullName, String email, UserStatus status,
            String staffId, String shiftSchedule) {
        return switch (role) {
            case MANAGER -> new ClinicManager(userId, username, password,
                    fullName, email, status, staffId, shiftSchedule);
            case VET -> new Veterinarian(userId, username, password,
                    fullName, email, status, staffId, shiftSchedule);
            case RECEPTIONIST -> new Receptionist(userId, username, password,
                    fullName, email, status, staffId, shiftSchedule);
            case OWNER -> throw new InvalidInputException(
                    "Add owners from the Owner Directory.");
        };
    }
}
