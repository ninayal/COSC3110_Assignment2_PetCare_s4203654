package petcare.service;

import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityConstraintException;
import petcare.exception.EntityNotFoundException;
import petcare.model.AuditAction;
import petcare.model.ClinicRecords;
import petcare.model.InputRules;
import petcare.model.Owner;
import petcare.model.Role;
import petcare.model.Staff;
import petcare.model.StaffFactory;
import petcare.model.User;
import petcare.model.UserStatus;
import petcare.repository.UserManageable;

import java.util.List;

/**
 * Account management for the clinic manager.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class UserService {

    private final UserManageable users;
    private final ClinicRecords records;
    private final OwnerService ownerService;
    private final AuthService auth;
    private final AuditService audit;

    public UserService(
            UserManageable users,
            ClinicRecords records,
            OwnerService ownerService,
            AuthService auth,
            AuditService audit
    ) {
        this.users = users;
        this.records = records;
        this.ownerService = ownerService;
        this.auth = auth;
        this.audit = audit;
    }

    public List<Staff> getActiveStaff() {
        auth.require(Role.MANAGER);
        return users.getByType(Staff.class).stream()
                .filter(User::isActive)
                .toList();
    }

    public List<Owner> getActiveOwners() {
        auth.require(Role.MANAGER);
        return users.getByType(Owner.class).stream()
                .filter(User::isActive)
                .toList();
    }

    public List<User> getInactiveUsers() {
        auth.require(Role.MANAGER);
        return users.filter(user -> !user.isActive());
    }

    // Owner accounts are created with their details in OwnerService.
    public void addStaff(
            Role role, String username, String password, String fullName,
            String email, String staffId, String shiftSchedule) {
        auth.require(Role.MANAGER);

        Staff staff = StaffFactory.create(role, ownerService.getNextUserId(),
                username, password, fullName, email, UserStatus.ACTIVE,
                staffId, shiftSchedule);

        boolean staffIdTaken = !users.filter(
                user -> user.getRoleId().equals(staffId)).isEmpty();

        if (staffIdTaken) {
            throw new DuplicateEntityException("Staff ID already exists.");
        }
        ownerService.checkUsername(staff.getUsername(), null);
        users.add(staff);
        audit.record(AuditAction.ADD, staff.getUserId());
    }

    public void updateStaff(
            String userId, String username, String password,
            String fullName, String email, String shiftSchedule) {
        auth.require(Role.MANAGER);
        Staff staff = requireActiveStaff(userId);

        // Validate everything first so a bad value changes nothing.
        Staff checked = StaffFactory.create(staff.getRole(), userId, username,
                password, fullName, email, UserStatus.ACTIVE,
                staff.getStaffId(), shiftSchedule);
        ownerService.checkUsername(checked.getUsername(), staff);

        staff.copyAccountDetails(checked);
        staff.setShiftSchedule(checked.getShiftSchedule());
        users.update(staff);
        audit.record(AuditAction.UPDATE, userId);
    }

    // Soft delete: the account stays on file but cannot log in.
    public void deactivateUser(String userId) {
        auth.require(Role.MANAGER);
        InputRules.requireUserId(userId);
        User user = users.getById(userId);

        if (user == null || !user.isActive()) {
            throw new EntityNotFoundException("Active account not found.");
        }
        if (user == auth.getCurrentUser()) {
            throw new EntityConstraintException(
                    "You cannot deactivate your own account.");
        }
        user.checkCanDeactivate(records);
        users.softDelete(userId);
        audit.record(AuditAction.SOFT_DELETE, user.getAuditTarget());
    }

    public void restoreUser(String userId) {
        auth.require(Role.MANAGER);
        InputRules.requireUserId(userId);
        User user = users.getById(userId);

        if (user == null || user.isActive()) {
            throw new EntityNotFoundException("Inactive account not found.");
        }
        user.setStatus(UserStatus.ACTIVE);
        users.update(user);
        audit.record(AuditAction.RESTORE, user.getAuditTarget());
    }

    private Staff requireActiveStaff(String userId) {
        InputRules.requireUserId(userId);

        return getActiveStaff().stream()
                .filter(staff -> staff.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Active staff account not found."));
    }
}
