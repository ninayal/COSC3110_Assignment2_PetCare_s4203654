package petcare.service;

import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityConstraintException;
import petcare.exception.EntityNotFoundException;
import petcare.exception.InvalidInputException;
import petcare.model.AuditAction;
import petcare.model.ClinicManager;
import petcare.model.InputRules;
import petcare.model.Owner;
import petcare.model.Receptionist;
import petcare.model.Role;
import petcare.model.Staff;
import petcare.model.User;
import petcare.model.UserStatus;
import petcare.model.Veterinarian;
import petcare.repository.AppointmentManageable;
import petcare.repository.UserManageable;
import java.util.List;

/**
 * Account management for the clinic manager.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class UserService {

    private final UserManageable users;
    private final AppointmentManageable appointments;
    private final OwnerService ownerService;
    private final AuthService auth;
    private final AuditService audit;

    public UserService(
            UserManageable users,
            AppointmentManageable appointments,
            OwnerService ownerService,
            AuthService auth,
            AuditService audit
    ) {
        this.users = users;
        this.appointments = appointments;
        this.ownerService = ownerService;
        this.auth = auth;
        this.audit = audit;
    }

    public List<User> getActiveUsers() {
        auth.require(Role.MANAGER);
        return users.filter(User::isActive);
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

        Staff staff = createStaff(role, ownerService.getNextUserId(),
                username, password, fullName, email, staffId, shiftSchedule);

        boolean staffIdTaken = !users.filter(user ->
                        user instanceof Staff other
                                && other.getStaffId().equals(staffId))
                .isEmpty();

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
        Staff checked = createStaff(staff.getRole(), userId, username,
                password, fullName, email, staff.getStaffId(), shiftSchedule);
        ownerService.checkUsername(checked.getUsername(), staff);

        staff.setUsername(checked.getUsername());
        staff.setPassword(checked.getPassword());
        staff.setFullName(checked.getFullName());
        staff.setEmail(checked.getEmail());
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
        if (user instanceof Owner owner) {
            // The owner rules (no active pets) are checked there.
            ownerService.deleteOwner(owner.getOwnerId());
            return;
        }
        if (user instanceof ClinicManager && countActiveManagers() == 1) {
            throw new EntityConstraintException(
                    "Cannot deactivate the last active manager.");
        }
        if (user instanceof Veterinarian vet && hasOpenAppointments(vet)) {
            throw new EntityConstraintException(
                    "This veterinarian still has appointments "
                            + "that are not discharged.");
        }
        users.softDelete(userId);
        audit.record(AuditAction.SOFT_DELETE, userId);
    }

    public void restoreUser(String userId) {
        auth.require(Role.MANAGER);
        InputRules.requireUserId(userId);
        User user = users.getById(userId);

        if (user == null || user.isActive()) {
            throw new EntityNotFoundException("Inactive account not found.");
        }
        if (user instanceof Owner owner) {
            ownerService.restoreOwner(owner.getOwnerId());
            return;
        }
        user.setStatus(UserStatus.ACTIVE);
        users.update(user);
        audit.record(AuditAction.RESTORE, userId);
    }

    // Factory method: the role decides which staff class is created.
    private Staff createStaff(
            Role role, String userId, String username, String password,
            String fullName, String email, String staffId,
            String shiftSchedule) {
        return switch (role) {
            case MANAGER -> new ClinicManager(userId, username, password,
                    fullName, email, UserStatus.ACTIVE, staffId,
                    shiftSchedule);
            case VET -> new Veterinarian(userId, username, password,
                    fullName, email, UserStatus.ACTIVE, staffId,
                    shiftSchedule);
            case RECEPTIONIST -> new Receptionist(userId, username, password,
                    fullName, email, UserStatus.ACTIVE, staffId,
                    shiftSchedule);
            case OWNER -> throw new InvalidInputException(
                    "Add owners from the Owner Directory.");
        };
    }

    private Staff requireActiveStaff(String userId) {
        InputRules.requireUserId(userId);

        if (users.getById(userId) instanceof Staff staff && staff.isActive()) {
            return staff;
        }
        throw new EntityNotFoundException("Active staff account not found.");
    }

    private long countActiveManagers() {
        return users.filter(user ->
                user instanceof ClinicManager && user.isActive()).size();
    }

    private boolean hasOpenAppointments(Veterinarian vet) {
        return !appointments.filter(appointment ->
                        appointment.getAssignedVetId().equals(vet.getStaffId())
                                && !appointment.isDischarged())
                .isEmpty();
    }
}
