package petcare.model;

import petcare.exception.InvalidInputException;

import java.util.List;

/**
 * Represents a user who can log in to the system.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public abstract class User {

    private final String userId;
    private final Role role;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private UserStatus status;

    // The role is supplied by the subclass, so it always matches the class.
    protected User(
            String userId,
            String username,
            String password,
            String fullName,
            String email,
            Role role,
            UserStatus status
    ) {
        this.userId = InputRules.requireUserId(userId);
        this.role = role;
        setUsername(username);
        setPassword(password);
        setFullName(fullName);
        setEmail(email);
        setStatus(status);
    }

    /** Prints the menu heading and options for this type of user. */
    public abstract void displayDashboard();

    /** Returns the owner ID or staff ID that goes with this account. */
    public abstract String getRoleId();

    /** Returns the values users.txt stores after the common fields. */
    public List<String> getExtraFields() {
        return List.of();
    }

    /** Returns the values owners.txt stores; empty for other accounts. */
    public List<String> getOwnerFileFields() {
        return List.of();
    }

    /** Returns the ID written to the audit log for this account. */
    public String getAuditTarget() {
        return userId;
    }

    /** Throws if the clinic still needs this account. */
    public void checkCanDeactivate(ClinicRecords records) {
        // Most accounts can be deactivated at any time.
    }

    /** Whether this user may read the appointment. */
    public boolean canView(Appointment appointment) {
        return true;
    }

    /** Whether this user may change the status or documents of a case. */
    public boolean canTreat(Appointment appointment) {
        return false;
    }

    // Used after the new values were checked on a temporary object.
    public void copyAccountDetails(User checked) {
        setUsername(checked.getUsername());
        setPassword(checked.getPassword());
        setFullName(checked.getFullName());
        setEmail(checked.getEmail());
    }

    public String getUserId() {
        return userId;
    }

    public Role getRole() {
        return role;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public UserStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    /** Checks a login attempt. The comparison is case-sensitive. */
    public boolean hasPassword(String attempt) {
        return password.equals(attempt);
    }

    /** Returns the stored password. Only file saving should need this. */
    public String getPassword() {
        return password;
    }

    public void setUsername(String username) {
        this.username = InputRules.requireText(username, "Username");
    }

    public void setPassword(String password) {
        this.password = InputRules.requireText(password, "Password");
    }

    public void setFullName(String fullName) {
        this.fullName = InputRules.requireText(fullName, "Full name");
    }

    public void setEmail(String email) {
        this.email = InputRules.requireEmail(
                InputRules.requireText(email, "Email"));
    }

    public void setStatus(UserStatus status) {
        if (status == null) {
            throw new InvalidInputException("Status is required.");
        }
        this.status = status;
    }
}
