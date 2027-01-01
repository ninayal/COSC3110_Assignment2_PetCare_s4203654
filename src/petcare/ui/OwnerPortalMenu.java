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

/**
 * The read only menu for pet owners.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class OwnerPortalMenu extends Menu {

    private final OwnerService ownerService;
    private final PetService petService;
    private final AppointmentService appointmentService;

    OwnerPortalMenu(
            AuthService auth,
            OwnerService ownerService,
            PetService petService,
            AppointmentService appointmentService,
            ConsolePrompts prompts
    ) {
        super(auth, prompts);
        this.ownerService = ownerService;
        this.petService = petService;
        this.appointmentService = appointmentService;
    }

    @Override
    String title() {
        return "My Records";
    }

    // Owners see their own dashboard instead of a breadcrumb.
    @Override
    void printHeader() {
        auth.getCurrentUser().displayDashboard();
    }

    @Override
    String backLabel() {
        return "Log Out";
    }

    @Override
    void addOptions(ActionMenu menu) {
        menu.add("My Profile and Spending", this::viewProfile, Role.OWNER)
                .hint("loyalty tier and total spent")
                .add("My Pets", this::viewPets, Role.OWNER)
                .hint("with wellness plan dates")
                .add("My Appointment History", this::viewHistory, Role.OWNER)
                .hint("your bills, newest first")
                .add("View Appointment by ID", this::viewAppointment,
                        Role.OWNER);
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
