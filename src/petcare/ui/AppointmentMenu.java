package petcare.ui;

import petcare.model.Appointment;
import petcare.model.AppointmentStatus;
import petcare.model.Priority;
import petcare.model.Role;
import petcare.model.Veterinarian;
import petcare.service.AppointmentFilter;
import petcare.service.AppointmentService;
import petcare.service.LoyaltyTier;
import petcare.service.AuthService;
import petcare.service.ReportService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Handles the appointment menu and its operations.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class AppointmentMenu extends Menu {

    private final AppointmentService appointmentService;
    private final ReportService reportService;

    AppointmentMenu(
            AuthService auth, AppointmentService appointmentService,
            ReportService reportService, ConsolePrompts prompts) {
        super(auth, prompts);
        this.reportService = reportService;
        this.appointmentService = appointmentService;
    }

    @Override
    String title() {
        return "Appointments";
    }

    @Override
    void addOptions(ActionMenu menu) {
        menu.group("FIND")
                .add("Create Appointment", this::createAppointment,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("View All Appointments", this::viewAllAppointments,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST)
                .add("Find Appointment by ID", this::searchAppointment,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST)
                .group("TREAT AND UPDATE")
                .add("Add PDF Document", this::addAppointmentDocument,
                        Role.MANAGER, Role.VET)
                .add("Update Appointment Status",
                        this::updateAppointmentStatus,
                        Role.MANAGER, Role.VET)
                .add("Upgrade Appointment Priority",
                        this::upgradeAppointmentPriority,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("Search with Filters", this::filterAppointments,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST);
    }

    // Creates a new appointment using the details entered by the user.
    private void createAppointment() {
        ConsoleDisplay.sectionTitle("Create Appointment");

        String id = prompts.ask("Enter appointment ID: ");
        String ownerId = prompts.ask("Enter owner ID: ");
        String microchip = prompts.ask("Enter pet microchip number: ");
        displayVeterinarians();
        String vetId = prompts.ask("Enter veterinarian staff ID: ");
        LocalDateTime date = prompts.readDate(ConsoleColors.prompt(
                "Enter appointment date (yyyy-MM-ddTHH:mm): "));
        String priority = readPriorityText();
        double baseFee = prompts.readFee();

        Appointment appointment = appointmentService.bookAppointment(
                id, ownerId, microchip, vetId, date, priority, baseFee);

        System.out.println(
                ConsoleColors.success("Appointment created successfully."));
        AppointmentView.card(appointment);
    }

    // The text is checked by the service, so the date rules come first.
    private String readPriorityText() {
        System.out.println(ConsoleColors.description(
                "Priority options: Routine, Urgent, Emergency"));
        return prompts.ask("Enter priority: ");
    }

    // Lists the veterinarians who can be assigned.
    private void displayVeterinarians() {
        for (Veterinarian vet : appointmentService.getActiveVeterinarians()) {
            ConsoleDisplay.detail(vet.getStaffId(), vet.getFullName());
        }
    }

    private void viewAllAppointments() {
        ConsoleDisplay.sectionTitle("Appointment Records");

        List<Appointment> appointments =
                appointmentService.getAllAppointments();

        if (appointments.isEmpty()) {
            System.out.println(
                    ConsoleColors.warning("No appointments found."));
            return;
        }

        AppointmentView.table(appointments, reportService::getSpecies);
        ConsoleDisplay.total("Total appointments", appointments.size());
    }

    // Finds one appointment using its ID.
    private void searchAppointment() {
        ConsoleDisplay.sectionTitle("Search Appointment");

        AppointmentView.card(appointmentService.requireAppointment(
                prompts.ask("Enter appointment ID: ")));
    }

    // Several filters can be combined. Press Enter to skip one.
    private void filterAppointments() {
        ConsoleDisplay.sectionTitle("Search with Filters");
        System.out.println(ConsoleColors.description(
                "Press Enter to skip a filter."));

        List<Appointment> results =
                reportService.searchAppointments(readFilter());

        if (!results.isEmpty()) {
            AppointmentView.table(results, reportService::getSpecies);
        }
        ConsoleDisplay.total("Matching appointments", results.size());
    }

    private AppointmentFilter readFilter() {
        AppointmentFilter filter = new AppointmentFilter();

        filter.setStatus(prompts.ask(
                "Status (Scheduled, InTreatment, Discharged): "));
        filter.setPriority(prompts.ask(
                "Priority (Routine, Urgent, Emergency): "));
        filter.setSpecies(prompts.ask("Species (e.g. Dog, Cat, Rabbit): "));
        filter.setDateRange(
                prompts.readDay("From date (yyyy-MM-dd): "),
                prompts.readDay("To date (yyyy-MM-dd): "));
        filter.setOwnerId(prompts.ask("Owner ID: "));
        return filter;
    }

    // Adds a PDF document filename to an existing appointment.
    private void addAppointmentDocument() {
        ConsoleDisplay.sectionTitle("Add PDF Document");

        String id = prompts.ask("Enter appointment ID: ");
        Appointment appointment = appointmentService.requireAppointment(id);

        String documentName = prompts.ask(
                "Enter document name (e.g. BloodTest.pdf): ");
        String filename = id + "_" + appointment.getMicrochipNumber()
                + "_" + documentName;

        appointmentService.addAppointmentDocument(id, filename);

        System.out.println(
                ConsoleColors.success("Document added successfully."));
        ConsoleDisplay.detail("Saved filename", filename);
    }

    // Changes the status. The service rejects moves that are not allowed.
    private void updateAppointmentStatus() {
        ConsoleDisplay.sectionTitle("Update Appointment Status");

        String id = prompts.ask("Enter appointment ID: ");
        Appointment appointment = appointmentService.requireAppointment(id);
        ConsoleDisplay.detail("Current status", appointment.getStatus());

        AppointmentStatus newStatus = prompts.readChoice(
                AppointmentStatus.values(), "Select new status: ");
        LoyaltyTier tier = newStatus == AppointmentStatus.DISCHARGED
                ? appointmentService.getTierForDischarge(id) : null;
        appointmentService.updateAppointmentStatus(id, newStatus);

        System.out.println(ConsoleColors.success(
                "Appointment status updated successfully."));
        ConsoleDisplay.detail("New status", appointment.getStatus());
        showFee(appointment, tier);
    }

    // A tier is only passed when the visit has just been discharged.
    private void showFee(Appointment appointment, LoyaltyTier tier) {
        if (tier == null) {
            ConsoleDisplay.detail(
                    "Fee", ConsoleDisplay.money(appointment.getFee()));
            return;
        }
        AppointmentView.dischargeBill(appointment, tier,
                appointmentService.getPriorityFee(appointment));
    }

    // Upgrades the appointment priority and shows the updated fee.
    private void upgradeAppointmentPriority() {
        ConsoleDisplay.sectionTitle("Upgrade Appointment Priority");

        String id = prompts.ask("Enter appointment ID: ");
        Appointment appointment = appointmentService.requireAppointment(id);
        ConsoleDisplay.detail("Current priority", appointment.getPriority());
        ConsoleDisplay.detail(
                "Current fee", ConsoleDisplay.money(appointment.getFee()));

        Priority newPriority = prompts.readChoice(
                Priority.values(), "Select new priority: ");
        appointmentService.upgradeAppointmentPriority(id, newPriority);

        System.out.println(
                ConsoleColors.success("Priority upgraded successfully."));
        ConsoleDisplay.detail("New priority", appointment.getPriority());
        ConsoleDisplay.detail(
                "Updated fee", ConsoleDisplay.money(appointment.getFee()));
    }
}
