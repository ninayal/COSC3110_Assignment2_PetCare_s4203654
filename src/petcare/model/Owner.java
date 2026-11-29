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

    public Owner(String id, String fullName, String phoneNumber) {
        // Validate owner ID format
        if (id == null || !id.matches("o-[0-9]{7}")) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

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

    // Setters with validation
    public void setFullName(String fullName) {

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Full name cannot be empty."
            );
        }

        if (fullName.trim().length() > 50) {
            throw new IllegalArgumentException(
                    "Full name cannot exceed 50 characters."
            );
        }

        this.fullName = fullName.trim();
    }

    public void setPhoneNumber(String phoneNumber) {

        if (phoneNumber == null ||
                !phoneNumber.matches("[0-9]{10}")) {

            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits."
            );
        }

        this.phoneNumber = phoneNumber;
    }
}
