package petcare.app;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.persistence.OwnerFileHandler;
import petcare.persistence.PetFileHandler;
import java.io.IOException;
import java.util.ArrayList;
/**
 * Tests pet file operations.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class PetFileHandlerTest {
    public static void main(String[] args) {
        OwnerFileHandler ownerHandler = new OwnerFileHandler();
        PetFileHandler petHandler = new PetFileHandler();

        try {
            // Load owners first
            ArrayList<Owner> owners = ownerHandler.loadOwners();

            // Load pets
            System.out.println("===== LOAD PETS =====");
            ArrayList<Pet> pets = petHandler.loadPets(owners);

            System.out.println("Total pets: " + pets.size());

            for (Pet pet : pets) {
                System.out.println(
                        pet.getMicrochipNumber() + " | "
                                + pet.getName() + " | "
                                + pet.getSpecies() + " | "
                                + pet.getOwnerId() + " | "
                                + pet.getWellnessPlanExpiryDate()
                );
            }

            // Save pets
            System.out.println("\n===== SAVE PETS =====");
            petHandler.savePets(pets);
            System.out.println("Pets saved successfully.");

            // Load saved data again
            System.out.println("\n===== VERIFY SAVED DATA =====");
            ArrayList<Pet> savedPets = petHandler.loadPets(owners);

            if (savedPets.size() == pets.size()) {
                System.out.println("PASSED: Pet data saved correctly.");
            } else {
                System.out.println("FAILED: Pet data count does not match.");
            }

            System.out.println("Total saved pets: " + savedPets.size());

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}
