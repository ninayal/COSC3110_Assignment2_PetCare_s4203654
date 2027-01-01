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
        this.microchipNumber =
                InputRules.requireMicrochip(microchipNumber);
        this.ownerId = InputRules.requireOwnerId(ownerId);
        this.active = active;

        setName(name);
        setWellnessPlanExpiryDate(wellnessPlanExpiryDate);
    }

    /** Returns how much care this pet needs. It never changes a fee. */
    public abstract double getCareComplexityFactor();

    /** Returns the species shown in records and searches. */
    public abstract String getSpecies();

    /** Returns the detail that only this type of pet has, for the screen. */
    public abstract String getTypeDescription();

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
        this.name = InputRules.requireText(name, "Pet name");
    }

    public void setWellnessPlanExpiryDate(LocalDateTime expiryDate) {
        if (expiryDate == null) {
            throw new InvalidInputException(
                    "Wellness plan expiry date cannot be empty.");
        }
        this.wellnessPlanExpiryDate = expiryDate;
    }

    // A visit is only covered before the wellness plan expires.
    public boolean isCoveredOn(LocalDateTime date) {
        return date.isBefore(wellnessPlanExpiryDate);
    }
}
