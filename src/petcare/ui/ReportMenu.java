package petcare.ui;

import petcare.exception.InvalidInputException;
import petcare.model.Role;
import petcare.model.Veterinarian;
import petcare.service.AuthService;
import petcare.service.LoyaltyTier;
import petcare.service.ReportPeriod;
import petcare.service.ReportService;
import petcare.service.RevenueSummary;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * The financial reports for the clinic manager.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class ReportMenu {

    private final AuthService auth;
    private final ReportService reportService;
    private final ConsolePrompts prompts;

    ReportMenu(
            AuthService auth, ReportService reportService, Scanner scanner) {
        this.auth = auth;
        this.reportService = reportService;
        this.prompts = new ConsolePrompts(scanner);
    }

    void show() {
        new ActionMenu(auth, prompts,
                () -> ConsoleDisplay.breadcrumb(
                        "Reports", auth.getCurrentUser()),
                "Back")
                .add("Revenue and Savings by Period", this::showByPeriod,
                        Role.MANAGER)
                .add("Revenue per Veterinarian", this::showByVeterinarian,
                        Role.MANAGER)
                .add("Loyalty Tier Summary", this::showByTier, Role.MANAGER)
                .show();
    }

    private void showByPeriod() {
        LocalDate date = prompts.readDay("Enter date (yyyy-MM-dd): ");

        if (date == null) {
            throw new InvalidInputException("A date is required.");
        }
        ReportPeriod period = readPeriod();
        RevenueSummary summary =
                reportService.getRevenueByPeriod(date, period);

        printPeriod(date, period, summary);
    }

    private void printPeriod(
            LocalDate date, ReportPeriod period, RevenueSummary summary) {
        System.out.println();
        System.out.println(ConsoleColors.heading(period + " REPORT: "
                + period.getFirstDay(date) + " to "
                + period.getLastDay(date)));
        ConsoleDisplay.divider();
        System.out.println("Discharged appointments: "
                + summary.getAppointmentCount());
        System.out.println("Total revenue: " + ConsoleColors.colour(
                ConsoleDisplay.money(summary.getRevenue()),
                ConsoleColors.BOLD + ConsoleColors.CREAM));
        System.out.println("Total loyalty savings: " + ConsoleColors.colour(
                ConsoleDisplay.money(summary.getSavings()),
                ConsoleColors.SAGE));
        ConsoleDisplay.divider();
    }

    private ReportPeriod readPeriod() {
        String choice = prompts.readInput(ConsoleColors.prompt(
                "Period (1. Day, 2. Week, 3. Month): "));

        return switch (choice) {
            case "1" -> ReportPeriod.DAY;
            case "2" -> ReportPeriod.WEEK;
            case "3" -> ReportPeriod.MONTH;
            default -> throw new InvalidInputException(
                    "Invalid period choice.");
        };
    }

    private void showByVeterinarian() {
        ConsoleDisplay.sectionTitle("REVENUE PER VETERINARIAN");
        ConsoleTable table = new ConsoleTable(
                "Staff ID", "Veterinarian", "Discharged", "Revenue");

        reportService.getRevenueByVeterinarian().forEach((vet, summary) ->
                table.row(vet.getStaffId(), vet.getFullName(),
                        summary.getAppointmentCount(),
                        ConsoleTable.money(summary.getRevenue())));
        table.print();
    }

    private void showByTier() {
        ConsoleDisplay.sectionTitle("LOYALTY TIER SUMMARY");
        ConsoleTable table = new ConsoleTable(
                "Tier", "Discharged", "Revenue", "Savings");

        reportService.getTierSummary().forEach((tier, summary) ->
                table.row(tier, summary.getAppointmentCount(),
                        ConsoleTable.money(summary.getRevenue()),
                        ConsoleTable.money(summary.getSavings())));
        table.print();
    }
}
