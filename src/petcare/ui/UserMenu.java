package petcare.ui;

import petcare.model.Owner;
import petcare.model.Role;
import petcare.model.Staff;
import petcare.model.User;
import petcare.service.AuthService;
import petcare.service.UserService;
import java.util.List;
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
                () -> ConsoleDisplay.breadcrumb(
                        "User Accounts", auth.getCurrentUser()),
                "Back")
                .add("View Active Accounts", this::viewAccounts, Role.MANAGER)
                .add("Add Staff Account", this::addStaff, Role.MANAGER)
                .add("Update Staff Account", this::updateStaff, Role.MANAGER)
                .add("Deactivate Account", this::deactivate, Role.MANAGER)
                .show();
    }

    // Passwords are never printed.
    private void viewAccounts() {
        List<User> users = userService.getActiveUsers();
        ConsoleTable staffTable = new ConsoleTable("User ID", "Staff ID",
                "Role", "Username", "Full name", "Shift", "Email");
        ConsoleTable ownerTable = new ConsoleTable("User ID", "Owner ID",
                "Username", "Full name", "Email");

        for (User user : users) {
            if (user instanceof Staff staff) {
                staffTable.row(user.getUserId(), staff.getStaffId(),
                        user.getRole(), user.getUsername(),
                        user.getFullName(), staff.getShiftSchedule(),
                        user.getEmail());
            } else if (user instanceof Owner owner) {
                ownerTable.row(user.getUserId(), owner.getOwnerId(),
                        user.getUsername(), user.getFullName(),
                        user.getEmail());
            }
        }
        System.out.println(ConsoleColors.heading("STAFF ACCOUNTS"));
        staffTable.print();
        System.out.println(ConsoleColors.heading("OWNER ACCOUNTS"));
        ownerTable.print();
        ConsoleDisplay.total("Active accounts", users.size());
    }

    private void addStaff() {
        Role role = readStaffRole();
        String staffId = prompts.ask("Enter staff ID (s-00007): ");
        String fullName = prompts.ask("Enter full name: ");
        String email = prompts.ask("Enter email: ");
        String username = prompts.ask("Enter username: ");
        String password = prompts.ask("Enter initial password: ");
        String shift = prompts.ask("Enter shift schedule: ");

        userService.addStaff(
                role, username, password, fullName, email, staffId, shift);
        System.out.println(ConsoleColors.success("Staff account added."));
    }

    private void updateStaff() {
        String userId = prompts.ask("Enter user ID: ");
        String fullName = prompts.ask("Enter new full name: ");
        String email = prompts.ask("Enter new email: ");
        String username = prompts.ask("Enter new username: ");
        String password = prompts.ask("Enter new password: ");
        String shift = prompts.ask("Enter new shift schedule: ");

        userService.updateStaff(
                userId, username, password, fullName, email, shift);
        System.out.println(ConsoleColors.success("Staff account updated."));
    }

    private void deactivate() {
        String userId = prompts.ask("Enter user ID: ");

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
        String choice = prompts.ask(
                "Role (1. Manager, 2. Veterinarian, 3. Receptionist): ");

        return switch (choice) {
            case "1" -> Role.MANAGER;
            case "2" -> Role.VET;
            case "3" -> Role.RECEPTIONIST;
            default -> throw new InvalidInputException("Invalid role choice.");
        };
    }
}
