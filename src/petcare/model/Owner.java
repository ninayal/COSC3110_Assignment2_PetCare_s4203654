package petcare.model;

/**
 * Represents an owner registered with the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Owner {

    private final String id;
    private String fullName;
    private String phoneNumber;

    // Creates an owner after checking the supplied information.
    public Owner(String id, String fullName, String phoneNumber) {
        validateId(id);

        this.id = id;
        setFullName(fullName);
        setPhoneNumber(phoneNumber);
    }

    // Getters

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Setters

    // Updates the owner's full name.
    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }

        String normalizedName = fullName.trim();

        validateTextField(normalizedName, "Full name");

        this.fullName = normalizedName;
    }

    // Updates the owner's phone number.
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits."
            );
        }

        String normalizedPhone = phoneNumber.trim();

        if (!normalizedPhone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits."
            );
        }

        this.phoneNumber = normalizedPhone;
    }

    // Private validation methods

    // Checks that the owner ID uses the required format.
    private static void validateId(String id) {
        if (id == null || !id.matches("o-[0-9]{7}")) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }
    }

    // Checks that text fields do not break the file format.
    private static void validateTextField(String value, String fieldName) {
        if (value.contains("|")
                || value.contains("\n")
                || value.contains("\r")) {
            throw new IllegalArgumentException(
                    fieldName + " contains invalid characters."
            );
        }
    }
}
