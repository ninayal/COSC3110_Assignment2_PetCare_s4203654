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
import java.util.Map;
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
                () -> System.out.println(
                        ConsoleColors.heading("  REPORTS")),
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

        System.out.println(ConsoleColors.heading(period + " REPORT: "
                + period.getFirstDay(date) + " to "
                + period.getLastDay(date)));
        System.out.println("Discharged appointments: "
                + summary.getAppointmentCount());
        System.out.printf("Total revenue (VND): %.2f%n",
                summary.getRevenue());
        System.out.printf("Total loyalty savings (VND): %.2f%n",
                summary.getSavings());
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
        System.out.println(
                ConsoleColors.heading("REVENUE PER VETERINARIAN"));

        for (Map.Entry<Veterinarian, RevenueSummary> entry
                : reportService.getRevenueByVeterinarian().entrySet()) {
            Veterinarian vet = entry.getKey();
            RevenueSummary summary = entry.getValue();

            System.out.printf(
                    "%s | %s | discharged: %d | revenue: %.2f%n",
                    vet.getStaffId(), vet.getFullName(),
                    summary.getAppointmentCount(), summary.getRevenue());
        }
    }

    private void showByTier() {
        System.out.println(ConsoleColors.heading("LOYALTY TIER SUMMARY"));

        for (Map.Entry<LoyaltyTier, RevenueSummary> entry
                : reportService.getTierSummary().entrySet()) {
            RevenueSummary summary = entry.getValue();

            System.out.printf(
                    "%-8s | discharged: %d | revenue: %.2f | savings: %.2f%n",
                    entry.getKey(), summary.getAppointmentCount(),
                    summary.getRevenue(), summary.getSavings());
        }
    }
}
