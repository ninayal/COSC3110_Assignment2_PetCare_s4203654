package petcare.ui;

import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Role;
import petcare.model.User;
import petcare.service.AuthService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import petcare.service.UserService;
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
                () -> System.out.println(
                        ConsoleColors.heading("  RESTORE RECORDS")),
                "Back")
                .add("List Inactive Records", this::listInactive, Role.MANAGER)
                .add("Restore User Account", this::restoreUser, Role.MANAGER)
                .add("Restore Owner", this::restoreOwner, Role.MANAGER)
                .add("Restore Pet", this::restorePet, Role.MANAGER)
                .show();
    }

    private void listInactive() {
        System.out.println(ConsoleColors.heading("Inactive user accounts"));
        for (User user : userService.getInactiveUsers()) {
            System.out.println(user.getUserId() + " | " + user.getRole()
                    + " | " + user.getFullName());
        }

        System.out.println(ConsoleColors.heading("Inactive owners"));
        for (Owner owner : ownerService.getInactiveOwners()) {
            System.out.println(
                    owner.getOwnerId() + " | " + owner.getFullName());
        }

        System.out.println(ConsoleColors.heading("Inactive pets"));
        for (Pet pet : petService.getInactivePets()) {
            System.out.println(pet.getMicrochipNumber() + " | "
                    + pet.getName() + " | " + pet.getSpecies()
                    + " | care complexity " + pet.getCareComplexityFactor()
                    + " | " + pet.getOwnerId());
        }
    }

    private void restoreUser() {
        userService.restoreUser(prompts.readInput(
                ConsoleColors.prompt("Enter user ID: ")));
        System.out.println(ConsoleColors.success("Account restored."));
    }

    private void restoreOwner() {
        ownerService.restoreOwner(prompts.readInput(
                ConsoleColors.prompt("Enter owner ID: ")));
        System.out.println(ConsoleColors.success("Owner restored."));
    }

    private void restorePet() {
        petService.restorePet(prompts.readInput(
                ConsoleColors.prompt("Enter microchip number: ")));
        System.out.println(ConsoleColors.success("Pet restored."));
    }
}
