package petcare.persistence;

import petcare.model.Cat;
import petcare.model.Dog;
import petcare.model.ExoticPet;
import petcare.model.Owner;
import petcare.model.Pet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Handles reading and writing pet records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class PetFileHandler {

    private static final Path FILE_PATH = Path.of("data", "pets.txt");

    // Loads pet records from the text file.
    public ArrayList<Pet> loadPets(List<Owner> owners) throws IOException {
        if (owners == null) {
            throw new IllegalArgumentException("Owner list cannot be null.");
        }

        Set<String> validOwnerIds = new HashSet<>();

        for (Owner owner : owners) {
            if (owner == null) {
                throw new IllegalArgumentException(
                        "Owner list cannot contain null records."
                );
            }

            validOwnerIds.add(owner.getOwnerId());
        }

        ArrayList<Pet> pets = new ArrayList<>();
        Set<String> registeredMicrochips = new HashSet<>();

        if (!Files.exists(FILE_PATH)) {
            Files.createDirectories(FILE_PATH.getParent());
            Files.createFile(FILE_PATH);
            return pets;
        }

        List<String> lines = Files.readAllLines(
                FILE_PATH, StandardCharsets.UTF_8
        );

        int lineNumber = 0;

        for (String line : lines) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            try {
                Pet pet = parsePet(line, validOwnerIds);

                if (!registeredMicrochips.add(pet.getMicrochipNumber())) {
                    throw new IllegalArgumentException(
                            "Duplicate microchip number."
                    );
                }

                pets.add(pet);

            } catch (RuntimeException e) {
                System.out.println(
                        "Invalid pet at line " + lineNumber
                                + ": " + e.getMessage()
                );
            }
        }

        return pets;
    }

    // Factory method: the type tag decides which subclass is created.
    // Format: TYPE|microchip|name|ownerId|expiry|active|type details
    private Pet parsePet(String line, Set<String> validOwnerIds) {
        String[] data = line.split("\\|", -1);

        if (data.length < 7) {
            throw new IllegalArgumentException("Invalid pet data format.");
        }

        String type = data[0];
        String microchipNumber = data[1];
        String name = data[2];
        String ownerId = data[3];

        if (!validOwnerIds.contains(ownerId)) {
            throw new IllegalArgumentException("Owner does not exist.");
        }

        LocalDateTime expiryDate = LocalDateTime.parse(data[4]);
        boolean active = parseBoolean(data[5]);
        int expectedLength = "EXOTIC".equals(type) ? 8 : 7;

        if (data.length != expectedLength) {
            throw new IllegalArgumentException("Invalid pet data format.");
        }

        return switch (type) {
            case "DOG" -> new Dog(microchipNumber, name, ownerId,
                    expiryDate, active, data[6]);
            case "CAT" -> new Cat(microchipNumber, name, ownerId,
                    expiryDate, active, parseBoolean(data[6]));
            case "EXOTIC" -> new ExoticPet(microchipNumber, name, ownerId,
                    expiryDate, active, data[6], parseBoolean(data[7]));
            default -> throw new IllegalArgumentException(
                    "Unknown pet type: " + type);
        };
    }

    // Only accepts true or false.
    private boolean parseBoolean(String value) {
        if (!"true".equals(value) && !"false".equals(value)) {
            throw new IllegalArgumentException("Expected true or false.");
        }
        return Boolean.parseBoolean(value);
    }

    // Saves all pets to the text file.
    public void savePets(List<Pet> pets) throws IOException {
        if (pets == null) {
            throw new IllegalArgumentException("Pet list cannot be null.");
        }

        ArrayList<String> lines = new ArrayList<>();
        Set<String> registeredMicrochips = new HashSet<>();

        for (Pet pet : pets) {
            if (pet == null) {
                throw new IllegalArgumentException("Pet cannot be null.");
            }

            String microchipNumber = pet.getMicrochipNumber();

            if (!registeredMicrochips.add(microchipNumber)) {
                throw new IllegalArgumentException(
                        "Duplicate microchip number: " + microchipNumber
                );
            }

            String line = String.join("|",
                    pet.getTypeTag(),
                    microchipNumber,
                    pet.getName(),
                    pet.getOwnerId(),
                    pet.getWellnessPlanExpiryDate().toString(),
                    String.valueOf(pet.isActive()),
                    String.join("|", pet.getTypeDetails()));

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
