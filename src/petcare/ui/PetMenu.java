package petcare.ui;

import petcare.exception.DuplicateEntityException;
import petcare.exception.InvalidInputException;
import petcare.model.BreedSize;
import petcare.model.Cat;
import petcare.model.Dog;
import petcare.model.ExoticPet;
import petcare.model.InputRules;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Role;
import petcare.service.AuthService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/**
 * Handles the pet records menu and its actions.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class PetMenu {

    private final AuthService auth;
    private final PetService petService;
    private final OwnerService ownerService;
    private final ConsolePrompts prompts;

    PetMenu(
            AuthService auth, PetService petService,
            OwnerService ownerService, Scanner scanner) {
        this.auth = auth;
        this.petService = petService;
        this.ownerService = ownerService;
        this.prompts = new ConsolePrompts(scanner);
    }

    // The menu lists only what the current role may do.
    void show() {
        new ActionMenu(auth, prompts,
                () -> System.out.println(
                        ConsoleColors.heading("  PET RECORDS")),
                "Back")
                .add("Register Pet", this::addPet,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("View All Pets", this::viewAllPets,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST)
                .add("Search Pet", this::searchPet,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST)
                .add("Update Pet", this::updatePet,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("Deactivate Pet", this::deletePet, Role.MANAGER)
                .show();
    }

    // Registers a new pet and links it to an existing owner.
    private void addPet() {
        ConsoleDisplay.sectionTitle("Register Pet");
        List<Owner> owners = ownerService.getAllOwners();

        if (owners.isEmpty()) {
            System.out.println(ConsoleColors.warning(
                    "No owners registered. Please add an owner first."));
            return;
        }
        System.out.println(ConsoleColors.description(
                "Type cancel at any question to stop."));

        String microchip = prompts.readUntilValid(
                "Enter microchip number: ", this::checkNewMicrochip);
        String name = prompts.readText("Enter pet name: ", "Pet name");
        String type = prompts.readUntilValid(
                "Pet type (1. Dog, 2. Cat, 3. Exotic): ", this::checkPetType);

        displayRegisteredOwners(owners);
        String ownerId = prompts.readUntilValid("Enter owner ID: ",
                value -> ownerService.requireOwner(value).getOwnerId());
        LocalDateTime expiryDate = prompts.readUntilValid(
                "Enter wellness plan expiry date (yyyy-MM-ddTHH:mm): ",
                ConsolePrompts::parseDateTime);

        petService.addPet(
                createPet(type, microchip, name, ownerId, expiryDate));
        System.out.println(
                ConsoleColors.success("Pet registered successfully."));
    }

    // A microchip must be 10 digits and not used by any other pet.
    private String checkNewMicrochip(String value) {
        InputRules.requireMicrochip(value);

        if (petService.isMicrochipTaken(value)) {
            throw new DuplicateEntityException(
                    "Microchip number already exists.");
        }
        return value;
    }

    private String checkPetType(String value) {
        if (!value.matches("[1-3]")) {
            throw new InvalidInputException("Please choose 1, 2 or 3.");
        }
        return value;
    }

    // Asks for the extra details and creates the chosen type of pet.
    private Pet createPet(
            String type, String microchip, String name,
            String ownerId, LocalDateTime expiryDate) {
        return switch (type) {
            case "1" -> new Dog(microchip, name, ownerId, expiryDate, true,
                    prompts.readUntilValid(
                            "Breed size (Small, Medium, Large): ",
                            BreedSize::fromLabel));
            case "2" -> new Cat(microchip, name, ownerId, expiryDate, true,
                    prompts.readYesNo("Indoor only? (Y/N): "));
            default -> new ExoticPet(microchip, name, ownerId, expiryDate,
                    true,
                    prompts.readText("Species (e.g. Rabbit): ", "Species"),
                    prompts.readYesNo("Requires specialist? (Y/N): "));
        };
    }

    // Displays the owners that can be linked to a new pet.
    private void displayRegisteredOwners(List<Owner> owners) {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("REGISTERED OWNERS")
        );
        ConsoleDisplay.divider();

        for (Owner owner : owners) {
            System.out.println(
                    ConsoleColors.colour(owner.getOwnerId(), ConsoleColors.CREAM)
                            + " | "
                            + ConsoleColors.colour(
                            owner.getFullName(),
                            ConsoleColors.WHITE
                    )
            );
        }
    }

    // Gets all pets and displays their details.
    private void viewAllPets() {
        ConsoleDisplay.sectionTitle("Pet Records");

        List<Pet> pets = petService.getAllPets();

        if (pets.isEmpty()) {
            System.out.println(
                    ConsoleColors.warning("No pets found.")
            );
            return;
        }

        for (Pet pet : pets) {
            displayPetDetails(pet);
        }

        ConsoleDisplay.divider();
        System.out.println(
                ConsoleColors.heading("Total pets: " + pets.size())
        );
    }

    // Finds a pet using its 10-digit microchip number.
    private void searchPet() {
        ConsoleDisplay.sectionTitle("Search Pet");

        Pet pet = petService.requirePet(prompts.readInput(
                ConsoleColors.prompt("Enter microchip number: ")));

        System.out.println(ConsoleColors.success("Pet found."));
        displayPetDetails(pet);
    }

    // Displays the details of one pet.
    private void displayPetDetails(Pet pet) {
        ConsoleDisplay.divider();
        ConsoleDisplay.petSummary(pet);
        ConsoleDisplay.detail("Owner ID", pet.getOwnerId());
        ConsoleDisplay.detail(
                "Wellness expiry", pet.getWellnessPlanExpiryDate());
    }

    // Updates a pet's name and wellness plan expiry date.
    private void updatePet() {
        ConsoleDisplay.sectionTitle("Update Pet");

        String microchip = prompts.readInput(
                ConsoleColors.prompt("Enter microchip number: "));
        Pet pet = petService.requirePet(microchip);

        System.out.println(ConsoleColors.description("Current details:"));
        displayPetDetails(pet);

        String name = prompts.readInput(
                ConsoleColors.prompt("Enter new name: "));
        LocalDateTime expiryDate = prompts.readDate(ConsoleColors.prompt(
                "Enter new expiry date (yyyy-MM-ddTHH:mm): "));

        petService.updatePet(microchip, name, expiryDate);
        System.out.println(
                ConsoleColors.success("Pet updated successfully."));
    }

    // Deactivates a pet after the user confirms the action.
    private void deletePet() {
        ConsoleDisplay.sectionTitle("Deactivate Pet");

        String microchip = prompts.readInput(
                ConsoleColors.prompt("Enter microchip number: "));
        displayPetDetails(petService.requirePet(microchip));

        if (!prompts.confirmDeletion()) {
            System.out.println(
                    ConsoleColors.warning("Deactivation cancelled."));
            return;
        }

        petService.deletePet(microchip);
        System.out.println(ConsoleColors.success(
                "Pet deactivated. The record is kept."));
    }
}
