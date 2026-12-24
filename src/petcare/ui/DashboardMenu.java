package petcare.ui;

/**
 * Shows the clinic dashboard with appointment and wellness plan information.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.manager.ClinicManager;
import petcare.model.Appointment;
import petcare.model.Pet;

import java.util.ArrayList;
import java.util.Scanner;

public class DashboardMenu {

    private static final String DIVIDER =
            "------------------------------------------------";

    private final ClinicManager manager;

    public DashboardMenu(ClinicManager manager, Scanner scanner) {
        if (manager == null || scanner == null) {
            throw new IllegalArgumentException(
                    "Manager and scanner cannot be null."
            );
        }

        this.manager = manager;
    }

    // Displays the dashboard sections.
    public void show() {
        System.out.println();
        displayDivider();
        System.out.println(
                ConsoleColors.heading("             CLINIC DASHBOARD")
        );
        displayDivider();

        displayTriageQueue();
        displayWellnessPlanAlerts();

        System.out.println();
        displayDivider();
        System.out.println(
                ConsoleColors.heading("            END OF DASHBOARD")
        );
        displayDivider();

    }

    // Displays appointments that still need attention.
    private void displayTriageQueue() {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("--- TRIAGE QUEUE ---")
        );
        displayDivider();

        ArrayList<Appointment> queue = manager.getTriageQueue();

        if (queue.isEmpty()) {
            System.out.println(
                    ConsoleColors.success("No active appointments.")
            );
            return;
        }

        for (Appointment appointment : queue) {
            displayTriageAppointment(appointment);
        }

        displayDivider();
        System.out.println(
                ConsoleColors.heading(
                        "Active appointments: " + queue.size()
                )
        );
    }

    // Displays the details of one appointment in the triage queue.
    private void displayTriageAppointment(Appointment appointment) {
        displayDivider();

        displayDetail("Appointment ID", appointment.getId());
        displayDetail("Owner ID", appointment.getOwnerId());
        displayDetail("Microchip", appointment.getMicrochipNumber());

        System.out.println(
                ConsoleColors.description("Priority: ")
                        + getPriorityColour(appointment.getPriority())
        );

        displayDetail(
                "Appointment date",
                appointment.getAppointmentDate().toString()
        );

        displayDetail("Status", appointment.getStatus());
    }

    // Uses different colours to make urgent appointments easier to notice.
    private String getPriorityColour(String priority) {
        if ("Emergency".equals(priority)) {
            return ConsoleColors.colour(priority, ConsoleColors.RED);
        }

        if ("Urgent".equals(priority)) {
            return ConsoleColors.colour(priority, ConsoleColors.ORANGE);
        }

        return ConsoleColors.colour(priority, ConsoleColors.MINT);
    }

    // Displays pets with wellness plans that need attention.
    private void displayWellnessPlanAlerts() {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("--- WELLNESS PLAN ALERTS ---")
        );
        displayDivider();

        ArrayList<Pet> upcomingAlerts =
                manager.getUpcomingWellnessPlanAlerts();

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

        ArrayList<Pet> expiredPets =
                manager.getExpiredWellnessPlans();

        if (expiredPets.isEmpty()) {
            System.out.println(
                    ConsoleColors.success("No expired wellness plans.")
            );
        } else {
            for (Pet pet : expiredPets) {
                displayWellnessAlert(pet, true);
            }
        }

        displayDivider();
    }

    // Displays the wellness plan information for one pet.
    private void displayWellnessAlert(Pet pet, boolean expired) {
        displayDivider();

        displayDetail("Pet name", pet.getName());
        displayDetail("Microchip", pet.getMicrochipNumber());
        displayDetail("Species", pet.getSpecies());
        displayDetail(
                "Care complexity",
                String.valueOf(pet.getCareComplexityFactor())
        );
        displayDetail("Owner ID", pet.getOwnerId());
        displayDetail(
                "Expiry date",
                pet.getWellnessPlanExpiryDate().toString()
        );

        String alertStatus = manager.getWellnessAlertStatus(pet);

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

    // Prints a label and its value in the same format.
    private void displayDetail(String label, String value) {
        System.out.println(
                ConsoleColors.description(label + ": ")
                        + ConsoleColors.colour(value, ConsoleColors.WHITE)
        );
    }

    // Uses the same divider throughout the dashboard.
    private void displayDivider() {
        System.out.println(ConsoleColors.divider(DIVIDER));
    }
}
