package petcare.ui;

import petcare.model.LogEntry;
import petcare.model.Role;
import petcare.service.AuditService;
import petcare.service.AuthService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import petcare.exception.InvalidInputException;

/**
 * Lets the manager view and filter the audit log.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class AuditMenu {

    private final AuthService auth;
    private final AuditService auditService;
    private final ConsolePrompts prompts;

    AuditMenu(AuthService auth, AuditService auditService, Scanner scanner) {
        this.auth = auth;
        this.auditService = auditService;
        this.prompts = new ConsolePrompts(scanner);
    }

    void show() {
        new ActionMenu(auth, prompts,
                () -> ConsoleDisplay.breadcrumb(
                        "Audit Log", auth.getCurrentUser()),
                "Back")
                .add("View All", this::viewAll, Role.MANAGER)
                .add("Filter by User ID", this::filterByUser, Role.MANAGER)
                .add("Filter by Date", this::filterByDate, Role.MANAGER)
                .show();
    }

    private void viewAll() {
        display(auditService.getEntries());
    }

    private void filterByUser() {
        display(auditService.getEntriesByUser(prompts.readInput(
                ConsoleColors.prompt("Enter user ID (u-00001): "))));
    }

    private void filterByDate() {
        String value = prompts.readInput(
                ConsoleColors.prompt("Enter date (yyyy-MM-dd): "));

        try {
            display(auditService.getEntriesByDate(LocalDate.parse(value)));
        } catch (DateTimeParseException e) {
            throw new InvalidInputException(
                    "Invalid date format. Use yyyy-MM-dd.");
        }
    }

    // Entries arrive newest first.
    private void display(List<LogEntry> entries) {
        if (entries.isEmpty()) {
            System.out.println(ConsoleColors.warning("No entries found."));
            return;
        }

        ConsoleTable table =
                new ConsoleTable("Time", "User", "Action", "Target");
        entries.forEach(entry -> table.row(entry.getTimestamp(),
                entry.getUserId(), entry.getAction(), entry.getTargetId()));
        table.print();
        ConsoleDisplay.total("Entries", entries.size());
    }
}
