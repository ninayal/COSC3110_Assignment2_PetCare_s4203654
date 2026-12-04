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

    // Creates a pet after checking the supplied information.
    public Pet(
            String microchipNumber,
            String name,
            String species,
            String ownerId,
            LocalDateTime wellnessPlanExpiryDate
    ) {
        validateMicrochipNumber(microchipNumber);
        validateOwnerId(ownerId);

        this.microchipNumber = microchipNumber;
        this.ownerId = ownerId;

        setName(name);
        setSpecies(species);
        setWellnessPlanExpiryDate(wellnessPlanExpiryDate);
    }

    // Getters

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

    // Setters

    // Updates the pet's name.
    public void setName(String name) {
        validateTextField(name, "Pet name");
        this.name = name.trim();
    }

    // Updates the pet's species.
    public void setSpecies(String species) {
        validateTextField(species, "Species");
        this.species = species.trim();
    }

    // Updates the wellness plan expiry date.
    public void setWellnessPlanExpiryDate(LocalDateTime expiryDate) {
        validateExpiryDate(expiryDate);
        this.wellnessPlanExpiryDate = expiryDate;
    }

    // Private validation methods

    // Checks that the microchip number contains exactly 10 digits.
    private static void validateMicrochipNumber(String microchipNumber) {
        if (microchipNumber == null
                || !microchipNumber.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Microchip number must contain exactly 10 digits."
            );
        }
    }

    // Checks that the owner ID uses the required format.
    private static void validateOwnerId(String ownerId) {
        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }
    }

    // Checks that text fields are not empty or invalid for file storage.
    private static void validateTextField(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty."
            );
        }

        if (value.contains("|")
                || value.contains("\n")
                || value.contains("\r")) {
            throw new IllegalArgumentException(
                    fieldName + " contains invalid characters."
            );
        }
    }

    // Checks that the wellness plan expiry date is provided.
    private static void validateExpiryDate(LocalDateTime expiryDate) {
        if (expiryDate == null) {
            throw new IllegalArgumentException(
                    "Wellness plan expiry date cannot be null."
            );
        }
    }
}
