package petcare.ui;

import petcare.model.Role;
import petcare.service.ClinicServices;

/**
 * The first menu for managers, veterinarians and receptionists.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class StaffMenu extends Menu {

    private final OwnerMenu ownerMenu;
    private final PetMenu petMenu;
    private final AppointmentMenu appointmentMenu;
    private final DashboardMenu dashboardMenu;
    private final AuditMenu auditMenu;
    private final UserMenu userMenu;
    private final RestoreMenu restoreMenu;
    private final ReportMenu reportMenu;
    private final AttentionSummary attention;

    StaffMenu(ClinicServices services, ConsolePrompts prompts) {
        super(services.auth(), prompts);
        this.ownerMenu = new OwnerMenu(auth, services.owners(), prompts);
        this.petMenu = new PetMenu(
                auth, services.pets(), services.owners(), prompts);
        this.appointmentMenu = new AppointmentMenu(
                auth, services.appointments(), services.reports(), prompts);
        this.dashboardMenu = new DashboardMenu(services.reports());
        this.attention = new AttentionSummary(auth, services.reports());
        this.auditMenu = new AuditMenu(auth, services.audit(), prompts);
        this.userMenu = new UserMenu(auth, services.users(), prompts);
        this.reportMenu = new ReportMenu(auth, services.reports(), prompts);
        this.restoreMenu = new RestoreMenu(auth, services.users(),
                services.owners(), services.pets(), prompts);
    }

    @Override
    String title() {
        return "Dashboard";
    }

    // Each subclass of User prints its own dashboard heading.
    @Override
    void printHeader() {
        auth.getCurrentUser().displayDashboard();
        attention.print();
    }

    @Override
    String backLabel() {
        return "Log Out";
    }

    @Override
    void addOptions(ActionMenu menu) {
        addDailyWork(menu);
        addManagement(menu);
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
