package petcare.ui;

import petcare.model.Appointment;
import petcare.model.Priority;
import petcare.model.Role;
import petcare.service.AuthService;
import petcare.service.ReportService;
import java.util.List;

/**
 * The urgent counts shown at the top of the staff menu.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class AttentionSummary {

    private final AuthService auth;
    private final ReportService reportService;

    AttentionSummary(AuthService auth, ReportService reportService) {
        this.auth = auth;
        this.reportService = reportService;
    }

    // Each role only sees the counts for screens it may open.
    void print() {
        if (auth.hasRole(Role.MANAGER, Role.VET)) {
            printOpenCases();
        }
        if (auth.hasRole(Role.MANAGER, Role.RECEPTIONIST)) {
            printWellnessPlans();
        }
    }

    private void printOpenCases() {
        List<Appointment> queue = reportService.getTriageQueue();
        long emergencies = queue.stream()
                .filter(a -> a.getPriority() == Priority.EMERGENCY)
                .count();

        System.out.println(ConsoleColors.colour(
                "  ! Open cases: " + queue.size()
                        + " (" + emergencies + " emergency)",
                emergencies > 0 ? ConsoleColors.RED : ConsoleColors.PEACH));
    }

    private void printWellnessPlans() {
        System.out.println(ConsoleColors.colour(
                "  ! Wellness plans: "
                        + reportService.getUpcomingWellnessPlanAlerts().size()
                        + " expiring soon, "
                        + reportService.getExpiredWellnessPlans().size()
                        + " expired",
                ConsoleColors.PEACH));
    }
}
