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

        ConsoleDisplay.detail("Owner ID", owner.getOwnerId());
        ConsoleDisplay.detail("Full name", owner.getFullName());
        ConsoleDisplay.detail("Phone number", owner.getPhoneNumber());
        ConsoleDisplay.detail("Email", owner.getEmail());
        ConsoleDisplay.detail(
                "Loyalty tier", ownerService.getLoyaltyTier(owner));
        ConsoleDisplay.detail("Total discharged spending (VND)",
                ConsoleDisplay.money(owner.getTotalDischargedSpending()));
    }

    private void viewPets() {
        List<Pet> pets = petService.getOwnPets();

        if (pets.isEmpty()) {
            System.out.println(ConsoleColors.warning("No pets found."));
            return;
        }

        for (Pet pet : pets) {
            System.out.println();
            ConsoleDisplay.detail("Microchip", pet.getMicrochipNumber());
            ConsoleDisplay.detail("Name", pet.getName());
            ConsoleDisplay.detail("Species", pet.getSpecies());
            ConsoleDisplay.detail("Care complexity",
                    pet.getCareComplexityFactor());
            ConsoleDisplay.detail("Wellness expiry",
                    pet.getWellnessPlanExpiryDate());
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
        ConsoleDisplay.detail("Appointment ID", appointment.getId());
        ConsoleDisplay.detail("Appointment date",
                appointment.getAppointmentDate());
        ConsoleDisplay.detail("Microchip", appointment.getMicrochipNumber());
        ConsoleDisplay.detail("Priority", appointment.getPriority());
        ConsoleDisplay.detail("Status", appointment.getStatus());
        ConsoleDisplay.detail("Base fee",
                ConsoleDisplay.money(appointment.getBaseFee()));
        ConsoleDisplay.detail(
                "Fee", ConsoleDisplay.money(appointment.getFee()));
    }
}
