package petcare.service;

import petcare.model.Appointment;
import petcare.model.Pet;
import petcare.model.User;
import petcare.model.Veterinarian;

import java.util.List;
import java.util.function.Consumer;

/**
 * Business rules an appointment read from the data file must follow.
 * An IllegalArgumentException means the line cannot be used.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentLoadRules implements Consumer<Appointment> {

    private final List<User> users;
    private final List<Pet> pets;
    private final PricingService pricing;

    public AppointmentLoadRules(
            List<User> users, List<Pet> pets, PricingService pricing) {
        this.users = users;
        this.pets = pets;
        this.pricing = pricing;
    }

    @Override
    public void accept(Appointment appointment) {
        requireOwnersPet(appointment);
        requireVeterinarian(appointment);

        if (!pricing.isValidFee(
                appointment.getFee(), appointment.getBaseFee(),
                appointment.getPriority(), appointment.isDischarged())) {
            throw new IllegalArgumentException(
                    "Saved fee does not match the pricing rules.");
        }
    }

    // Past visits are kept even if the wellness plan date changed later.
    private void requireOwnersPet(Appointment appointment) {
        Pet pet = pets.stream()
                .filter(item -> item.getMicrochipNumber()
                        .equals(appointment.getMicrochipNumber()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Appointment references a non-existent pet."));

        if (!pet.getOwnerId().equals(appointment.getOwnerId())) {
            throw new IllegalArgumentException(
                    "Pet does not belong to the specified owner.");
        }
        if (!appointment.isDischarged()
                && !pet.isCoveredOn(appointment.getAppointmentDate())) {
            throw new IllegalArgumentException(
                    "Appointment must be before the wellness plan "
                            + "expiry date.");
        }
    }

    // An open appointment also needs a veterinarian who still works here.
    private void requireVeterinarian(Appointment appointment) {
        boolean found = users.stream().anyMatch(user ->
                user instanceof Veterinarian vet
                        && vet.getStaffId()
                        .equals(appointment.getAssignedVetId())
                        && (vet.isActive() || appointment.isDischarged()));

        if (!found) {
            throw new IllegalArgumentException(
                    "Appointment references a veterinarian "
                            + "who does not exist or is inactive.");
        }
    }
}
