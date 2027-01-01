package petcare.ui;

import petcare.exception.AuthenticationException;
import petcare.model.Role;
import petcare.model.User;
import petcare.service.AppointmentService;
import petcare.service.AuditService;
import petcare.service.AuthService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import petcare.service.ReportService;
import petcare.service.UserService;
import java.util.Scanner;

/**
 * Shows the login screen and then the menu for the user's role.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ConsoleMenu {

    private final AuthService auth;
    private final ConsolePrompts prompts;
    private final OwnerMenu ownerMenu;
    private final PetMenu petMenu;
    private final AppointmentMenu appointmentMenu;
    private final DashboardMenu dashboardMenu;
    private final AuditMenu auditMenu;
    private final OwnerPortalMenu ownerPortalMenu;
    private final UserMenu userMenu;
    private final RestoreMenu restoreMenu;
    private final ReportMenu reportMenu;
    private final AttentionSummary attention;

    public ConsoleMenu(
            AuthService auth,
            OwnerService ownerService,
            PetService petService,
            AppointmentService appointmentService,
            ReportService reportService,
            AuditService auditService,
            UserService userService,
            Scanner scanner
    ) {
        this.auth = auth;
        this.prompts = new ConsolePrompts(scanner);
        this.ownerMenu = new OwnerMenu(auth, ownerService, scanner);
        this.petMenu =
                new PetMenu(auth, petService, ownerService, scanner);
        this.appointmentMenu =
                new AppointmentMenu(
                        auth, appointmentService, reportService, scanner);
        this.dashboardMenu = new DashboardMenu(reportService);
        this.attention = new AttentionSummary(auth, reportService);
        this.auditMenu = new AuditMenu(auth, auditService, scanner);
        this.ownerPortalMenu = new OwnerPortalMenu(auth, ownerService,
                petService, appointmentService, scanner);
        this.userMenu = new UserMenu(auth, userService, scanner);
        this.reportMenu = new ReportMenu(auth, reportService, scanner);
        this.restoreMenu = new RestoreMenu(
                auth, userService, ownerService, petService, scanner);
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
        User user = auth.getCurrentUser();

        if (user.getRole() == Role.OWNER) {
            ownerPortalMenu.show();
        } else {
            showStaffMenu(user);
        }
    }

    private void showStaffMenu(User user) {
        // Each subclass of User prints its own dashboard heading.
        ActionMenu menu = new ActionMenu(auth, prompts, () -> {
            user.displayDashboard();
            attention.print();
        }, "Log Out");

        addDailyWork(menu);
        addManagement(menu);
        menu.show();
    }

    // Grouped so the everyday tasks are found first.
    private void addDailyWork(ActionMenu menu) {
        menu.group("RECORDS")
                .add("Owner Directory", ownerMenu::show,
                        Role.MANAGER, Role.RECEPTIONIST)
                .hint("register and update owners")
                .add("Pet Records", petMenu::show,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST)
                .hint("pets and care details")
                .add("Appointments", appointmentMenu::show,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST)
                .hint("book, treat and search")
                .group("NEEDS ATTENTION")
                .add("Triage Queue", dashboardMenu::showTriageQueue,
                        Role.MANAGER, Role.VET)
                .hint("open cases, most urgent first")
                .add("Wellness Plan Alerts",
                        dashboardMenu::showWellnessPlanAlerts,
                        Role.MANAGER, Role.RECEPTIONIST)
                .hint("expiring and expired plans");
    }

    private void addManagement(ActionMenu menu) {
        menu.group("ADMINISTRATION")
                .add("Audit Log", auditMenu::show, Role.MANAGER)
                .hint("who changed what")
                .add("User Accounts", userMenu::show, Role.MANAGER)
                .hint("staff logins")
                .add("Restore Records", restoreMenu::show, Role.MANAGER)
                .hint("undo a deactivation")
                .add("Reports", reportMenu::show, Role.MANAGER)
                .hint("revenue and loyalty tiers");
    }
}
