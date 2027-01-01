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

    private final BreedSize breedSize;

    public Dog(
            String microchipNumber,
            String name,
            String ownerId,
            LocalDateTime wellnessPlanExpiryDate,
            boolean active,
            BreedSize breedSize
    ) {
        super(microchipNumber, name, ownerId, wellnessPlanExpiryDate, active);
        if (breedSize == null) {
            throw new InvalidInputException("Breed size cannot be empty.");
        }
        this.breedSize = breedSize;
    }

    @Override
    public String getTypeDescription() {
        return "Breed size: " + breedSize;
    }

    // Bigger dogs need more care.
    @Override
    public double getCareComplexityFactor() {
        return breedSize.getCareFactor();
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
        return List.of(breedSize.toString());
    }
}
