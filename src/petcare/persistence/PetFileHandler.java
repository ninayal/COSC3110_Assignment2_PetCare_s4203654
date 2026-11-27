package petcare.persistence;
import petcare.model.Owner;
import petcare.model.Pet;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 * Handles reading and writing pet records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class PetFileHandler {
    private static final Path FILE_PATH = Path.of("data", "pets.txt");

    // Load pets from the file
    public ArrayList<Pet> loadPets(List<Owner> owners) throws IOException {
        if (owners == null) {
            throw new IllegalArgumentException("Owner list cannot be null.");
        }

        ArrayList<Pet> pets = new ArrayList<>();

        if (!Files.exists(FILE_PATH)) {
            Files.createDirectories(FILE_PATH.getParent());
            Files.createFile(FILE_PATH);
            return pets;
        }

        List<String> lines = Files.readAllLines(FILE_PATH, StandardCharsets.UTF_8);
        int lineNumber = 0;

        for (String line : lines) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] data = line.split("\\|", -1);

            if (data.length != 5) {
                System.out.println("Invalid pet data at line " + lineNumber);
                continue;
            }

            try {
                String microchipNumber = data[0].trim();
                String ownerId = data[3].trim();

                // Check whether the owner exists
                boolean ownerExists = false;

                for (Owner owner : owners) {
                    if (owner.getId().equals(ownerId)) {
                        ownerExists = true;
                        break;
                    }
                }

                if (!ownerExists) {
                    System.out.println("Owner not found at line " + lineNumber);
                    continue;
                }

                // Check duplicate microchip numbers
                boolean duplicate = false;

                for (Pet existing : pets) {
                    if (existing.getMicrochipNumber().equals(microchipNumber)) {
                        duplicate = true;
                        break;
                    }
                }

                if (duplicate) {
                    System.out.println("Duplicate microchip at line " + lineNumber);
                    continue;
                }

                Pet pet = new Pet(
                        microchipNumber,
                        data[1].trim(),
                        data[2].trim(),
                        ownerId,
                        LocalDateTime.parse(data[4].trim())
                );

                pets.add(pet);

            } catch (RuntimeException e) {
                System.out.println("Invalid pet at line " + lineNumber + ": " + e.getMessage());
            }
        }

        return pets;
    }

    // Save pets to the file
    public void savePets(List<Pet> pets) throws IOException {
        if (pets == null) {
            throw new IllegalArgumentException("Pet list cannot be null.");
        }

        ArrayList<String> lines = new ArrayList<>();

        for (Pet pet : pets) {
            if (pet == null) {
                throw new IllegalArgumentException("Pet cannot be null.");
            }

            String line = pet.getMicrochipNumber() + "|"
                    + pet.getName() + "|"
                    + pet.getSpecies() + "|"
                    + pet.getOwnerId() + "|"
                    + pet.getWellnessPlanExpiryDate();

            lines.add(line);
        }

        Files.createDirectories(FILE_PATH.getParent());

        Files.write(
                FILE_PATH,
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }
}
