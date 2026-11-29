package petcare.model;

import java.time.LocalDateTime;

/**
 * Represents a pet registered with the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Pet {

    private final String microchipNumber;
    private final String ownerId;

    private String name;
    private String species;
    private LocalDateTime wellnessPlanExpiryDate;

    /**
     * Creates a pet after validating the supplied information.
     *
     * @param microchipNumber        unique 10-digit microchip number
     * @param name                   pet name
     * @param species                pet species
     * @param ownerId                registered owner identifier
     * @param wellnessPlanExpiryDate wellness plan expiry date
     */
    public Pet(String microchipNumber, String name, String species, String ownerId, LocalDateTime wellnessPlanExpiryDate) {

        validateMicrochipNumber(microchipNumber);
        validateOwnerId(ownerId);

        this.microchipNumber = microchipNumber;
        this.ownerId = ownerId;

        setName(name);
        setSpecies(species);
        setWellnessPlanExpiryDate(wellnessPlanExpiryDate);
    }

    // ==============================
    // GETTERS
    // ==============================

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

    // ==============================
    // SETTERS
    // ==============================

    /**
     * Updates the pet's name.
     *
     * @param name new pet name
     */
    public void setName(String name) {

        validateName(name);

        this.name = name.trim();
    }

    /**
     * Updates the pet's species.
     *
     * @param species new pet species
     */
    public void setSpecies(String species) {

        validateSpecies(species);

        this.species = species.trim();
    }

    /**
     * Updates the wellness plan expiry date.
     *
     * @param expiryDate new expiry date
     */
    public void setWellnessPlanExpiryDate(LocalDateTime expiryDate) {

        validateExpiryDate(expiryDate);

        this.wellnessPlanExpiryDate = expiryDate;
    }

    // ==============================
    // VALIDATION
    // ==============================

    /**
     * Validates the microchip number.
     * <p>
     * Required format: exactly 10 digits.
     *
     * @param microchipNumber microchip number
     */
    private void validateMicrochipNumber(String microchipNumber) {

        if (microchipNumber == null || !microchipNumber.matches("[0-9]{10}")) {

            throw new IllegalArgumentException("Microchip number must contain exactly 10 digits.");
        }
    }

    /**
     * Validates the owner ID.
     * <p>
     * Required format: o- followed by seven digits.
     *
     * @param ownerId owner identifier
     */
    private void validateOwnerId(String ownerId) {

        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {

            throw new IllegalArgumentException("Invalid owner ID.");
        }
    }

    /**
     * Validates the pet name.
     *
     * @param name pet name
     */
    private void validateName(String name) {

        if (name == null || name.trim().isEmpty()) {

            throw new IllegalArgumentException("Pet name cannot be empty.");
        }
    }

    /**
     * Validates the pet species.
     *
     * @param species pet species
     */
    private void validateSpecies(String species) {

        if (species == null || species.trim().isEmpty()) {

            throw new IllegalArgumentException("Species cannot be empty.");
        }
    }

    /**
     * Validates the wellness plan expiry date.
     *
     * @param expiryDate wellness plan expiry date
     */
    private void validateExpiryDate(LocalDateTime expiryDate) {

        if (expiryDate == null) {

            throw new IllegalArgumentException("Wellness plan expiry date cannot be null.");
        }
    }
}
