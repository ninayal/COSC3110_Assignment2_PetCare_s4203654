package petcare.ui;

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
                () -> ConsoleDisplay.breadcrumb(
                        "Owner Directory", auth.getCurrentUser()),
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
        ConsoleDisplay.sectionTitle("Add Owner");

        String id = prompts.ask("Enter owner ID: ");
        Contact contact = readContact("Enter ", "Enter initial password: ");

        ownerService.addOwner(new Owner(ownerService.getNextUserId(),
                contact.username(), contact.password(), contact.name(),
                contact.email(), UserStatus.ACTIVE, id, contact.phone()));

        System.out.println(
                ConsoleColors.success("Owner added successfully."));
    }

    // The same questions are asked when adding and when updating.
    private Contact readContact(String verb, String passwordQuestion) {
        String name = prompts.ask(verb + "full name: ");
        String phone = prompts.ask(verb + "phone number: ");
        String email = prompts.ask(verb + "email: ");
        String username = prompts.ask(verb + "username: ");
        String password = prompts.ask(passwordQuestion);

        return new Contact(name, phone, email, username, password);
    }

    private void viewAllOwners() {
        ConsoleDisplay.sectionTitle("Owner Directory");

        List<Owner> owners = ownerService.getAllOwners();

        if (owners.isEmpty()) {
            System.out.println(ConsoleColors.warning("No owners found."));
            return;
        }

        OwnerView.table(owners, ownerService::getLoyaltyTier);
        ConsoleDisplay.total("Total owners", owners.size());
    }

    // Finds one owner using the owner ID.
    private void searchOwner() {
        ConsoleDisplay.sectionTitle("Search Owner");

        Owner owner = ownerService.requireOwner(
                prompts.ask("Enter owner ID: "));

        System.out.println(ConsoleColors.success("Owner found."));
        OwnerView.card(owner, ownerService.getLoyaltyTier(owner));
    }

    // Updates an owner's contact and login details.
    private void updateOwner() {
        ConsoleDisplay.sectionTitle("Update Owner");

        String id = prompts.ask("Enter owner ID: ");
        Owner owner = ownerService.requireOwner(id);

        System.out.println(ConsoleColors.description("Current details:"));
        OwnerView.card(owner, ownerService.getLoyaltyTier(owner));

        Contact contact =
                readContact("Enter new ", "Enter new password: ");
        ownerService.updateOwner(id, contact.username(), contact.password(),
                contact.name(), contact.email(), contact.phone());

        System.out.println(
                ConsoleColors.success("Owner updated successfully."));
    }

    // Deactivates an owner after the user confirms the action.
    private void deleteOwner() {
        ConsoleDisplay.sectionTitle("Deactivate Owner");

        String id = prompts.ask("Enter owner ID: ");
        Owner owner = ownerService.requireOwner(id);
        ConsoleDisplay.detail("Owner name", owner.getFullName());

        if (!prompts.confirmDeletion()) {
            System.out.println(
                    ConsoleColors.warning("Deactivation cancelled."));
            return;
        }

        ownerService.deleteOwner(id);

        System.out.println(ConsoleColors.success(
                "Owner deactivated. The record is kept."));
    }

    private record Contact(String name, String phone, String email,
                           String username, String password) {
    }
}
