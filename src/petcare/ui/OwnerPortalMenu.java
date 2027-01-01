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
                .hint("loyalty tier and total spent")
                .add("My Pets", this::viewPets, Role.OWNER)
                .hint("with wellness plan dates")
                .add("My Appointment History", this::viewHistory, Role.OWNER)
                .hint("your bills, newest first")
                .add("View Appointment by ID", this::viewAppointment,
                        Role.OWNER)
                .show();
    }

    private void viewProfile() {
        ConsoleDisplay.sectionTitle("My Profile");
        Owner owner = ownerService.getOwnProfile();
        OwnerView.card(owner, ownerService.getLoyaltyTier(owner));
    }

    private void viewPets() {
        ConsoleDisplay.sectionTitle("My Pets");
        List<Pet> pets = petService.getOwnPets();

        if (pets.isEmpty()) {
            System.out.println(ConsoleColors.warning("No pets found."));
            return;
        }
        PetView.table(pets);
    }

    private void viewHistory() {
        ConsoleDisplay.sectionTitle("My Appointment History");
        List<Appointment> history = appointmentService.getOwnAppointments();

        if (history.isEmpty()) {
            System.out.println(
                    ConsoleColors.warning("No appointments found."));
            return;
        }
        AppointmentView.bills(history);
    }

    // Another owner's appointment is refused by the service.
    private void viewAppointment() {
        String id = prompts.ask("Enter appointment ID: ");
        AppointmentView.card(appointmentService.requireAppointment(id));
    }
}
