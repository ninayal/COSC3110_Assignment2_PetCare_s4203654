package petcare.ui;

/**
 * Handles the owner directory menu and its actions.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.exception.PetCareException;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.UserStatus;
import petcare.service.OwnerService;

import java.util.List;
import java.util.Scanner;

public class OwnerMenu {

    private static final String DIVIDER =
            "------------------------------------------------";

    private final OwnerService ownerService;
    private final ConsolePrompts prompts;

    public OwnerMenu(OwnerService ownerService, Scanner scanner) {
        this.ownerService = ownerService;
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
        displayOption("5.", "Deactivate Owner");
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

            String email = prompts.readInput(
                    ConsoleColors.prompt("Enter email: ")
            );

            String username = prompts.readInput(
                    ConsoleColors.prompt("Enter username: ")
            );

            String password = prompts.readInput(
                    ConsoleColors.prompt("Enter initial password: ")
            );

            Owner owner = new Owner(ownerService.getNextUserId(), username,
                    password, name, email, UserStatus.ACTIVE, id, phone);
            ownerService.addOwner(owner);

            System.out.println(
                    ConsoleColors.success("Owner added successfully.")
            );

        } catch (IllegalArgumentException | PetCareException e) {
            prompts.displayError(e);
        }
    }

    // Gets all owners and displays their details.
    private void viewAllOwners() {
        displaySectionTitle("Owner Directory");

        List<Owner> owners = ownerService.getAllOwners();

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

        Owner owner = ownerService.findOwnerById(id);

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

        displayDetail("Owner ID", owner.getOwnerId());
        displayDetail("Full name", owner.getFullName());
        displayDetail("Phone number", owner.getPhoneNumber());
        displayDetail("Email", owner.getEmail());
        displayDetail("Username", owner.getUsername());
        displayDetail("Account status", owner.getStatus().name());
        displayDetail("Pets", String.valueOf(owner.getPets().stream()
                .filter(Pet::isActive).count()));
        displayDetail(
                "Loyalty tier",
                ownerService.getLoyaltyTier(owner).name()
        );
        displayDetail(
                "Total discharged spending (VND)",
                String.format("%.2f", owner.getTotalDischargedSpending())
        );
    }

    // Updates an owner's contact and login details.
    private void updateOwner() {
        try {
            displaySectionTitle("Update Owner");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter owner ID: ")
            );

            Owner owner = ownerService.findOwnerById(id);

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

            String email = prompts.readInput(
                    ConsoleColors.prompt("Enter new email: ")
            );

            String username = prompts.readInput(
                    ConsoleColors.prompt("Enter new username: ")
            );

            String password = prompts.readInput(
                    ConsoleColors.prompt("Enter new password: ")
            );

            ownerService.updateOwner(
                    id, username, password, name, email, phone);

            System.out.println(
                    ConsoleColors.success("Owner updated successfully.")
            );

        } catch (IllegalArgumentException | PetCareException e) {
            prompts.displayError(e);
        }
    }

    // Deactivates an owner after the user confirms the action.
    private void deleteOwner() {
        try {
            displaySectionTitle("Deactivate Owner");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter owner ID: ")
            );

            Owner owner = ownerService.findOwnerById(id);

            if (owner == null) {
                System.out.println(
                        ConsoleColors.warning("Owner not found.")
                );
                return;
            }

            displayDetail("Owner name", owner.getFullName());

            if (!prompts.confirmDeletion()) {
                System.out.println(
                        ConsoleColors.warning("Deactivation cancelled.")
                );
                return;
            }

            ownerService.deleteOwner(id);

            System.out.println(
                    ConsoleColors.success("Owner deactivated. The record is kept.")
            );

        } catch (IllegalArgumentException | PetCareException e) {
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
