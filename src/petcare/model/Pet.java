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

        validateTextField(name, "Pet name");

        this.name = name.trim();
    }

    /**
     * Updates the pet's species.
     *
     * @param species new pet species
     */
    public void setSpecies(String species) {

        validateTextField(species, "Species");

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
    // PRIVATE VALIDATION
    // ==============================

    /**
     * Validates the microchip number.
     * <p>
     * Required format: exactly 10 digits.
     *
     * @param microchipNumber microchip number
     */
    private static void validateMicrochipNumber(String microchipNumber) {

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
    private static void validateOwnerId(String ownerId) {

        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {

            throw new IllegalArgumentException("Invalid owner ID.");
        }
    }

    /**
     * Validates text fields before storing them.
     * <p>
     * Prevents empty values and characters that could
     * corrupt the pipe-delimited persistence format.
     *
     * @param value     text to validate
     * @param fieldName name of the field
     */
    private static void validateTextField(String value, String fieldName) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }

        if (value.contains("|") || value.contains("\n") || value.contains("\r")) {

            throw new IllegalArgumentException(fieldName + " contains invalid characters.");
        }
    }

    /**
     * Validates the wellness plan expiry date.
     * <p>
     * Past dates are permitted because expired wellness
     * plans must remain available for clinic alerts.
     *
     * @param expiryDate wellness plan expiry date
     */
    private static void validateExpiryDate(LocalDateTime expiryDate) {

        if (expiryDate == null) {

            throw new IllegalArgumentException("Wellness plan expiry date cannot be null.");
        }
    }
}
