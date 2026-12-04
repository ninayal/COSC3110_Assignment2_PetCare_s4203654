package petcare.ui;

/**
 * Coordinates the owner console workflows.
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

public class OwnerMenu {
    private final ClinicManager manager;
    private final ConsolePrompts prompts;

    public OwnerMenu(ClinicManager manager, Scanner scanner) {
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
            System.out.println("       OWNER DIRECTORY");
            System.out.println("================================");
            System.out.println("1. Add Owner");
            System.out.println("2. View All Owners");
            System.out.println("3. Search Owner");
            System.out.println("4. Update Owner");
            System.out.println("5. Delete Owner");
            System.out.println("6. Back to Main Menu");
            System.out.println("================================");

            String choice = prompts.readInput("Enter your choice: ");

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
                    prompts.displayInvalidChoice();
            }
        }
    }

    private void addOwner() {

        try {
            System.out.println("\n--- Add Owner ---");

            String id = prompts.readInput("Enter owner ID: ");
            String name = prompts.readInput("Enter full name: ");
            String phone = prompts.readInput("Enter phone number: ");

            Owner owner = new Owner(id, name, phone);

            manager.addOwner(owner);

            System.out.println("Owner added successfully.");

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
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

        String id = prompts.readInput("Enter owner ID: ");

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

            String id = prompts.readInput("Enter owner ID: ");

            Owner owner = manager.findOwnerById(id);

            if (owner == null) {
                System.out.println("Owner not found.");
                return;
            }

            System.out.println("Current name: " + owner.getFullName());
            System.out.println("Current phone: " + owner.getPhoneNumber());

            String name = prompts.readInput("Enter new full name: ");
            String phone = prompts.readInput("Enter new phone number: ");

            manager.updateOwner(id, name, phone);

            System.out.println("Owner updated successfully.");

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    private void deleteOwner() {

        try {
            System.out.println("\n--- Delete Owner ---");

            String id = prompts.readInput("Enter owner ID: ");

            Owner owner = manager.findOwnerById(id);

            if (owner == null) {
                System.out.println("Owner not found.");
                return;
            }

            System.out.println("Owner: " + owner.getFullName());

            if (!prompts.confirmDeletion()) {
                System.out.println("Deletion cancelled.");
                return;
            }

            manager.deleteOwner(id);

            System.out.println("Owner deleted successfully.");

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }
}
