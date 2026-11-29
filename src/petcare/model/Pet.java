package petcare.model;
import java.time.LocalDateTime;
/**
 * Represents a pet registered with the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Pet {
    // Pet information
    private final String microchipNumber;
    private String name;
    private String species;

    // Links the pet to its owner
    private final String ownerId;

    // Stores the wellness plan expiry date
    private LocalDateTime wellnessPlanExpiryDate;

    /**
     * Creates a new pet with the given information.
     */
    public Pet(
            String microchipNumber,
            String name,
            String species,
            String ownerId,
            LocalDateTime wellnessPlanExpiryDate
    ) {
        // Validate microchip number
        if (microchipNumber == null || !microchipNumber.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Microchip number must contain exactly 10 digits."
            );
        }

        // Validate owner ID
        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        // Initialize final attributes
        this.microchipNumber = microchipNumber;
        this.ownerId = ownerId;

        // Validate and initialize other attributes
        setName(name);
        setSpecies(species);
        setWellnessPlanExpiryDate(wellnessPlanExpiryDate);
    }

    // getters
    public String getMicrochipNumber() {
        return microchipNumber;
    }

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public LocalDateTime getWellnessPlanExpiryDate() {
        return wellnessPlanExpiryDate;
    }

    // setters
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Pet name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setSpecies(String species) {
        if (species == null || species.trim().isEmpty()) {
            throw new IllegalArgumentException("Species cannot be empty.");
        }
        this.species = species.trim();
    }

    public void setWellnessPlanExpiryDate(LocalDateTime expiryDate) {
        if (expiryDate == null) {
            throw new IllegalArgumentException(
                    "Wellness plan expiry date cannot be null."
            );
        }
        this.wellnessPlanExpiryDate = expiryDate;
    }
}
