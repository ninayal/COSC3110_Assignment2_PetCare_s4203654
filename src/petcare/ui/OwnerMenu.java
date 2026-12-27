package petcare.ui;

import petcare.exception.PetCareException;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Role;
import petcare.model.UserStatus;
import petcare.service.AuthService;
import petcare.service.OwnerService;
import java.util.List;
import java.util.Scanner;

/**
 * Handles the owner directory menu and its actions.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class OwnerMenu {

    private final AuthService auth;
    private final OwnerService ownerService;
    private final ConsolePrompts prompts;

    OwnerMenu(
            AuthService auth, OwnerService ownerService, Scanner scanner) {
        this.auth = auth;
        this.ownerService = ownerService;
        this.prompts = new ConsolePrompts(scanner);
    }

    // The menu lists only what the current role may do.
    void show() {
        new ActionMenu(auth, prompts,
                () -> System.out.println(
                        ConsoleColors.heading("  OWNER DIRECTORY")),
                "Back")
                .add("Add Owner", this::addOwner,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("View All Owners", this::viewAllOwners,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("Search Owner", this::searchOwner,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("Update Owner", this::updateOwner,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("Deactivate Owner", this::deleteOwner, Role.MANAGER)
                .show();
    }

    // Adds a new owner using the details entered by the user.
    private void addOwner() {
        try {
            ConsoleDisplay.sectionTitle("Add Owner");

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
        ConsoleDisplay.sectionTitle("Owner Directory");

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

        ConsoleDisplay.divider();
        System.out.println(
                ConsoleColors.heading("Total owners: " + owners.size())
        );
    }

    // Finds one owner using the owner ID.
    private void searchOwner() {
        ConsoleDisplay.sectionTitle("Search Owner");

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
        ConsoleDisplay.divider();

        ConsoleDisplay.detail("Owner ID", owner.getOwnerId());
        ConsoleDisplay.detail("Full name", owner.getFullName());
        ConsoleDisplay.detail("Phone number", owner.getPhoneNumber());
        ConsoleDisplay.detail("Email", owner.getEmail());
        ConsoleDisplay.detail("Username", owner.getUsername());
        ConsoleDisplay.detail("Account status", owner.getStatus());
        ConsoleDisplay.detail("Pets", owner.getPets().stream()
                .filter(Pet::isActive).count());
        ConsoleDisplay.detail(
                "Loyalty tier",
                ownerService.getLoyaltyTier(owner)
        );
        ConsoleDisplay.detail(
                "Total discharged spending (VND)",
                ConsoleDisplay.money(owner.getTotalDischargedSpending())
        );
    }

    // Updates an owner's contact and login details.
    private void updateOwner() {
        try {
            ConsoleDisplay.sectionTitle("Update Owner");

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
            ConsoleDisplay.sectionTitle("Deactivate Owner");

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

            ConsoleDisplay.detail("Owner name", owner.getFullName());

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
}
