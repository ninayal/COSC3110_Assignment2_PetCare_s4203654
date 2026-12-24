package petcare.ui;

import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Role;
import petcare.service.AppointmentService;
import petcare.service.AuthService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import java.util.List;
import java.util.Scanner;

/**
 * The read only menu for pet owners.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class OwnerPortalMenu {

    private final AuthService auth;
    private final OwnerService ownerService;
    private final PetService petService;
    private final AppointmentService appointmentService;
    private final ConsolePrompts prompts;

    OwnerPortalMenu(
            AuthService auth,
            OwnerService ownerService,
            PetService petService,
            AppointmentService appointmentService,
            Scanner scanner
    ) {
        this.auth = auth;
        this.ownerService = ownerService;
        this.petService = petService;
        this.appointmentService = appointmentService;
        this.prompts = new ConsolePrompts(scanner);
    }

    void show() {
        new ActionMenu(auth, prompts,
                auth.getCurrentUser()::displayDashboard, "Log Out")
                .add("My Profile and Spending", this::viewProfile, Role.OWNER)
                .add("My Pets", this::viewPets, Role.OWNER)
                .add("My Appointment History", this::viewHistory, Role.OWNER)
                .add("View Appointment by ID", this::viewAppointment,
                        Role.OWNER)
                .show();
    }

    private void viewProfile() {
        Owner owner = ownerService.getOwnProfile();

        detail("Owner ID", owner.getOwnerId());
        detail("Full name", owner.getFullName());
        detail("Phone number", owner.getPhoneNumber());
        detail("Email", owner.getEmail());
        detail("Loyalty tier", ownerService.getLoyaltyTier(owner).name());
        detail("Total discharged spending (VND)",
                String.format("%.2f", owner.getTotalDischargedSpending()));
    }

    private void viewPets() {
        List<Pet> pets = petService.getOwnPets();

        if (pets.isEmpty()) {
            System.out.println(ConsoleColors.warning("No pets found."));
            return;
        }

        for (Pet pet : pets) {
            System.out.println();
            detail("Microchip", pet.getMicrochipNumber());
            detail("Name", pet.getName());
            detail("Species", pet.getSpecies());
            detail("Care complexity",
                    String.valueOf(pet.getCareComplexityFactor()));
            detail("Wellness expiry",
                    pet.getWellnessPlanExpiryDate().toString());
        }
    }

    private void viewHistory() {
        List<Appointment> history = appointmentService.getOwnAppointments();

        if (history.isEmpty()) {
            System.out.println(
                    ConsoleColors.warning("No appointments found."));
            return;
        }

        history.forEach(this::displayBill);
    }

    // Another owner's appointment is refused by the service.
    private void viewAppointment() {
        String id = prompts.readInput(
                ConsoleColors.prompt("Enter appointment ID: "));

        displayBill(appointmentService.requireAppointment(id));
    }

    private void displayBill(Appointment appointment) {
        System.out.println();
        detail("Appointment ID", appointment.getId());
        detail("Appointment date",
                appointment.getAppointmentDate().toString());
        detail("Microchip", appointment.getMicrochipNumber());
        detail("Priority", appointment.getPriority());
        detail("Status", appointment.getStatus());
        detail("Base fee", String.format("%.2f", appointment.getBaseFee()));
        detail("Fee", String.format("%.2f", appointment.getFee()));
    }

    private void detail(String label, String value) {
        System.out.println(ConsoleColors.description(label + ": ")
                + ConsoleColors.colour(value, ConsoleColors.WHITE));
    }
}
