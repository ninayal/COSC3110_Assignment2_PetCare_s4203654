package petcare.ui;

/**
 * Handles the pet records menu and its actions.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.exception.PetCareException;
import petcare.model.Cat;
import petcare.model.Dog;
import petcare.model.ExoticPet;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Role;
import petcare.service.AuthService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class PetMenu {

    private static final String DIVIDER =
            "------------------------------------------------";

    private final AuthService auth;
    private final PetService petService;
    private final OwnerService ownerService;
    private final ConsolePrompts prompts;

    public PetMenu(
            AuthService auth, PetService petService,
            OwnerService ownerService, Scanner scanner) {
        this.auth = auth;
        this.petService = petService;
        this.ownerService = ownerService;
        this.prompts = new ConsolePrompts(scanner);
    }

    // The menu lists only what the current role may do.
    public void show() {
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
        try {
            displaySectionTitle("Register Pet");

            String microchip;

            // Checks the microchip format and makes sure it is unique.
            while (true) {
                microchip = prompts.readInput(
                        ConsoleColors.prompt("Enter microchip number: ")
                );

                if (!microchip.matches("[0-9]{10}")) {
                    System.out.println(
                            ConsoleColors.error(
                                    "Microchip number must contain exactly 10 digits."
                            )
                    );
                    continue;
                }

                if (petService.isMicrochipTaken(microchip)) {
                    System.out.println(
                            ConsoleColors.error(
                                    "Microchip number already exists."
                            )
                    );
                    continue;
                }

                break;
            }

            String name = prompts.readNonBlankText(
                    ConsoleColors.prompt("Enter pet name: "),
                    "Pet name"
            );

            String type;

            while (true) {
                type = prompts.readInput(ConsoleColors.prompt(
                        "Pet type (1. Dog, 2. Cat, 3. Exotic): "));

                if (type.matches("[1-3]")) {
                    break;
                }

                prompts.displayInvalidChoice();
            }

            List<Owner> owners = ownerService.getAllOwners();

            if (owners.isEmpty()) {
                System.out.println(
                        ConsoleColors.warning(
                                "No owners registered. Please add an owner first."
                        )
                );
                return;
            }

            displayRegisteredOwners(owners);

            String ownerId;

            // Checks that the owner ID has the correct format and exists.
            while (true) {
                ownerId = prompts.readInput(
                        ConsoleColors.prompt("Enter owner ID: ")
                );

                if (!ownerId.matches("o-[0-9]{7}")) {
                    System.out.println(
                            ConsoleColors.error(
                                    "Invalid owner ID. Use o- followed by 7 digits."
                            )
                    );
                    continue;
                }

                if (ownerService.findOwnerById(ownerId) == null) {
                    System.out.println(
                            ConsoleColors.error("Owner does not exist.")
                    );
                    continue;
                }

                break;
            }

            LocalDateTime expiryDate = prompts.readDateWithRetry(
                    ConsoleColors.prompt(
                            "Enter wellness plan expiry date (yyyy-MM-ddTHH:mm): "
                    )
            );

            Pet pet = createPet(
                    type, microchip, name, ownerId, expiryDate);

            petService.addPet(pet);

            System.out.println(
                    ConsoleColors.success("Pet registered successfully.")
            );

        } catch (IllegalArgumentException | PetCareException e) {
            prompts.displayError(e);
        }
    }

    // Asks for the extra details and creates the chosen type of pet.
    private Pet createPet(
            String type, String microchip, String name,
            String ownerId, LocalDateTime expiryDate) {
        if ("1".equals(type)) {
            String breedSize = prompts.readInput(ConsoleColors.prompt(
                    "Breed size (Small, Medium, Large): "));
            return new Dog(microchip, name, ownerId, expiryDate,
                    true, breedSize);
        }

        if ("2".equals(type)) {
            return new Cat(microchip, name, ownerId, expiryDate,
                    true, readYesNo("Indoor only? (Y/N): "));
        }

        String speciesType = prompts.readNonBlankText(
                ConsoleColors.prompt("Species (e.g. Rabbit): "), "Species");
        return new ExoticPet(microchip, name, ownerId, expiryDate,
                true, speciesType, readYesNo("Requires specialist? (Y/N): "));
    }

    private boolean readYesNo(String question) {
        while (true) {
            String answer = prompts.readInput(ConsoleColors.prompt(question));

            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("N") || prompts.isEndOfInput()) {
                return false;
            }

            System.out.println(
                    ConsoleColors.warning("Please enter Y or N."));
        }
    }

    // Displays the owners that can be linked to a new pet.
    private void displayRegisteredOwners(List<Owner> owners) {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("REGISTERED OWNERS")
        );
        displayDivider();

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
        displaySectionTitle("Pet Records");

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

        displayDivider();
        System.out.println(
                ConsoleColors.heading("Total pets: " + pets.size())
        );
    }

    // Finds a pet using its 10-digit microchip number.
    private void searchPet() {
        displaySectionTitle("Search Pet");

        String microchip = prompts.readInput(
                ConsoleColors.prompt("Enter microchip number: ")
        );

        if (!microchip.matches("[0-9]{10}")) {
            System.out.println(
                    ConsoleColors.error(
                            "Invalid microchip number. Enter exactly 10 digits."
                    )
            );
            return;
        }

        Pet pet = petService.findPetByMicrochip(microchip);

        if (pet == null) {
            System.out.println(
                    ConsoleColors.warning("Pet not found.")
            );
            return;
        }

        System.out.println(
                ConsoleColors.success("Pet found.")
        );
        displayPetDetails(pet);
    }

    // Displays the details of one pet.
    private void displayPetDetails(Pet pet) {
        displayDivider();

        displayDetail("Microchip", pet.getMicrochipNumber());
        displayDetail("Name", pet.getName());
        displayDetail("Species", pet.getSpecies());
        displayDetail(
                "Care complexity",
                String.valueOf(pet.getCareComplexityFactor())
        );
        displayDetail("Owner ID", pet.getOwnerId());
        displayDetail(
                "Wellness expiry",
                pet.getWellnessPlanExpiryDate().toString()
        );
    }

    // Updates a pet's name and wellness plan expiry date.
    private void updatePet() {
        try {
            displaySectionTitle("Update Pet");

            String microchip = prompts.readInput(
                    ConsoleColors.prompt("Enter microchip number: ")
            );

            Pet pet = petService.findPetByMicrochip(microchip);

            if (pet == null) {
                System.out.println(
                        ConsoleColors.warning("Pet not found.")
                );
                return;
            }

            System.out.println(
                    ConsoleColors.description("Current details:")
            );
            displayPetDetails(pet);

            String name = prompts.readInput(
                    ConsoleColors.prompt("Enter new name: ")
            );

            LocalDateTime expiryDate = prompts.readDate(
                    ConsoleColors.prompt(
                            "Enter new expiry date (yyyy-MM-ddTHH:mm): "
                    )
            );

            petService.updatePet(microchip, name, expiryDate);

            System.out.println(
                    ConsoleColors.success("Pet updated successfully.")
            );

        } catch (IllegalArgumentException | PetCareException e) {
            prompts.displayError(e);
        }
    }

    // Deactivates a pet after the user confirms the action.
    private void deletePet() {
        try {
            displaySectionTitle("Deactivate Pet");

            String microchip = prompts.readInput(
                    ConsoleColors.prompt("Enter microchip number: ")
            );

            Pet pet = petService.findPetByMicrochip(microchip);

            if (pet == null) {
                System.out.println(
                        ConsoleColors.warning("Pet not found.")
                );
                return;
            }

            displayDetail("Pet name", pet.getName());
            displayDetail("Microchip", pet.getMicrochipNumber());

            if (!prompts.confirmDeletion()) {
                System.out.println(
                        ConsoleColors.warning("Deactivation cancelled.")
                );
                return;
            }

            petService.deletePet(microchip);

            System.out.println(
                    ConsoleColors.success("Pet deactivated. The record is kept.")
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

    // Displays a heading before each pet action.
    private void displaySectionTitle(String title) {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("--- " + title + " ---")
        );
    }

    // Uses the same divider throughout the pet menu.
    private void displayDivider() {
        System.out.println(
                ConsoleColors.divider(DIVIDER)
        );
    }
}
