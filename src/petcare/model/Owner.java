package petcare.model;

import petcare.exception.EntityConstraintException;

import java.util.ArrayList;
import java.util.List;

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

    @Override
    public List<String> getOwnerFileFields() {
        return List.of(ownerId, phoneNumber);
    }

    @Override
    public String getAuditTarget() {
        return ownerId;
    }

    @Override
    public void checkCanDeactivate(ClinicRecords records) {
        if (records.hasActivePets(ownerId)) {
            throw new EntityConstraintException(
                    "Cannot delete an owner who has active pets.");
        }
    }

    // An owner can only read appointments booked under their own ID.
    @Override
    public boolean canView(Appointment appointment) {
        return ownerId.equals(appointment.getOwnerId());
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
