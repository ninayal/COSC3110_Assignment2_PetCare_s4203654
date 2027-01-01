package petcare.model;

import petcare.exception.InvalidInputException;

/**
 * The size of a dog's breed. Bigger dogs need more care.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public enum BreedSize {
    SMALL("Small", 1.0),
    MEDIUM("Medium", 1.2),
    LARGE("Large", 1.5);

    private final String label;
    private final double careFactor;

    BreedSize(String label, double careFactor) {
        this.label = label;
        this.careFactor = careFactor;
    }

    public double getCareFactor() {
        return careFactor;
    }

    // The label is the text saved in pets.txt.
    public static BreedSize fromLabel(String text) {
        for (BreedSize size : values()) {
            if (size.label.equals(text)) {
                return size;
            }
        }
        throw new InvalidInputException(
                "Breed size must be Small, Medium or Large.");
    }

    @Override
    public String toString() {
        return label;
    }
}
