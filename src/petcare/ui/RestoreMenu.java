package petcare.ui;

import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Role;
import petcare.model.User;
import petcare.service.AuthService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import petcare.service.UserService;
import java.util.List;
import java.util.Scanner;

/**
 * Lets the manager list and restore inactive records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class RestoreMenu {

    private final AuthService auth;
    private final UserService userService;
    private final OwnerService ownerService;
    private final PetService petService;
    private final ConsolePrompts prompts;

    RestoreMenu(
            AuthService auth,
            UserService userService,
            OwnerService ownerService,
            PetService petService,
            Scanner scanner
    ) {
        this.auth = auth;
        this.userService = userService;
        this.ownerService = ownerService;
        this.petService = petService;
        this.prompts = new ConsolePrompts(scanner);
    }

    void show() {
        new ActionMenu(auth, prompts,
                () -> ConsoleDisplay.breadcrumb(
                        "Restore Records", auth.getCurrentUser()),
                "Back")
                .add("List Inactive Records", this::listInactive, Role.MANAGER)
                .add("Restore User Account", this::restoreUser, Role.MANAGER)
                .add("Restore Owner", this::restoreOwner, Role.MANAGER)
                .add("Restore Pet", this::restorePet, Role.MANAGER)
                .show();
    }

    private void listInactive() {
        listUsers(userService.getInactiveUsers());
        listOwners(ownerService.getInactiveOwners());
        listPets(petService.getInactivePets());
    }

    private void listUsers(List<User> users) {
        System.out.println(ConsoleColors.heading("Inactive user accounts"));
        ConsoleTable table =
                new ConsoleTable("User ID", "Role", "Full name");
        users.forEach(user -> table.row(
                user.getUserId(), user.getRole(), user.getFullName()));
        table.print();
    }

    private void listOwners(List<Owner> owners) {
        System.out.println(ConsoleColors.heading("Inactive owners"));
        ConsoleTable table = new ConsoleTable("Owner ID", "Full name");
        owners.forEach(owner ->
                table.row(owner.getOwnerId(), owner.getFullName()));
        table.print();
    }

    private void listPets(List<Pet> pets) {
        System.out.println(ConsoleColors.heading("Inactive pets"));
        PetView.table(pets);
    }

    private void restoreUser() {
        userService.restoreUser(prompts.ask("Enter user ID: "));
        System.out.println(ConsoleColors.success("Account restored."));
    }

    private void restoreOwner() {
        ownerService.restoreOwner(prompts.ask("Enter owner ID: "));
        System.out.println(ConsoleColors.success("Owner restored."));
    }

    private void restorePet() {
        petService.restorePet(prompts.ask("Enter microchip number: "));
        System.out.println(ConsoleColors.success("Pet restored."));
    }
}
