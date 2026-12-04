package petcare.ui;

/**
 * Coordinates the dashboard console workflows.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.manager.ClinicManager;
import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class DashboardMenu {
    private final ClinicManager manager;
    private final ConsolePrompts prompts;

    public DashboardMenu(ClinicManager manager, Scanner scanner) {
        if (manager == null || scanner == null) {
            throw new IllegalArgumentException("Manager and scanner cannot be null.");
        }
        this.manager = manager;
        this.prompts = new ConsolePrompts(scanner);
    }

    public void show() {

        System.out.println("\n================================");
        System.out.println("         CLINIC DASHBOARD");
        System.out.println("================================");

        displayTriageQueue();
        displayWellnessPlanAlerts();

        System.out.println("\n================================");
        System.out.println("       END OF DASHBOARD");
        System.out.println("================================");
    }

    private void displayTriageQueue() {

        System.out.println("\n--- TRIAGE QUEUE ---");

        ArrayList<Appointment> queue = manager.getTriageQueue();

        if (queue.isEmpty()) {
            System.out.println("No active appointments.");
            return;
        }

        for (Appointment appointment : queue) {

            System.out.println("--------------------------------");
            System.out.println("Appointment ID: " + appointment.getId());
            System.out.println("Owner ID: " + appointment.getOwnerId());
            System.out.println("Microchip: " + appointment.getMicrochipNumber());
            System.out.println("Priority: " + appointment.getPriority());
            System.out.println("Appointment date: " + appointment.getAppointmentDate());
            System.out.println("Status: " + appointment.getStatus());
        }

        System.out.println("--------------------------------");
        System.out.println("Active appointments: " + queue.size());
    }

    private void displayWellnessPlanAlerts() {

        System.out.println("\n--- WELLNESS PLAN ALERTS ---");

        ArrayList<Pet> upcomingAlerts = manager.getUpcomingWellnessPlanAlerts();

        System.out.println("\nEXPIRING WITHIN 30 DAYS");

        if (upcomingAlerts.isEmpty()) {

            System.out.println("No upcoming wellness plan expirations.");

        } else {

            for (Pet pet : upcomingAlerts) {
                displayWellnessAlert(pet);
            }
        }

        System.out.println("\nEXPIRED WELLNESS PLANS");

        ArrayList<Pet> expiredPets = manager.getExpiredWellnessPlans();

        if (expiredPets.isEmpty()) {

            System.out.println("No expired wellness plans.");

        } else {

            for (Pet pet : expiredPets) {
                displayWellnessAlert(pet);
            }
        }

        System.out.println("--------------------------------");
    }

    private void displayWellnessAlert(Pet pet) {

        System.out.println("--------------------------------");
        System.out.println("Pet name: " + pet.getName());
        System.out.println("Microchip: " + pet.getMicrochipNumber());
        System.out.println("Owner ID: " + pet.getOwnerId());
        System.out.println("Expiry date: " + pet.getWellnessPlanExpiryDate());
        System.out.println("Alert: " + manager.getWellnessAlertStatus(pet));
    }
}
