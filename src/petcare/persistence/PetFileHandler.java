package petcare.persistence;

import petcare.model.BreedSize;
import petcare.model.Cat;
import petcare.model.Dog;
import petcare.model.ExoticPet;
import petcare.model.Owner;
import petcare.model.Pet;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Handles reading and writing pet records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class PetFileHandler {

    private final TextDataFile file;

    public PetFileHandler(Consumer<String> warnings) {
        this.file = new TextDataFile("pets.txt", warnings);
    }

    // Loads pet records from the text file.
    public ArrayList<Pet> loadPets(List<Owner> owners) throws IOException {
        Set<String> validOwnerIds = owners.stream()
                .map(Owner::getOwnerId)
                .collect(Collectors.toSet());
        ArrayList<Pet> pets = new ArrayList<>();
        Set<String> registeredMicrochips = new HashSet<>();
        int lineNumber = 0;

        for (String line : file.readLines()) {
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
                file.reject(line, "Invalid pet at line " + lineNumber
                        + ": " + e.getMessage());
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
                    expiryDate, active, BreedSize.fromLabel(data[6]));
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
        file.writeLines(pets.stream().map(this::toLine).toList());
    }

    private String toLine(Pet pet) {
        return String.join("|",
                pet.getTypeTag(),
                pet.getMicrochipNumber(),
                pet.getName(),
                pet.getOwnerId(),
                pet.getWellnessPlanExpiryDate().toString(),
                String.valueOf(pet.isActive()),
                String.join("|", pet.getTypeDetails()));
    }
}
