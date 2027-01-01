package petcare.ui;

import petcare.model.Appointment;
import petcare.model.Pet;
import petcare.model.Priority;
import petcare.service.ReportService;

import java.util.List;

/**
 * Shows the clinic dashboard with appointment and wellness plan information.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class DashboardMenu {

    private final ReportService reportService;

    DashboardMenu(ReportService reportService) {
        this.reportService = reportService;
    }

    // Displays appointments that still need attention.
    void showTriageQueue() {
        ConsoleDisplay.sectionTitle("TRIAGE QUEUE");
        List<Appointment> queue = reportService.getTriageQueue();

        if (queue.isEmpty()) {
            System.out.println(
                    ConsoleColors.success("No active appointments."));
            return;
        }

        AppointmentView.queue(queue);
        ConsoleDisplay.total("Active appointments", queue.size());
    }

    // Displays pets with wellness plans that need attention.
    void showWellnessPlanAlerts() {
        ConsoleDisplay.sectionTitle("WELLNESS PLAN ALERTS");

        System.out.println(
                ConsoleColors.warning("EXPIRING WITHIN 30 DAYS"));
        showAlerts(reportService.getUpcomingWellnessPlanAlerts(),
                "No upcoming wellness plan expirations.",
                ConsoleColors.PEACH);

        System.out.println();
        System.out.println(ConsoleColors.error("EXPIRED WELLNESS PLANS"));
        showAlerts(reportService.getExpiredWellnessPlans(),
                "No expired wellness plans.", ConsoleColors.RED);
    }

    private void showAlerts(List<Pet> pets, String noneText, String colour) {
        if (pets.isEmpty()) {
            System.out.println(ConsoleColors.success(noneText));
            return;
        }

        ConsoleTable table = new ConsoleTable("Expiry date", "Alert",
                "Pet name", "Species", "Care", "Microchip", "Owner");

        for (Pet pet : pets) {
            table.row(
                    ConsoleDisplay.dateTime(pet.getWellnessPlanExpiryDate()),
                    ConsoleTable.text(
                            reportService.getWellnessAlertStatus(pet), colour),
                    pet.getName(), pet.getSpecies(),
                    pet.getCareComplexityFactor(),
                    pet.getMicrochipNumber(), pet.getOwnerId());
        }
        table.print();
    }
}
