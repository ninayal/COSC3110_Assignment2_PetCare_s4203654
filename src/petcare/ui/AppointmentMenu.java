package petcare.ui;

/**
 * Coordinates the appointment console workflows.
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

public class AppointmentMenu {
    private final ClinicManager manager;
    private final ConsolePrompts prompts;

    public AppointmentMenu(ClinicManager manager, Scanner scanner) {
        if (manager == null || scanner == null) {
            throw new IllegalArgumentException("Manager and scanner cannot be null.");
        }
        this.manager = manager;
        this.prompts = new ConsolePrompts(scanner);
    }

    public void show() {

        boolean running = true;

        while (running && !prompts.isEndOfInput()) {

            System.out.println("\n================================");
            System.out.println("      APPOINTMENT MANAGEMENT");
            System.out.println("================================");
            System.out.println("1. Create Appointment");
            System.out.println("2. View All Appointments");
            System.out.println("3. Search Appointment");
            System.out.println("4. Add PDF Document");
            System.out.println("5. Update Appointment Status");
            System.out.println("6. Upgrade Appointment Priority");
            System.out.println("7. Delete Appointment");
            System.out.println("8. Back to Main Menu");
            System.out.println("================================");

            String choice = prompts.readInput("Enter your choice: ");

            switch (choice) {

                case "1":
                    createAppointment();
                    break;

                case "2":
                    viewAllAppointments();
                    break;

                case "3":
                    searchAppointment();
                    break;

                case "4":
                    addAppointmentDocument();
                    break;

                case "5":
                    updateAppointmentStatus();
                    break;

                case "6":
                    upgradeAppointmentPriority();
                    break;

                case "7":
                    deleteAppointment();
                    break;

                case "8":
                    running = false;
                    break;

                default:
                    prompts.displayInvalidChoice();
            }
        }
    }

    private void createAppointment() {

        try {
            System.out.println("\n--- Create Appointment ---");

            String id = prompts.readInput("Enter appointment ID: ");
            String ownerId = prompts.readInput("Enter owner ID: ");
            String microchip = prompts.readInput("Enter pet microchip number: ");

            LocalDateTime appointmentDate = prompts.readDate("Enter appointment date (yyyy-MM-ddTHH:mm): ");

            System.out.println("Priority options: Routine, Urgent, Emergency");

            String priority = prompts.readInput("Enter priority: ");

            double baseFee = prompts.readPositiveFee();

            LocalDateTime bookingDate = LocalDateTime.now();

            Appointment appointment = new Appointment(id, bookingDate, ownerId, microchip, appointmentDate, priority, baseFee);

            manager.addAppointment(appointment);

            System.out.println("Appointment created successfully.");

            displayAppointmentDetails(appointment);

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    private void viewAllAppointments() {

        System.out.println("\n--- Appointment Records ---");

        ArrayList<Appointment> appointments = manager.getAllAppointments();

        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }

        for (Appointment appointment : appointments) {
            displayAppointmentDetails(appointment);
        }

        System.out.println("Total appointments: " + appointments.size());
    }

    private void searchAppointment() {

        System.out.println("\n--- Search Appointment ---");

        String id = prompts.readInput("Enter appointment ID: ");

        if (!id.matches("a-[0-9]{10}")) {
            System.out.println("Invalid appointment ID format. Use a- followed by 10 digits.");
            return;
        }

        Appointment appointment = manager.findAppointmentById(id);

        if (appointment == null) {
            System.out.println("Appointment not found.");
            return;
        }

        displayAppointmentDetails(appointment);
    }

    private void displayAppointmentDetails(Appointment appointment) {

        System.out.println("--------------------------------");
        System.out.println("Appointment ID: " + appointment.getId());
        System.out.println("Booking date: " + appointment.getBookingDate());
        System.out.println("Owner ID: " + appointment.getOwnerId());
        System.out.println("Microchip: " + appointment.getMicrochipNumber());
        System.out.println("Appointment date: " + appointment.getAppointmentDate());
        System.out.println("Priority: " + appointment.getPriority());
        System.out.println("Base fee: " + appointment.getBaseFee());
        System.out.println("Final fee: " + appointment.getFee());
        System.out.println("Status: " + appointment.getStatus());
        System.out.println("Documents: " + appointment.getDocuments());
    }

    private void addAppointmentDocument() {

        try {
            System.out.println("\n--- Add PDF Document ---");

            String id = prompts.readInput("Enter appointment ID: ");

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            String documentName = prompts.readInput("Enter document name (e.g. BloodTest.pdf): ");

            String filename = id + "_" + appointment.getMicrochipNumber() + "_" + documentName;

            manager.addAppointmentDocument(id, filename);

            System.out.println("Document added successfully.");
            System.out.println("Saved filename: " + filename);

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    private void updateAppointmentStatus() {

        try {
            System.out.println("\n--- Update Appointment Status ---");

            String id = prompts.readInput("Enter appointment ID: ");

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            System.out.println("Current status: " + appointment.getStatus());

            String newStatus;

            if ("Scheduled".equals(appointment.getStatus())) {
                System.out.println("1. InTreatment");
                String choice = prompts.readInput("Select new status: ");

                if (!"1".equals(choice)) {
                    System.out.println("Invalid status choice. Select 1.");
                    return;
                }
                newStatus = "InTreatment";

            } else if ("InTreatment".equals(appointment.getStatus())) {
                System.out.println("1. Discharged");
                String choice = prompts.readInput("Select new status: ");

                if (!"1".equals(choice)) {
                    System.out.println("Invalid status choice. Select 1.");
                    return;
                }
                newStatus = "Discharged";

            } else {
                System.out.println("Appointment is already discharged. No further status update is allowed.");
                return;
            }

            manager.updateAppointmentStatus(id, newStatus);

            System.out.println("Appointment status updated successfully.");

            System.out.println("New status: " + appointment.getStatus());

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    private void upgradeAppointmentPriority() {

        try {
            System.out.println("\n--- Upgrade Appointment Priority ---");

            String id = prompts.readInput("Enter appointment ID: ");

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            System.out.println("Current priority: " + appointment.getPriority());

            System.out.println("Current fee: " + appointment.getFee());
            System.out.println("1. Urgent");
            System.out.println("2. Emergency");

            String choice = prompts.readInput("Select new priority: ");

            String newPriority;

            switch (choice) {

                case "1":
                    newPriority = "Urgent";
                    break;

                case "2":
                    newPriority = "Emergency";
                    break;

                default:
                    System.out.println("Invalid priority choice.");
                    return;
            }

            manager.upgradeAppointmentPriority(id, newPriority);

            System.out.println("Priority upgraded successfully.");
            System.out.println("New priority: " + appointment.getPriority());
            System.out.println("Updated fee: " + appointment.getFee());

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    private void deleteAppointment() {

        try {
            System.out.println("\n--- Delete Appointment ---");

            String id = prompts.readInput("Enter appointment ID: ");

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            System.out.println("Appointment status: " + appointment.getStatus());

            if (!prompts.confirmDeletion()) {
                System.out.println("Deletion cancelled.");
                return;
            }

            manager.deleteAppointment(id);

            System.out.println("Appointment deleted successfully.");

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }
}
