package petcare.ui;

/**
 * Handles the owner directory menu and its actions.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.manager.ClinicManager;
import petcare.model.Owner;

import java.util.ArrayList;
import java.util.Scanner;

public class OwnerMenu {

    private static final String DIVIDER =
            "------------------------------------------------";

    private final ClinicManager manager;
    private final ConsolePrompts prompts;

    public OwnerMenu(ClinicManager manager, Scanner scanner) {
        if (manager == null || scanner == null) {
            throw new IllegalArgumentException(
                    "Manager and scanner cannot be null."
            );
        }

        this.manager = manager;
        this.prompts = new ConsolePrompts(scanner);
    }

    // Keeps showing the owner menu until the user goes back.
    public void show() {
        boolean running = true;

        while (running && !prompts.isEndOfInput()) {
            displayMenu();

            String choice = prompts.readInput(
                    ConsoleColors.prompt("Select an option [1-6]: ")
            );

            switch (choice) {
                case "1" -> addOwner();
                case "2" -> viewAllOwners();
                case "3" -> searchOwner();
                case "4" -> updateOwner();
                case "5" -> deleteOwner();
                case "6" -> running = false;
                default -> prompts.displayInvalidChoice();
            }
        }
    }

    // Prints the owner menu options.
    private void displayMenu() {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("  OWNER DIRECTORY")
        );
        displayDivider();

        displayOption("1.", "Add Owner");
        displayOption("2.", "View All Owners");
        displayOption("3.", "Search Owner");
        displayOption("4.", "Update Owner");
        displayOption("5.", "Delete Owner");
        displayOption("6.", "Back to Main Menu");

        displayDivider();
    }

    // Displays one menu option.
    private void displayOption(String number, String text) {
        System.out.println(
                "  " + ConsoleColors.option(number, text)
        );
    }

    // Adds a new owner using the details entered by the user.
    private void addOwner() {
        try {
            displaySectionTitle("Add Owner");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter owner ID: ")
            );

            String name = prompts.readInput(
                    ConsoleColors.prompt("Enter full name: ")
            );

            String phone = prompts.readInput(
                    ConsoleColors.prompt("Enter phone number: ")
            );

            Owner owner = new Owner(id, name, phone);
            manager.addOwner(owner);

            System.out.println(
                    ConsoleColors.success("Owner added successfully.")
            );

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    // Gets all owners and displays their details.
    private void viewAllOwners() {
        displaySectionTitle("Owner Directory");

        ArrayList<Owner> owners = manager.getAllOwners();

        if (owners.isEmpty()) {
            System.out.println(
                    ConsoleColors.warning("No owners found.")
            );
            return;
        }

        for (Owner owner : owners) {
            displayOwnerDetails(owner);
        }

        displayDivider();
        System.out.println(
                ConsoleColors.heading("Total owners: " + owners.size())
        );
    }

    // Finds one owner using the owner ID.
    private void searchOwner() {
        displaySectionTitle("Search Owner");

        String id = prompts.readInput(
                ConsoleColors.prompt("Enter owner ID: ")
        );

        Owner owner = manager.findOwnerById(id);

        if (owner == null) {
            System.out.println(
                    ConsoleColors.warning("Owner not found.")
            );
            return;
        }

        System.out.println(
                ConsoleColors.success("Owner found.")
        );
        displayOwnerDetails(owner);
    }

    // Displays the details of one owner.
    private void displayOwnerDetails(Owner owner) {
        displayDivider();

        displayDetail("Owner ID", owner.getId());
        displayDetail("Full name", owner.getFullName());
        displayDetail("Phone number", owner.getPhoneNumber());
    }

    // Updates an owner's name and phone number.
    private void updateOwner() {
        try {
            displaySectionTitle("Update Owner");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter owner ID: ")
            );

            Owner owner = manager.findOwnerById(id);

            if (owner == null) {
                System.out.println(
                        ConsoleColors.warning("Owner not found.")
                );
                return;
            }

            System.out.println(
                    ConsoleColors.description("Current details:")
            );
            displayOwnerDetails(owner);

            String name = prompts.readInput(
                    ConsoleColors.prompt("Enter new full name: ")
            );

            String phone = prompts.readInput(
                    ConsoleColors.prompt("Enter new phone number: ")
            );

            manager.updateOwner(id, name, phone);

            System.out.println(
                    ConsoleColors.success("Owner updated successfully.")
            );

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    // Deletes an owner after the user confirms the action.
    private void deleteOwner() {
        try {
            displaySectionTitle("Delete Owner");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter owner ID: ")
            );

            Owner owner = manager.findOwnerById(id);

            if (owner == null) {
                System.out.println(
                        ConsoleColors.warning("Owner not found.")
                );
                return;
            }

            displayDetail("Owner name", owner.getFullName());

            if (!prompts.confirmDeletion()) {
                System.out.println(
                        ConsoleColors.warning("Deletion cancelled.")
                );
                return;
            }

            manager.deleteOwner(id);

            System.out.println(
                    ConsoleColors.success("Owner deleted successfully.")
            );

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    // Prints a label and its value in the same format.
    private void displayDetail(String label, String value) {
        System.out.println(
                ConsoleColors.description(label + ": ")
                        + ConsoleColors.colour(value, ConsoleColors.WHITE)
        );
    }

    // Displays a heading before each owner action.
    private void displaySectionTitle(String title) {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("--- " + title + " ---")
        );
    }

    // Uses the same divider throughout the owner menu.
    private void displayDivider() {
        System.out.println(
                ConsoleColors.divider(DIVIDER)
        );
    }
}
