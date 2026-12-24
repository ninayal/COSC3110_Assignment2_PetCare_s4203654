package petcare.model;

import petcare.exception.InvalidInputException;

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
        this.userId = requireFormat(
                userId, "u-[0-9]{5}", "User ID must be u- and 5 digits.");
        this.role = role;
        setUsername(username);
        setPassword(password);
        setFullName(fullName);
        setEmail(email);
        setStatus(status);
    }

    /** Prints the menu heading and options for this type of user. */
    public abstract void displayDashboard();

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
        this.username = requireText(username, "Username");
    }

    public void setPassword(String password) {
        this.password = requireText(password, "Password");
    }

    public void setFullName(String fullName) {
        this.fullName = requireText(fullName, "Full name");
    }

    public void setEmail(String email) {
        this.email = requireFormat(
                requireText(email, "Email"),
                "[^@\\s]+@[^@\\s]+",
                "Email must have one @ with text on both sides.");
    }

    public void setStatus(UserStatus status) {
        if (status == null) {
            throw new InvalidInputException("Status is required.");
        }
        this.status = status;
    }

    // Rejects blank text and the characters used as file separators.
    protected static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
        if (value.contains("|") || value.contains(";")
                || value.contains("\n") || value.contains("\r")) {
            throw new InvalidInputException(
                    fieldName + " cannot contain | ; or line breaks.");
        }
        return value.trim();
    }

    protected static String requireFormat(
            String value, String pattern, String message) {
        if (value == null || !value.matches(pattern)) {
            throw new InvalidInputException(message);
        }
        return value;
    }
}
