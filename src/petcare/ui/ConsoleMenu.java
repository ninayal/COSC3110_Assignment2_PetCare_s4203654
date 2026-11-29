package petcare.ui;

import petcare.manager.ClinicManager;
import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Handles the console menu for the PetCare system.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ConsoleMenu {
    private final ClinicManager manager;
    private final Scanner scanner;

    public ConsoleMenu(ClinicManager manager, Scanner scanner) {
        this.manager = manager;
        this.scanner = scanner;
    }

    // Read user input and allow cancellation
    private String readInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("CANCEL")) {
                return null;
            }

            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
                continue;
            }

            return input;
        }
    }

    //improve date input validation
    private LocalDateTime readDateTime(String prompt) {
        while (true) {
            String input = readInput(prompt);

            if (input == null) {
                return null;
            }
            try {
                return LocalDateTime.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use yyyy-MM-ddTHH:mm.");
            }
        }
    }


    private Double readPositiveDouble(String prompt) {
        while (true) {
            String input = readInput(prompt);

            if (input == null) {
                return null;
            }

            try {
                double value = Double.parseDouble(input);

                if (value <= 0 || !Double.isFinite(value)) {
                    System.out.println("Amount must be a finite number greater than zero.");
                    continue;
                }

                return value;

            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a valid number.");
            }
        }
    }


    private String readMenuChoice(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }


    // Main menu

    public void start() {
        boolean running = true;

        while (running) {
            displayMainMenu();

            String choice = readMenuChoice("Enter your choice: ");

            switch (choice) {
                case "1":
                    ownerMenu();
                    break;
                case "2":
                    petMenu();
                    break;
                case "3":
                    appointmentMenu();
                    break;
                case "4":
                    clinicDashboard();
                    break;
                case "5":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }


    private void displayMainMenu() {
        System.out.println("\n================================");
        System.out.println("       PETCARE MANAGEMENT");
        System.out.println("================================");
        System.out.println("1. Manage Owner Directory");
        System.out.println("2. Manage Pet Records");
        System.out.println("3. Process Appointments");
        System.out.println("4. Clinic Dashboard");
        System.out.println("5. Save and Exit");
        System.out.println("================================");
    }

    // ==============================
    // OWNER MANAGEMENT
    // ==============================


    private void ownerMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n================================");
            System.out.println("       OWNER DIRECTORY");
            System.out.println("================================");
            System.out.println("1. Add Owner");
            System.out.println("2. View All Owners");
            System.out.println("3. Search Owner");
            System.out.println("4. Update Owner");
            System.out.println("5. Delete Owner");
            System.out.println("6. Back to Main Menu");
            System.out.println("================================");

            String choice = readMenuChoice("Enter your choice: ");

            switch (choice) {
                case "1":
                    addOwner();
                    break;
                case "2":
                    viewAllOwners();
                    break;
                case "3":
                    searchOwner();
                    break;
                case "4":
                    updateOwner();
                    break;
                case "5":
                    deleteOwner();
                    break;
                case "6":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }


    private void addOwner() {
        try {
            System.out.println("\n--- Add Owner ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String id = readInput("Enter owner ID: ");
            if (id == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            String name = readInput("Enter full name: ");
            if (name == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            String phone = readInput("Enter phone number: ");
            if (phone == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            Owner owner = new Owner(id, name, phone);
            manager.addOwner(owner);

            System.out.println("Owner added successfully.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAllOwners() {
        System.out.println("\n--- Owner Directory ---");

        ArrayList<Owner> owners = manager.getAllOwners();

        if (owners.isEmpty()) {
            System.out.println("No owners found.");
            return;
        }

        for (Owner owner : owners) {
            System.out.println("--------------------------------");
            System.out.println("ID: " + owner.getId());
            System.out.println("Name: " + owner.getFullName());
            System.out.println("Phone: " + owner.getPhoneNumber());
        }

        System.out.println("--------------------------------");
        System.out.println("Total owners: " + owners.size());
    }


    private void searchOwner() {
        System.out.println("\n--- Search Owner ---");
        System.out.println("Type CANCEL to return to the menu.");

        String id = readInput("Enter owner ID: ");

        if (id == null) {
            System.out.println("Search cancelled.");
            return;
        }

        Owner owner = manager.findOwnerById(id);
        if (owner == null) {
            System.out.println("Owner not found.");
            return;
        }
        System.out.println("Owner found:");
        System.out.println("ID: " + owner.getId());
        System.out.println("Name: " + owner.getFullName());
        System.out.println("Phone: " + owner.getPhoneNumber());
    }

    private void updateOwner() {
        try {
            System.out.println("\n--- Update Owner ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String id = readInput("Enter owner ID: ");
            if (id == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            Owner owner = manager.findOwnerById(id);

            if (owner == null) {
                System.out.println("Owner not found.");
                return;
            }

            System.out.println("Current name: " + owner.getFullName());
            System.out.println("Current phone: " + owner.getPhoneNumber());

            String name = readInput("Enter new full name: ");
            if (name == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            String phone = readInput("Enter new phone number: ");
            if (phone == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            manager.updateOwner(id, name, phone);
            System.out.println("Owner updated successfully.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Reuse the same confirmation logic for all deletion operations.

    private boolean confirmDeletion() {
        while (true) {
            String confirmation = readInput("Confirm deletion? (Y/N): ");

            if (confirmation == null || confirmation.equalsIgnoreCase("N")) {
                return false;
            }

            if (confirmation.equalsIgnoreCase("Y")) {
                return true;
            }

            System.out.println("Invalid input. Please enter Y or N.");
        }
    }


    private void deleteOwner() {
        try {
            System.out.println("\n--- Delete Owner ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String id = readInput("Enter owner ID: ");

            if (id == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            Owner owner = manager.findOwnerById(id);

            if (owner == null) {
                System.out.println("Owner not found.");
                return;
            }

            System.out.println("Owner: " + owner.getFullName());

            if (!confirmDeletion()) {
                System.out.println("Deletion cancelled.");
                return;
            }

            manager.deleteOwner(id);
            System.out.println("Owner deleted successfully.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ==============================
    // PET MANAGEMENT
    // ==============================


    private void petMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n================================");
            System.out.println("          PET RECORDS");
            System.out.println("================================");
            System.out.println("1. Register Pet");
            System.out.println("2. View All Pets");
            System.out.println("3. Search Pet");
            System.out.println("4. Update Pet");
            System.out.println("5. Delete Pet");
            System.out.println("6. Back to Main Menu");
            System.out.println("================================");

            String choice = readMenuChoice("Enter your choice: ");

            switch (choice) {
                case "1":
                    addPet();
                    break;
                case "2":
                    viewAllPets();
                    break;
                case "3":
                    searchPet();
                    break;
                case "4":
                    updatePet();
                    break;
                case "5":
                    deletePet();
                    break;
                case "6":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }


    private void addPet() {
        try {
            System.out.println("\n--- Register Pet ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String microchip = readInput("Enter microchip number: ");
            if (microchip == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            String name = readInput("Enter pet name: ");
            if (name == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            String species = readInput("Enter species: ");
            if (species == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            System.out.println("\nRegistered owners:");

            ArrayList<Owner> owners = manager.getAllOwners();

            if (owners.isEmpty()) {
                System.out.println("No registered owners available.");
                return;
            }

            for (Owner owner : owners) {
                System.out.println(owner.getId() + " | " + owner.getFullName());
            }

            String ownerId = readInput("Enter owner ID: ");
            if (ownerId == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            LocalDateTime expiryDate = readDateTime("Enter wellness plan expiry date (yyyy-MM-ddTHH:mm): ");

            if (expiryDate == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            Pet pet = new Pet(microchip, name, species, ownerId, expiryDate);

            manager.addPet(pet);

            System.out.println("Pet registered successfully.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private void viewAllPets() {
        System.out.println("\n--- Pet Records ---");

        ArrayList<Pet> pets = manager.getAllPets();

        if (pets.isEmpty()) {
            System.out.println("No pets found.");
            return;
        }

        for (Pet pet : pets) {
            System.out.println("--------------------------------");
            System.out.println("Microchip: " + pet.getMicrochipNumber());
            System.out.println("Name: " + pet.getName());
            System.out.println("Species: " + pet.getSpecies());
            System.out.println("Owner ID: " + pet.getOwnerId());
            System.out.println("Wellness expiry: " + pet.getWellnessPlanExpiryDate());
        }

        System.out.println("--------------------------------");
        System.out.println("Total pets: " + pets.size());
    }


    private void searchPet() {
        System.out.println("\n--- Search Pet ---");
        System.out.println("Type CANCEL to return to the menu.");

        String microchip = readInput("Enter microchip number: ");

        if (microchip == null) {
            System.out.println("Search cancelled.");
            return;
        }

        Pet pet = manager.findPetByMicrochip(microchip);

        if (pet == null) {
            System.out.println("Pet not found.");
            return;
        }

        System.out.println("Pet found:");
        System.out.println("Microchip: " + pet.getMicrochipNumber());
        System.out.println("Name: " + pet.getName());
        System.out.println("Species: " + pet.getSpecies());
        System.out.println("Owner ID: " + pet.getOwnerId());
        System.out.println("Wellness expiry: " + pet.getWellnessPlanExpiryDate());
    }


    private void updatePet() {
        try {
            System.out.println("\n--- Update Pet ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String microchip = readInput("Enter microchip number: ");
            if (microchip == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            Pet pet = manager.findPetByMicrochip(microchip);

            if (pet == null) {
                System.out.println("Pet not found.");
                return;
            }

            System.out.println("Current name: " + pet.getName());
            System.out.println("Current species: " + pet.getSpecies());
            System.out.println("Current expiry: " + pet.getWellnessPlanExpiryDate());

            String name = readInput("Enter new name: ");
            if (name == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            String species = readInput("Enter new species: ");
            if (species == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            LocalDateTime expiryDate = readDateTime("Enter new expiry date (yyyy-MM-ddTHH:mm): ");

            if (expiryDate == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            manager.updatePet(microchip, name, species, expiryDate);

            System.out.println("Pet updated successfully.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private void deletePet() {
        try {
            System.out.println("\n--- Delete Pet ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String microchip = readInput("Enter microchip number: ");

            if (microchip == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            Pet pet = manager.findPetByMicrochip(microchip);

            if (pet == null) {
                System.out.println("Pet not found.");
                return;
            }

            System.out.println("Pet: " + pet.getName());
            System.out.println("Owner ID: " + pet.getOwnerId());

            if (!confirmDeletion()) {
                System.out.println("Deletion cancelled.");
                return;
            }

            manager.deletePet(microchip);
            System.out.println("Pet deleted successfully.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ==============================
    // APPOINTMENT MANAGEMENT
    // ==============================


    private void appointmentMenu() {
        boolean running = true;

        while (running) {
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

            String choice = readMenuChoice("Enter your choice: ");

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
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }


    private void createAppointment() {
        try {
            System.out.println("\n--- Create Appointment ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String id = readInput("Enter appointment ID: ");
            if (id == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            String ownerId = readInput("Enter owner ID: ");
            if (ownerId == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            String microchip = readInput("Enter pet microchip number: ");
            if (microchip == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            LocalDateTime appointmentDate = readDateTime("Enter appointment date (yyyy-MM-ddTHH:mm): ");

            if (appointmentDate == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            System.out.println("Priority options: Routine, Urgent, Emergency");

            String priority = readInput("Enter priority: ");
            if (priority == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            Double baseFee = readPositiveDouble("Enter base fee: ");
            if (baseFee == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            LocalDateTime bookingDate = LocalDateTime.now();

            Appointment appointment = new Appointment(id, bookingDate, ownerId, microchip, appointmentDate, priority, baseFee);

            manager.addAppointment(appointment);

            System.out.println("Appointment created successfully.");
            displayAppointmentDetails(appointment);

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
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
        System.out.println("Type CANCEL to return to the menu.");

        String id = readInput("Enter appointment ID: ");

        if (id == null) {
            System.out.println("Search cancelled.");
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
            System.out.println("Type CANCEL at any prompt to cancel.");

            String id = readInput("Enter appointment ID: ");
            if (id == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            String documentName = readInput("Enter document name (e.g. BloodTest.pdf): ");

            if (documentName == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            String filename = id + "_" + appointment.getMicrochipNumber() + "_" + documentName;

            manager.addAppointmentDocument(id, filename);

            System.out.println("Document added successfully.");
            System.out.println("Saved filename: " + filename);

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private void updateAppointmentStatus() {
        try {
            System.out.println("\n--- Update Appointment Status ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String id = readInput("Enter appointment ID: ");
            if (id == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            System.out.println("Current status: " + appointment.getStatus());
            System.out.println("1. InTreatment");
            System.out.println("2. Discharged");

            String choice = readInput("Select new status: ");

            if (choice == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            String newStatus;

            if (choice.equals("1")) {
                newStatus = Appointment.IN_TREATMENT;
            } else if (choice.equals("2")) {
                newStatus = Appointment.DISCHARGED;
            } else {
                System.out.println("Invalid status choice.");
                return;
            }

            manager.updateAppointmentStatus(id, newStatus);

            System.out.println("Appointment status updated successfully.");
            System.out.println("New status: " + appointment.getStatus());

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private void upgradeAppointmentPriority() {
        try {
            System.out.println("\n--- Upgrade Appointment Priority ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String id = readInput("Enter appointment ID: ");
            if (id == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            System.out.println("Current priority: " + appointment.getPriority());
            System.out.println("Current fee: " + appointment.getFee());
            System.out.println("1. Urgent");
            System.out.println("2. Emergency");

            String choice = readInput("Select new priority: ");

            if (choice == null) {
                System.out.println("Operation cancelled. No changes made.");
                return;
            }

            String newPriority;

            if (choice.equals("1")) {
                newPriority = Appointment.URGENT;
            } else if (choice.equals("2")) {
                newPriority = Appointment.EMERGENCY;
            } else {
                System.out.println("Invalid priority choice.");
                return;
            }

            manager.upgradeAppointmentPriority(id, newPriority);

            System.out.println("Priority upgraded successfully.");
            System.out.println("New priority: " + appointment.getPriority());
            System.out.println("Updated fee: " + appointment.getFee());

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private void deleteAppointment() {
        try {
            System.out.println("\n--- Delete Appointment ---");
            System.out.println("Type CANCEL at any prompt to cancel.");

            String id = readInput("Enter appointment ID: ");

            if (id == null) {
                System.out.println("Operation cancelled.");
                return;
            }

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            System.out.println("Appointment ID: " + appointment.getId());
            System.out.println("Owner ID: " + appointment.getOwnerId());
            System.out.println("Microchip: " + appointment.getMicrochipNumber());
            System.out.println("Priority: " + appointment.getPriority());
            System.out.println("Status: " + appointment.getStatus());

            if (!confirmDeletion()) {
                System.out.println("Deletion cancelled.");
                return;
            }

            manager.deleteAppointment(id);
            System.out.println("Appointment deleted successfully.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ==============================
    // CLINIC DASHBOARD
    // ==============================

    private void clinicDashboard() {
        System.out.println("\n================================");
        System.out.println("         CLINIC DASHBOARD");
        System.out.println("================================");

        displayTriageQueue();
        displayWellnessPlanAlerts();

        System.out.println("\n================================");
        System.out.println("       END OF DASHBOARD");
        System.out.println("================================");
    }

    // Display active appointments in priority order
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

    // Display upcoming and expired wellness plans separately
    private void displayWellnessPlanAlerts() {
        System.out.println("\n--- WELLNESS PLAN ALERTS ---");

        ArrayList<Pet> upcomingAlerts = manager.getUpcomingWellnessPlanAlerts();

        System.out.println("\nEXPIRING WITHIN 30 DAYS");

        if (upcomingAlerts.isEmpty()) {
            System.out.println("No upcoming wellness plan expirations.");
        } else {
            for (Pet pet : upcomingAlerts) {
                System.out.println("--------------------------------");
                System.out.println("Pet name: " + pet.getName());
                System.out.println("Microchip: " + pet.getMicrochipNumber());
                System.out.println("Owner ID: " + pet.getOwnerId());
                System.out.println("Expiry date: " + pet.getWellnessPlanExpiryDate());
                System.out.println("Alert: " + manager.getWellnessAlertStatus(pet));
            }
        }

        System.out.println("\nEXPIRED WELLNESS PLANS");

        ArrayList<Pet> expiredPets = manager.getExpiredWellnessPlans();

        if (expiredPets.isEmpty()) {
            System.out.println("No expired wellness plans.");
        } else {
            for (Pet pet : expiredPets) {
                System.out.println("--------------------------------");
                System.out.println("Pet name: " + pet.getName());
                System.out.println("Microchip: " + pet.getMicrochipNumber());
                System.out.println("Owner ID: " + pet.getOwnerId());
                System.out.println("Expiry date: " + pet.getWellnessPlanExpiryDate());
                System.out.println("Alert: " + manager.getWellnessAlertStatus(pet));
            }
        }

        System.out.println("--------------------------------");
    }
}
