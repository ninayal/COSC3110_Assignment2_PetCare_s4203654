package petcare.model;

import java.util.List;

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
        this.staffId = InputRules.requireStaffId(staffId);
        setShiftSchedule(shiftSchedule);
    }

    @Override
    public String getRoleId() {
        return staffId;
    }

    @Override
    public List<String> getExtraFields() {
        return List.of(staffId, shiftSchedule);
    }

    public String getStaffId() {
        return staffId;
    }

    public String getShiftSchedule() {
        return shiftSchedule;
    }

    public void setShiftSchedule(String shiftSchedule) {
        this.shiftSchedule =
                InputRules.requireText(shiftSchedule, "Shift schedule");
    }
}
