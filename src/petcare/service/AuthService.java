package petcare.service;

import petcare.exception.AuthenticationException;
import petcare.exception.UnauthorizedAccessException;
import petcare.model.Role;
import petcare.model.User;
import petcare.repository.UserManageable;
import java.util.Arrays;

/**
 * Handles login, logout and permission checks.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AuthService {

    private final UserManageable users;
    private User currentUser;

    public AuthService(UserManageable users) {
        this.users = users;
    }

    public User login(String username, String password) {
        for (User user : users.getAll()) {
            if (user.getUsername().equals(username)
                    && user.hasPassword(password)) {
                if (!user.isActive()) {
                    throw new AuthenticationException(
                            "This account is inactive.");
                }
                currentUser = user;
                return user;
            }
        }
        throw new AuthenticationException("Wrong username or password.");
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        if (currentUser == null) {
            throw new AuthenticationException("Please log in first.");
        }
        return currentUser;
    }

    public boolean hasRole(Role... allowed) {
        return Arrays.asList(allowed).contains(getCurrentUser().getRole());
    }

    // Stops the action if the current role is not in the list.
    public void require(Role... allowed) {
        if (!hasRole(allowed)) {
            throw new UnauthorizedAccessException(
                    "Access denied: your role ("
                            + getCurrentUser().getRole()
                            + ") cannot do this.");
        }
    }
}
