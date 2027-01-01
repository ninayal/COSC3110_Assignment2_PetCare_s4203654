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
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Reads and writes pets.txt. The first field chooses the subclass.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class PetFileHandler extends RecordFileHandler<Pet> {

    private Set<String> validOwnerIds = Set.of();

    public PetFileHandler(Consumer<String> warnings) {
        super("pets.txt", "pet", warnings);
    }

    public ArrayList<Pet> loadPets(List<Owner> owners) throws IOException {
        validOwnerIds = owners.stream()
                .map(Owner::getOwnerId)
                .collect(Collectors.toSet());
        return loadRecords();
    }

    public void savePets(List<Pet> pets) throws IOException {
        saveRecords(pets);
    }

    // Format: TYPE|microchip|name|ownerId|expiry|active|type details
    @Override
    Pet parse(String line) {
        String[] data = line.split("\\|", -1);

        if (data.length < 7) {
            throw new IllegalArgumentException("Invalid pet data format.");
        }
        if (!validOwnerIds.contains(data[3])) {
            throw new IllegalArgumentException("Owner does not exist.");
        }

        LocalDateTime expiryDate = LocalDateTime.parse(data[4]);
        boolean active = parseBoolean(data[5]);
        int expectedLength = "EXOTIC".equals(data[0]) ? 8 : 7;

        if (data.length != expectedLength) {
            throw new IllegalArgumentException("Invalid pet data format.");
        }
        return createPet(data, expiryDate, active);
    }

    // Factory method: the type tag decides which subclass is created.
    private Pet createPet(
            String[] data, LocalDateTime expiryDate, boolean active) {
        String microchip = data[1];
        String name = data[2];
        String ownerId = data[3];

        return switch (data[0]) {
            case "DOG" -> new Dog(microchip, name, ownerId,
                    expiryDate, active, BreedSize.fromLabel(data[6]));
            case "CAT" -> new Cat(microchip, name, ownerId,
                    expiryDate, active, parseBoolean(data[6]));
            case "EXOTIC" -> new ExoticPet(microchip, name, ownerId,
                    expiryDate, active, data[6], parseBoolean(data[7]));
            default -> throw new IllegalArgumentException(
                    "Unknown pet type: " + data[0]);
        };
    }

    // Only accepts true or false.
    private boolean parseBoolean(String value) {
        if (!"true".equals(value) && !"false".equals(value)) {
            throw new IllegalArgumentException("Expected true or false.");
        }
        return Boolean.parseBoolean(value);
    }

    @Override
    String toLine(Pet pet) {
        return String.join("|",
                pet.getTypeTag(),
                pet.getMicrochipNumber(),
                pet.getName(),
                pet.getOwnerId(),
                pet.getWellnessPlanExpiryDate().toString(),
                String.valueOf(pet.isActive()),
                String.join("|", pet.getTypeDetails()));
    }

    @Override
    String keyOf(Pet pet) {
        return pet.getMicrochipNumber();
    }

    @Override
    String duplicateMessage() {
        return "Duplicate microchip number.";
    }
}
