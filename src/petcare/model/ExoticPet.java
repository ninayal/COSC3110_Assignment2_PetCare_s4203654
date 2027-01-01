package petcare.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a rabbit, bird, reptile or other exotic pet.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ExoticPet extends Pet {

    private final String speciesType;
    private final boolean requiresSpecialist;

    public ExoticPet(
            String microchipNumber,
            String name,
            String ownerId,
            LocalDateTime wellnessPlanExpiryDate,
            boolean active,
            String speciesType,
            boolean requiresSpecialist
    ) {
        super(microchipNumber, name, ownerId, wellnessPlanExpiryDate, active);
        this.speciesType =
                InputRules.requireText(speciesType, "Species type");
        this.requiresSpecialist = requiresSpecialist;
    }

    @Override
    public String getTypeDescription() {
        return "Needs a specialist: " + (requiresSpecialist ? "Yes" : "No");
    }

    // Pets that need a specialist are the most complex.
    @Override
    public double getCareComplexityFactor() {
        return requiresSpecialist ? 2.0 : 1.4;
    }

    @Override
    public String getSpecies() {
        return speciesType;
    }

    @Override
    public String getTypeTag() {
        return "EXOTIC";
    }

    @Override
    public List<String> getTypeDetails() {
        return List.of(speciesType, String.valueOf(requiresSpecialist));
    }
}
