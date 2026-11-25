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
    // Setters
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || !phoneNumber.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits."
            );
        }
        this.phoneNumber = phoneNumber;
    }
}
