package petcare.ui;

import petcare.model.Pet;
import java.util.List;

/**
 * How pets look on screen. Care complexity differs by subclass.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class PetView {

    private PetView() {
    }

    static void card(Pet pet) {
        ConsoleDisplay.divider();
        ConsoleDisplay.detail("Name", pet.getName());
        ConsoleDisplay.detail("Species", pet.getSpecies());
        ConsoleDisplay.detail("Microchip", pet.getMicrochipNumber());
        ConsoleDisplay.detail("Details", pet.getTypeDescription());
        ConsoleDisplay.detail(
                "Care complexity", pet.getCareComplexityFactor());
        ConsoleDisplay.detail("Owner ID", pet.getOwnerId());
        ConsoleDisplay.detail("Wellness expiry",
                ConsoleDisplay.dateTime(pet.getWellnessPlanExpiryDate()));
        ConsoleDisplay.divider();
    }

    static void table(List<Pet> pets) {
        ConsoleTable table = new ConsoleTable("Microchip", "Name",
                "Species", "Details", "Care", "Owner", "Wellness expiry");

        for (Pet pet : pets) {
            table.row(pet.getMicrochipNumber(), pet.getName(),
                    pet.getSpecies(), pet.getTypeDescription(),
                    pet.getCareComplexityFactor(), pet.getOwnerId(),
                    ConsoleDisplay.dateTime(pet.getWellnessPlanExpiryDate()));
        }
        table.print();
    }
}
