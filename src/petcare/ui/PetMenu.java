package petcare.ui;

/**
 * Coordinates the pet console workflows.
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

public class PetMenu {
    private final ClinicManager manager;
    private final ConsolePrompts prompts;

    public PetMenu(ClinicManager manager, Scanner scanner) {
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
            System.out.println("          PET RECORDS");
            System.out.println("================================");
            System.out.println("1. Register Pet");
            System.out.println("2. View All Pets");
            System.out.println("3. Search Pet");
            System.out.println("4. Update Pet");
            System.out.println("5. Delete Pet");
            System.out.println("6. Back to Main Menu");
            System.out.println("================================");

            String choice = prompts.readInput("Enter your choice: ");

            switch (choice) {

                case "1":
                    addPet();
                    break;

                case "2":
                    viewAllPets();
                    break;

                case "3":
                    searchPet();
                    break;

                case "4":
                    updatePet();
                    break;

                case "5":
                    deletePet();
                    break;

                case "6":
                    running = false;
                    break;

                default:
                    prompts.displayInvalidChoice();
            }
        }
    }

    private void addPet() {

        try {
            System.out.println("\n--- Register Pet ---");

            String microchip;
            while (true) {
                microchip = prompts.readInput("Enter microchip number: ");

                if (!microchip.matches("[0-9]{10}")) {
                    System.out.println("Error: Microchip number must contain exactly 10 digits.");
                    continue;
                }

                if (manager.findPetByMicrochip(microchip) != null) {
                    System.out.println("Error: Microchip number already exists.");
                    continue;
                }
                break;
            }

            String name = prompts.readNonBlankText("Enter pet name: ", "Pet name");
            String species = prompts.readNonBlankText("Enter species: ", "Species");

            ArrayList<Owner> owners = manager.getAllOwners();

            if (owners.isEmpty()) {
                System.out.println("No owners registered. Please add an owner first.");
                return;
            }

            System.out.println("\nRegistered owners:");
            for (Owner owner : owners) {
                System.out.println(owner.getId() + " | " + owner.getFullName());
            }

            String ownerId;
            while (true) {
                ownerId = prompts.readInput("Enter owner ID: ");

                if (!ownerId.matches("o-[0-9]{7}")) {
                    System.out.println("Error: Invalid owner ID. Use o- followed by 7 digits.");
                    continue;
                }

                if (manager.findOwnerById(ownerId) == null) {
                    System.out.println("Error: Owner does not exist.");
                    continue;
                }
                break;
            }

            LocalDateTime expiryDate = prompts.readDateWithRetry("Enter wellness plan expiry date (yyyy-MM-ddTHH:mm): ");

            Pet pet = new Pet(microchip, name, species, ownerId, expiryDate);
            manager.addPet(pet);

            System.out.println("Pet registered successfully.");

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    private void viewAllPets() {

        System.out.println("\n--- Pet Records ---");

        ArrayList<Pet> pets = manager.getAllPets();

        if (pets.isEmpty()) {
            System.out.println("No pets found.");
            return;
        }

        for (Pet pet : pets) {

            System.out.println("--------------------------------");
            System.out.println("Microchip: " + pet.getMicrochipNumber());
            System.out.println("Name: " + pet.getName());
            System.out.println("Species: " + pet.getSpecies());
            System.out.println("Owner ID: " + pet.getOwnerId());
            System.out.println("Wellness expiry: " + pet.getWellnessPlanExpiryDate());
        }

        System.out.println("--------------------------------");
        System.out.println("Total pets: " + pets.size());
    }

    private void searchPet() {

        System.out.println("\n--- Search Pet ---");

        String microchip = prompts.readInput("Enter microchip number: ");

        if (!microchip.matches("[0-9]{10}")) {
            System.out.println("Invalid microchip number format. Enter exactly 10 digits.");
            return;
        }

        Pet pet = manager.findPetByMicrochip(microchip);

        if (pet == null) {
            System.out.println("Pet not found.");
            return;
        }

        displayPetDetails(pet);
    }

    private void displayPetDetails(Pet pet) {

        System.out.println("Pet found:");
        System.out.println("Microchip: " + pet.getMicrochipNumber());
        System.out.println("Name: " + pet.getName());
        System.out.println("Species: " + pet.getSpecies());
        System.out.println("Owner ID: " + pet.getOwnerId());
        System.out.println("Wellness expiry: " + pet.getWellnessPlanExpiryDate());
    }

    private void updatePet() {

        try {
            System.out.println("\n--- Update Pet ---");

            String microchip = prompts.readInput("Enter microchip number: ");

            Pet pet = manager.findPetByMicrochip(microchip);

            if (pet == null) {
                System.out.println("Pet not found.");
                return;
            }

            System.out.println("Current name: " + pet.getName());
            System.out.println("Current species: " + pet.getSpecies());
            System.out.println("Current expiry: " + pet.getWellnessPlanExpiryDate());

            String name = prompts.readInput("Enter new name: ");
            String species = prompts.readInput("Enter new species: ");

            LocalDateTime expiryDate = prompts.readDate("Enter new expiry date (yyyy-MM-ddTHH:mm): ");

            manager.updatePet(microchip, name, species, expiryDate);

            System.out.println("Pet updated successfully.");

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }

    private void deletePet() {

        try {
            System.out.println("\n--- Delete Pet ---");

            String microchip = prompts.readInput("Enter microchip number: ");

            Pet pet = manager.findPetByMicrochip(microchip);

            if (pet == null) {
                System.out.println("Pet not found.");
                return;
            }

            System.out.println("Pet: " + pet.getName());

            if (!prompts.confirmDeletion()) {
                System.out.println("Deletion cancelled.");
                return;
            }

            manager.deletePet(microchip);

            System.out.println("Pet deleted successfully.");

        } catch (IllegalArgumentException e) {
            prompts.displayError(e);
        }
    }
}
