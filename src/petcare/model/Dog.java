package petcare.model;

import petcare.exception.InvalidInputException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a dog.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Dog extends Pet {

    private final String breedSize;

    public Dog(
            String microchipNumber,
            String name,
            String ownerId,
            LocalDateTime wellnessPlanExpiryDate,
            boolean active,
            String breedSize
    ) {
        super(microchipNumber, name, ownerId, wellnessPlanExpiryDate, active);
        if (!"Small".equals(breedSize) && !"Medium".equals(breedSize)
                && !"Large".equals(breedSize)) {
            throw new InvalidInputException(
                    "Breed size must be Small, Medium or Large.");
        }
        this.breedSize = breedSize;
    }

    public String getBreedSize() {
        return breedSize;
    }

    // Bigger dogs need more care.
    @Override
    public double getCareComplexityFactor() {
        return switch (breedSize) {
            case "Small" -> 1.0;
            case "Medium" -> 1.2;
            default -> 1.5;
        };
    }

    @Override
    public String getSpecies() {
        return "Dog";
    }

    @Override
    public String getTypeTag() {
        return "DOG";
    }

    @Override
    public List<String> getTypeDetails() {
        return List.of(breedSize);
    }
}
