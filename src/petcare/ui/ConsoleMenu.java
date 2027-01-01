package petcare.ui;

import petcare.exception.AuthenticationException;
import petcare.model.Role;
import petcare.service.AuthService;
import petcare.service.ClinicServices;

import java.util.Scanner;

/**
 * Shows the login screen and then the menu for the user's role.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ConsoleMenu {

    private final AuthService auth;
    private final ConsolePrompts prompts;
    private final StaffMenu staffMenu;
    private final OwnerPortalMenu ownerPortalMenu;

    // Every menu shares one prompt reader, so they read the same input.
    public ConsoleMenu(ClinicServices services, Scanner scanner) {
        this.auth = services.auth();
        this.prompts = new ConsolePrompts(scanner);
        this.staffMenu = new StaffMenu(services, prompts);
        this.ownerPortalMenu = new OwnerPortalMenu(auth, services.owners(),
                services.pets(), services.appointments(), prompts);
    }

    // Logging out returns to the login screen.
    public void start() {
        displayBanner();
        displayLogo();

        while (login()) {
            showRoleMenu();
            auth.logout();
            System.out.println(ConsoleColors.success("Logged out."));
        }
    }

    private void displayBanner() {
        System.out.println("=======================================");
        System.out.println("COSC3110/3111 VETERINARY CLINIC SYSTEM");
        System.out.println(" Student ID: s4203654");
        System.out.println(" Student Name: Lam Thanh Yen Nhi");
        System.out.println("=======================================");
    }

    // Displays the small cat logo and the application name.
    private void displayLogo() {
        System.out.println();
        System.out.println(ConsoleColors.title("       /\\_/\\"));
        System.out.println(ConsoleColors.title("      ( o.o )     PETCARE"));
        System.out.println(ConsoleColors.title("       > ^ <      ")
                + ConsoleColors.heading("VETERINARY MANAGEMENT"));
    }

    // Returns false when the user wants to close the program.
    private boolean login() {
        while (true) {
            ConsoleDisplay.sectionTitle("Log In");

            String username = prompts.ask("Username (or 'exit' to quit): ");

            if (prompts.isEndOfInput() || username.equalsIgnoreCase("exit")) {
                return false;
            }

            String password = prompts.ask("Password: ");

            try {
                auth.login(username, password);
                return true;
            } catch (AuthenticationException e) {
                prompts.displayError(e);
            }
        }
    }

    private void showRoleMenu() {
        Menu menu = auth.getCurrentUser().getRole() == Role.OWNER
                ? ownerPortalMenu : staffMenu;
        menu.show();
    }
}
