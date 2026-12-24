package petcare.model;

import petcare.exception.InvalidInputException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Base class for every pet registered with the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public abstract class Pet {

    private final String microchipNumber;
    private final String ownerId;

    private String name;
    private LocalDateTime wellnessPlanExpiryDate;
    private boolean active;

    protected Pet(
            String microchipNumber,
            String name,
            String ownerId,
            LocalDateTime wellnessPlanExpiryDate,
            boolean active
    ) {
        if (microchipNumber == null
                || !microchipNumber.matches("[0-9]{10}")) {
            throw new InvalidInputException(
                    "Microchip number must contain exactly 10 digits.");
        }
        if (ownerId == null || !ownerId.matches("o-[0-9]{7}")) {
            throw new InvalidInputException("Invalid owner ID.");
        }

        this.microchipNumber = microchipNumber;
        this.ownerId = ownerId;
        this.active = active;

        setName(name);
        setWellnessPlanExpiryDate(wellnessPlanExpiryDate);
    }

    /** Returns how much care this pet needs. It never changes a fee. */
    public abstract double getCareComplexityFactor();

    /** Returns the species shown in records and searches. */
    public abstract String getSpecies();

    /** Returns the type tag used in pets.txt. */
    public abstract String getTypeTag();

    /** Returns the values that only this type of pet has. */
    public abstract List<String> getTypeDetails();

    public String getMicrochipNumber() {
        return microchipNumber;
    }

    public String getName() {
        return name;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public LocalDateTime getWellnessPlanExpiryDate() {
        return wellnessPlanExpiryDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setName(String name) {
        this.name = requireText(name, "Pet name");
    }

    public void setWellnessPlanExpiryDate(LocalDateTime expiryDate) {
        if (expiryDate == null) {
            throw new InvalidInputException(
                    "Wellness plan expiry date cannot be empty.");
        }
        this.wellnessPlanExpiryDate = expiryDate;
    }

    // Checks that text fields are not empty and will not break the file.
    protected static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
        if (value.contains("|") || value.contains(";")
                || value.contains("\n") || value.contains("\r")) {
            throw new InvalidInputException(
                    fieldName + " cannot contain | ; or line breaks.");
        }
        return value.trim();
    }
}
