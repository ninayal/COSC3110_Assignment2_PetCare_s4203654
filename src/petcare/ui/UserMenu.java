package petcare.ui;

import petcare.model.Owner;
import petcare.model.Role;
import petcare.model.Staff;
import petcare.model.User;
import petcare.service.AuthService;
import petcare.service.UserService;
import java.util.Scanner;
import petcare.exception.InvalidInputException;

/**
 * Lets the manager look after user accounts.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class UserMenu {

    private final AuthService auth;
    private final UserService userService;
    private final ConsolePrompts prompts;

    UserMenu(AuthService auth, UserService userService, Scanner scanner) {
        this.auth = auth;
        this.userService = userService;
        this.prompts = new ConsolePrompts(scanner);
    }

    void show() {
        new ActionMenu(auth, prompts,
                () -> System.out.println(
                        ConsoleColors.heading("  USER ACCOUNTS")),
                "Back")
                .add("View Active Accounts", this::viewAccounts, Role.MANAGER)
                .add("Add Staff Account", this::addStaff, Role.MANAGER)
                .add("Update Staff Account", this::updateStaff, Role.MANAGER)
                .add("Deactivate Account", this::deactivate, Role.MANAGER)
                .show();
    }

    // Passwords are never printed.
    private void viewAccounts() {
        for (User user : userService.getActiveUsers()) {
            String details = user.getUserId() + " | " + user.getRole()
                    + " | " + user.getUsername() + " | " + user.getFullName()
                    + " | " + user.getEmail();

            if (user instanceof Staff staff) {
                details += " | " + staff.getStaffId()
                        + " | " + staff.getShiftSchedule();
            } else if (user instanceof Owner owner) {
                details += " | " + owner.getOwnerId();
            }
            System.out.println(details);
        }
    }

    private void addStaff() {
        Role role = readStaffRole();
        String staffId = read("Enter staff ID (s-00007): ");
        String fullName = read("Enter full name: ");
        String email = read("Enter email: ");
        String username = read("Enter username: ");
        String password = read("Enter initial password: ");
        String shift = read("Enter shift schedule: ");

        userService.addStaff(
                role, username, password, fullName, email, staffId, shift);
        System.out.println(ConsoleColors.success("Staff account added."));
    }

    private void updateStaff() {
        String userId = read("Enter user ID: ");
        String fullName = read("Enter new full name: ");
        String email = read("Enter new email: ");
        String username = read("Enter new username: ");
        String password = read("Enter new password: ");
        String shift = read("Enter new shift schedule: ");

        userService.updateStaff(
                userId, username, password, fullName, email, shift);
        System.out.println(ConsoleColors.success("Staff account updated."));
    }

    private void deactivate() {
        String userId = read("Enter user ID: ");

        if (!prompts.confirmDeletion()) {
            System.out.println(
                    ConsoleColors.warning("Deactivation cancelled."));
            return;
        }

        userService.deactivateUser(userId);
        System.out.println(ConsoleColors.success(
                "Account deactivated. The record is kept."));
    }

    private Role readStaffRole() {
        String choice = read(
                "Role (1. Manager, 2. Veterinarian, 3. Receptionist): ");

        return switch (choice) {
            case "1" -> Role.MANAGER;
            case "2" -> Role.VET;
            case "3" -> Role.RECEPTIONIST;
            default -> throw new InvalidInputException("Invalid role choice.");
        };
    }

    private String read(String question) {
        return prompts.readInput(ConsoleColors.prompt(question));
    }
}
