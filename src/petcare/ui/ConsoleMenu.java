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
 * Handles the console menu and user interactions for PetCare.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ConsoleMenu {

    private final ClinicManager manager;
    private final Scanner scanner;

    /**
     * Creates the console menu.
     *
     * @param manager clinic manager
     * @param scanner input scanner
     */
    public ConsoleMenu(ClinicManager manager, Scanner scanner) {

        if (manager == null || scanner == null) {
            throw new IllegalArgumentException("Manager and scanner cannot be null.");
        }

        this.manager = manager;
        this.scanner = scanner;
    }

    // ==============================
    // MAIN MENU
    // ==============================

    /**
     * Starts the main menu.
     */
    public void start() {

        boolean running = true;

        while (running) {

            displayMainMenu();

            String choice = readInput("Enter your choice: ");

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
                    displayInvalidChoice();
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

            String choice = readInput("Enter your choice: ");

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
                    displayInvalidChoice();
            }
        }
    }

    private void addOwner() {

        try {
            System.out.println("\n--- Add Owner ---");

            String id = readInput("Enter owner ID: ");
            String name = readInput("Enter full name: ");
            String phone = readInput("Enter phone number: ");

            Owner owner = new Owner(id, name, phone);

            manager.addOwner(owner);

            System.out.println("Owner added successfully.");

        } catch (IllegalArgumentException e) {
            displayError(e);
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

        String id = readInput("Enter owner ID: ");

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

            String id = readInput("Enter owner ID: ");

            Owner owner = manager.findOwnerById(id);

            if (owner == null) {
                System.out.println("Owner not found.");
                return;
            }

            System.out.println("Current name: " + owner.getFullName());
            System.out.println("Current phone: " + owner.getPhoneNumber());

            String name = readInput("Enter new full name: ");
            String phone = readInput("Enter new phone number: ");

            manager.updateOwner(id, name, phone);

            System.out.println("Owner updated successfully.");

        } catch (IllegalArgumentException e) {
            displayError(e);
        }
    }

    private void deleteOwner() {

        try {
            System.out.println("\n--- Delete Owner ---");

            String id = readInput("Enter owner ID: ");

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
            displayError(e);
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

            String choice = readInput("Enter your choice: ");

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
                    displayInvalidChoice();
            }
        }
    }

    private void addPet() {

        try {
            System.out.println("\n--- Register Pet ---");

            String microchip;
            while (true) {
                microchip = readInput("Enter microchip number: ");

                if (!microchip.matches("[0-9]{10}")) {
                    System.out.println("Error: Microchip number must contain exactly 10 digits.");
                    continue;
                }

                if (manager.findPetByMicrochip(microchip) != null) {
                    System.out.println("Error: Microchip number already exists.");
                    continue;
                }
                break;
            }

            String name = readNonBlankText("Enter pet name: ", "Pet name");
            String species = readNonBlankText("Enter species: ", "Species");

            ArrayList<Owner> owners = manager.getAllOwners();

            if (owners.isEmpty()) {
                System.out.println("No owners registered. Please add an owner first.");
                return;
            }

            System.out.println("\nRegistered owners:");
            for (Owner owner : owners) {
                System.out.println(owner.getId() + " | " + owner.getFullName());
            }

            String ownerId;
            while (true) {
                ownerId = readInput("Enter owner ID: ");

                if (!ownerId.matches("o-[0-9]{7}")) {
                    System.out.println("Error: Invalid owner ID. Use o- followed by 7 digits.");
                    continue;
                }

                if (manager.findOwnerById(ownerId) == null) {
                    System.out.println("Error: Owner does not exist.");
                    continue;
                }
                break;
            }

            LocalDateTime expiryDate = readDateWithRetry("Enter wellness plan expiry date (yyyy-MM-ddTHH:mm): ");

            Pet pet = new Pet(microchip, name, species, ownerId, expiryDate);
            manager.addPet(pet);

            System.out.println("Pet registered successfully.");

        } catch (IllegalArgumentException e) {
            displayError(e);
        }
    }

    /**
     * Reads a required text field and rejects invalid persistence characters immediately.
     */
    private String readNonBlankText(String prompt, String fieldName) {

        while (true) {
            String value = readInput(prompt);

            if (value.isBlank()) {
                System.out.println("Error: " + fieldName + " cannot be empty.");
            } else if (value.contains("|") || value.contains("\n") || value.contains("\r")) {
                System.out.println("Error: " + fieldName + " contains invalid characters.");
            } else {
                return value;
            }
        }
    }

    /**
     * Repeats date input until a valid ISO local date-time is entered.
     */
    private LocalDateTime readDateWithRetry(String prompt) {

        while (true) {
            String input = readInput(prompt);

            try {
                return LocalDateTime.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Error: Invalid date format. Use yyyy-MM-ddTHH:mm.");
            }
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

        String microchip = readInput("Enter microchip number: ");

        if (!microchip.matches("[0-9]{10}")) {
            System.out.println("Invalid microchip number format. Enter exactly 10 digits.");
            return;
        }

        Pet pet = manager.findPetByMicrochip(microchip);

        if (pet == null) {
            System.out.println("Pet not found.");
            return;
        }

        displayPetDetails(pet);
    }

    private void displayPetDetails(Pet pet) {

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

            String microchip = readInput("Enter microchip number: ");

            Pet pet = manager.findPetByMicrochip(microchip);

            if (pet == null) {
                System.out.println("Pet not found.");
                return;
            }

            System.out.println("Current name: " + pet.getName());
            System.out.println("Current species: " + pet.getSpecies());
            System.out.println("Current expiry: " + pet.getWellnessPlanExpiryDate());

            String name = readInput("Enter new name: ");
            String species = readInput("Enter new species: ");

            LocalDateTime expiryDate = readDate("Enter new expiry date (yyyy-MM-ddTHH:mm): ");

            manager.updatePet(microchip, name, species, expiryDate);

            System.out.println("Pet updated successfully.");

        } catch (IllegalArgumentException e) {
            displayError(e);
        }
    }

    private void deletePet() {

        try {
            System.out.println("\n--- Delete Pet ---");

            String microchip = readInput("Enter microchip number: ");

            Pet pet = manager.findPetByMicrochip(microchip);

            if (pet == null) {
                System.out.println("Pet not found.");
                return;
            }

            System.out.println("Pet: " + pet.getName());

            if (!confirmDeletion()) {
                System.out.println("Deletion cancelled.");
                return;
            }

            manager.deletePet(microchip);

            System.out.println("Pet deleted successfully.");

        } catch (IllegalArgumentException e) {
            displayError(e);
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

            String choice = readInput("Enter your choice: ");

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
                    displayInvalidChoice();
            }
        }
    }

    private void createAppointment() {

        try {
            System.out.println("\n--- Create Appointment ---");

            String id = readInput("Enter appointment ID: ");
            String ownerId = readInput("Enter owner ID: ");
            String microchip = readInput("Enter pet microchip number: ");

            LocalDateTime appointmentDate = readDate("Enter appointment date (yyyy-MM-ddTHH:mm): ");

            System.out.println("Priority options: Routine, Urgent, Emergency");

            String priority = readInput("Enter priority: ");

            double baseFee = readPositiveFee();

            LocalDateTime bookingDate = LocalDateTime.now();

            Appointment appointment = new Appointment(id, bookingDate, ownerId, microchip, appointmentDate, priority, baseFee);

            manager.addAppointment(appointment);

            System.out.println("Appointment created successfully.");

            displayAppointmentDetails(appointment);

        } catch (IllegalArgumentException e) {
            displayError(e);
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

        String id = readInput("Enter appointment ID: ");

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

            String id = readInput("Enter appointment ID: ");

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            String documentName = readInput("Enter document name (e.g. BloodTest.pdf): ");

            String filename = id + "_" + appointment.getMicrochipNumber() + "_" + documentName;

            manager.addAppointmentDocument(id, filename);

            System.out.println("Document added successfully.");
            System.out.println("Saved filename: " + filename);

        } catch (IllegalArgumentException e) {
            displayError(e);
        }
    }

    private void updateAppointmentStatus() {

        try {
            System.out.println("\n--- Update Appointment Status ---");

            String id = readInput("Enter appointment ID: ");

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            System.out.println("Current status: " + appointment.getStatus());

            String newStatus;

            if ("Scheduled".equals(appointment.getStatus())) {
                System.out.println("1. InTreatment");
                String choice = readInput("Select new status: ");

                if (!"1".equals(choice)) {
                    System.out.println("Invalid status choice. Select 1.");
                    return;
                }
                newStatus = "InTreatment";

            } else if ("InTreatment".equals(appointment.getStatus())) {
                System.out.println("1. Discharged");
                String choice = readInput("Select new status: ");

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
            displayError(e);
        }
    }

    private void upgradeAppointmentPriority() {

        try {
            System.out.println("\n--- Upgrade Appointment Priority ---");

            String id = readInput("Enter appointment ID: ");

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
            displayError(e);
        }
    }

    private void deleteAppointment() {

        try {
            System.out.println("\n--- Delete Appointment ---");

            String id = readInput("Enter appointment ID: ");

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println("Appointment not found.");
                return;
            }

            System.out.println("Appointment status: " + appointment.getStatus());

            if (!confirmDeletion()) {
                System.out.println("Deletion cancelled.");
                return;
            }

            manager.deleteAppointment(id);

            System.out.println("Appointment deleted successfully.");

        } catch (IllegalArgumentException e) {
            displayError(e);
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

    // ==============================
    // INPUT VALIDATION HELPERS
    // ==============================

    /**
     * Reads and trims one line of user input.
     *
     * @param prompt message displayed to the user
     * @return trimmed input
     */
    private String readInput(String prompt) {

        System.out.print(prompt);

        return scanner.nextLine().trim();
    }

    /**
     * Reads a date using the required ISO local date-time format.
     *
     * @param prompt input prompt
     * @return parsed date and time
     */
    private LocalDateTime readDate(String prompt) {

        String input = readInput(prompt);

        try {
            return LocalDateTime.parse(input);

        } catch (DateTimeParseException e) {

            throw new IllegalArgumentException("Invalid date format. Use yyyy-MM-ddTHH:mm.");
        }
    }

    /**
     * Reads a positive and finite base fee.
     *
     * @return validated base fee
     */
    private double readPositiveFee() {

        String input = readInput("Enter base fee: ");

        try {
            double fee = Double.parseDouble(input);

            if (!Double.isFinite(fee) || fee <= 0) {
                throw new IllegalArgumentException("Base fee must be a positive finite number.");
            }

            return fee;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException("Base fee must be a valid number.");
        }
    }

    /**
     * Requests confirmation before deleting a record.
     *
     * @return true if the user confirms deletion
     */
    private boolean confirmDeletion() {

        while (true) {

            String confirmation = readInput("Confirm deletion? (Y/N): ");

            if (confirmation.equalsIgnoreCase("Y")) {
                return true;
            }

            if (confirmation.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println("Please enter Y or N.");
        }
    }

    private void displayInvalidChoice() {
        System.out.println("Invalid choice. Please try again.");
    }

    private void displayError(IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
    }
}
