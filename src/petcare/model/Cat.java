package petcare.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a cat.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Cat extends Pet {

    private final boolean indoorOnly;

    public Cat(
            String microchipNumber,
            String name,
            String ownerId,
            LocalDateTime wellnessPlanExpiryDate,
            boolean active,
            boolean indoorOnly
    ) {
        super(microchipNumber, name, ownerId, wellnessPlanExpiryDate, active);
        this.indoorOnly = indoorOnly;
    }

    @Override
    public String getTypeDescription() {
        return "Indoor only: " + (indoorOnly ? "Yes" : "No");
    }

    // Cats that go outside have a higher risk.
    @Override
    public double getCareComplexityFactor() {
        return indoorOnly ? 1.1 : 1.3;
    }

    @Override
    public String getSpecies() {
        return "Cat";
    }

    @Override
    public String getTypeTag() {
        return "CAT";
    }

    @Override
    public List<String> getTypeDetails() {
        return List.of(String.valueOf(indoorOnly));
    }
}
