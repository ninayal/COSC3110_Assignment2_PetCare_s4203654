package petcare.ui;

/**
 * Handles the pet records menu and its actions.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.manager.ClinicManager;
import petcare.model.Owner;
import petcare.model.Pet;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

public class PetMenu {

    private static final String DIVIDER =
            "------------------------------------------------";

    private final ClinicManager manager;
    private final ConsolePrompts prompts;

    public PetMenu(ClinicManager manager, Scanner scanner) {
        if (manager == null || scanner == null) {
            throw new IllegalArgumentException(
                    "Manager and scanner cannot be null."
            );
        }

        this.manager = manager;
        this.prompts = new ConsolePrompts(scanner);
    }

    // Keeps showing the pet menu until the user goes back.
    public void show() {
        boolean running = true;

        while (running && !prompts.isEndOfInput()) {
            displayMenu();

            String choice = prompts.readInput(
                    ConsoleColors.prompt("Select an option [1-6]: ")
            );

            switch (choice) {
                case "1" -> addPet();
                case "2" -> viewAllPets();
                case "3" -> searchPet();
                case "4" -> updatePet();
                case "5" -> deletePet();
                case "6" -> running = false;
                default -> prompts.displayInvalidChoice();
            }
        }
    }

    // Prints the pet menu options.
    private void displayMenu() {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("  PET RECORDS")
        );
        displayDivider();

        displayOption("1.", "Register Pet");
        displayOption("2.", "View All Pets");
        displayOption("3.", "Search Pet");
        displayOption("4.", "Update Pet");
        displayOption("5.", "Delete Pet");
        displayOption("6.", "Back to Main Menu");

        displayDivider();
    }

    // Displays one menu option.
    private void displayOption(String number, String text) {
        System.out.println(
                "  " + ConsoleColors.option(number, text)
        );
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

                if (manager.findPetByMicrochip(microchip) != null) {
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

            String species = prompts.readNonBlankText(
                    ConsoleColors.prompt("Enter species: "),
                    "Species"
            );

            ArrayList<Owner> owners = manager.getAllOwners();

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

                if (manager.findOwnerById(ownerId) == null) {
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

            Pet pet = new Pet(
                    microchip,
                    name,
                    species,
                    ownerId,
                    expiryDate
            );

            manager.addPet(pet);

            System.out.println(
                    ConsoleColors.success("Pet registered successfully.")
            );

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    // Displays the owners that can be linked to a new pet.
    private void displayRegisteredOwners(ArrayList<Owner> owners) {
        System.out.println();
        System.out.println(
                ConsoleColors.heading("REGISTERED OWNERS")
        );
        displayDivider();

        for (Owner owner : owners) {
            System.out.println(
                    ConsoleColors.colour(owner.getId(), ConsoleColors.CREAM)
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

        ArrayList<Pet> pets = manager.getAllPets();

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

        Pet pet = manager.findPetByMicrochip(microchip);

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
        displayDetail("Owner ID", pet.getOwnerId());
        displayDetail(
                "Wellness expiry",
                pet.getWellnessPlanExpiryDate().toString()
        );
    }

    // Updates a pet's name, species and wellness plan expiry date.
    private void updatePet() {
        try {
            displaySectionTitle("Update Pet");

            String microchip = prompts.readInput(
                    ConsoleColors.prompt("Enter microchip number: ")
            );

            Pet pet = manager.findPetByMicrochip(microchip);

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

            String species = prompts.readInput(
                    ConsoleColors.prompt("Enter new species: ")
            );

            LocalDateTime expiryDate = prompts.readDate(
                    ConsoleColors.prompt(
                            "Enter new expiry date (yyyy-MM-ddTHH:mm): "
                    )
            );

            manager.updatePet(microchip, name, species, expiryDate);

            System.out.println(
                    ConsoleColors.success("Pet updated successfully.")
            );

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    // Deletes a pet after the user confirms the action.
    private void deletePet() {
        try {
            displaySectionTitle("Delete Pet");

            String microchip = prompts.readInput(
                    ConsoleColors.prompt("Enter microchip number: ")
            );

            Pet pet = manager.findPetByMicrochip(microchip);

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
                        ConsoleColors.warning("Deletion cancelled.")
                );
                return;
            }

            manager.deletePet(microchip);

            System.out.println(
                    ConsoleColors.success("Pet deleted successfully.")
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
