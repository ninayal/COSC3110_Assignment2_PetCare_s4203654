package petcare.model;

/**
 * Represents a staff member working at the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public abstract class Staff extends User {

    private final String staffId;
    private String shiftSchedule;

    protected Staff(
            String userId,
            String username,
            String password,
            String fullName,
            String email,
            Role role,
            UserStatus status,
            String staffId,
            String shiftSchedule
    ) {
        super(userId, username, password, fullName, email, role, status);
        this.staffId = requireFormat(
                staffId, "s-[0-9]{5}", "Staff ID must be s- and 5 digits.");
        setShiftSchedule(shiftSchedule);
    }

    public String getStaffId() {
        return staffId;
    }

    public String getShiftSchedule() {
        return shiftSchedule;
    }

    public void setShiftSchedule(String shiftSchedule) {
        this.shiftSchedule = requireText(shiftSchedule, "Shift schedule");
    }
}
