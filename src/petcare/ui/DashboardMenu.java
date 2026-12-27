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
        System.out.println();
        System.out.println(
                ConsoleColors.heading("--- TRIAGE QUEUE ---")
        );
        ConsoleDisplay.divider();

        List<Appointment> queue = reportService.getTriageQueue();

        if (queue.isEmpty()) {
            System.out.println(
                    ConsoleColors.success("No active appointments.")
            );
            return;
        }

        for (Appointment appointment : queue) {
            displayTriageAppointment(appointment);
        }

        ConsoleDisplay.divider();
        System.out.println(
                ConsoleColors.heading(
                        "Active appointments: " + queue.size()
                )
        );
    }

    // Displays the details of one appointment in the triage queue.
    private void displayTriageAppointment(Appointment appointment) {
        ConsoleDisplay.divider();

        ConsoleDisplay.detail("Appointment ID", appointment.getId());
        ConsoleDisplay.detail("Owner ID", appointment.getOwnerId());
        ConsoleDisplay.detail("Microchip", appointment.getMicrochipNumber());
        ConsoleDisplay.detail("Veterinarian", appointment.getAssignedVetId());

        System.out.println(
                ConsoleColors.description("Priority: ")
                        + getPriorityColour(appointment.getPriority())
        );

        ConsoleDisplay.detail(
                "Appointment date",
                appointment.getAppointmentDate()
        );

        ConsoleDisplay.detail("Status", appointment.getStatus());
    }

    // Uses different colours to make urgent appointments easier to notice.
    private String getPriorityColour(Priority priority) {
        String colour = switch (priority) {
            case EMERGENCY -> ConsoleColors.RED;
            case URGENT -> ConsoleColors.PEACH;
            case ROUTINE -> ConsoleColors.SAGE;
        };

        return ConsoleColors.colour(priority.toString(), colour);
    }

    // Displays pets with wellness plans that need attention.
    void showWellnessPlanAlerts() {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("--- WELLNESS PLAN ALERTS ---")
        );
        ConsoleDisplay.divider();

        List<Pet> upcomingAlerts =
                reportService.getUpcomingWellnessPlanAlerts();

        System.out.println(
                ConsoleColors.warning("EXPIRING WITHIN 30 DAYS")
        );

        if (upcomingAlerts.isEmpty()) {
            System.out.println(
                    ConsoleColors.success(
                            "No upcoming wellness plan expirations."
                    )
            );
        } else {
            for (Pet pet : upcomingAlerts) {
                displayWellnessAlert(pet, false);
            }
        }

        System.out.println();
        System.out.println(
                ConsoleColors.error("EXPIRED WELLNESS PLANS")
        );

        List<Pet> expiredPets =
                reportService.getExpiredWellnessPlans();

        if (expiredPets.isEmpty()) {
            System.out.println(
                    ConsoleColors.success("No expired wellness plans.")
            );
        } else {
            for (Pet pet : expiredPets) {
                displayWellnessAlert(pet, true);
            }
        }

        ConsoleDisplay.divider();
    }

    // Displays the wellness plan information for one pet.
    private void displayWellnessAlert(Pet pet, boolean expired) {
        ConsoleDisplay.divider();

        ConsoleDisplay.detail("Pet name", pet.getName());
        ConsoleDisplay.detail("Microchip", pet.getMicrochipNumber());
        ConsoleDisplay.detail("Species", pet.getSpecies());
        ConsoleDisplay.detail(
                "Care complexity",
                pet.getCareComplexityFactor()
        );
        ConsoleDisplay.detail("Owner ID", pet.getOwnerId());
        ConsoleDisplay.detail(
                "Expiry date",
                pet.getWellnessPlanExpiryDate()
        );

        String alertStatus = reportService.getWellnessAlertStatus(pet);

        if (expired) {
            System.out.println(
                    ConsoleColors.error("Alert: " + alertStatus)
            );
        } else {
            System.out.println(
                    ConsoleColors.warning("Alert: " + alertStatus)
            );
        }
    }
}
