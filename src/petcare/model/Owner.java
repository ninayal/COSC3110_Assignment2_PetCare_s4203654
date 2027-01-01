package petcare.model;

import java.util.ArrayList;

/**
 * Represents a pet owner registered with the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Owner extends User {

    private final String ownerId;
    private final ArrayList<Pet> pets;
    private String phoneNumber;
    private double totalDischargedSpending;

    // Creates an owner after checking the supplied information.
    public Owner(
            String userId,
            String username,
            String password,
            String fullName,
            String email,
            UserStatus status,
            String ownerId,
            String phoneNumber
    ) {
        super(userId, username, password, fullName, email, Role.OWNER, status);
        this.ownerId = InputRules.requireOwnerId(ownerId);
        setPhoneNumber(phoneNumber);
        this.pets = new ArrayList<>();
    }

    @Override
    public void displayDashboard() {
        System.out.println("  PetCare > PET OWNER PORTAL");
        System.out.println("  Welcome, " + getFullName()
                + " - read only view of your own records");
    }

    @Override
    public String getRoleId() {
        return ownerId;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = InputRules.requirePhone(
                phoneNumber == null ? null : phoneNumber.trim());
    }

    // Returns a copy so the list cannot be changed from outside.
    public ArrayList<Pet> getPets() {
        return new ArrayList<>(pets);
    }

    public void addPet(Pet pet) {
        pets.add(pet);
    }

    public double getTotalDischargedSpending() {
        return totalDischargedSpending;
    }

    // Spending is worked out from appointments, so it is never saved to a file.
    public void addDischargedSpending(double fee) {
        totalDischargedSpending += fee;
    }
}
