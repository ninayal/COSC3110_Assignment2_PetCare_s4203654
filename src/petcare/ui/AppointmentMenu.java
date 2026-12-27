package petcare.ui;

import petcare.exception.PetCareException;
import petcare.model.Appointment;
import petcare.model.AppointmentStatus;
import petcare.model.Priority;
import petcare.model.Role;
import petcare.model.Veterinarian;
import petcare.service.AppointmentFilter;
import petcare.service.AppointmentService;
import petcare.service.AuthService;
import petcare.service.ReportService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/**
 * Handles the appointment menu and its operations.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class AppointmentMenu {

    private final AuthService auth;
    private final AppointmentService appointmentService;
    private final ReportService reportService;
    private final ConsolePrompts prompts;

    AppointmentMenu(
            AuthService auth, AppointmentService appointmentService,
            ReportService reportService, Scanner scanner) {
        this.auth = auth;
        this.reportService = reportService;
        this.appointmentService = appointmentService;
        this.prompts = new ConsolePrompts(scanner);
    }

    // The menu lists only what the current role may do.
    void show() {
        new ActionMenu(auth, prompts,
                () -> System.out.println(
                        ConsoleColors.heading("  APPOINTMENT MANAGEMENT")),
                "Back")
                .add("Create Appointment", this::createAppointment,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("View All Appointments", this::viewAllAppointments,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST)
                .add("Find Appointment by ID", this::searchAppointment,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST)
                .add("Add PDF Document", this::addAppointmentDocument,
                        Role.MANAGER, Role.VET)
                .add("Update Appointment Status",
                        this::updateAppointmentStatus,
                        Role.MANAGER, Role.VET)
                .add("Upgrade Appointment Priority",
                        this::upgradeAppointmentPriority,
                        Role.MANAGER, Role.RECEPTIONIST)
                .add("Search with Filters", this::filterAppointments,
                        Role.MANAGER, Role.VET, Role.RECEPTIONIST)
                .show();
    }

    // Creates a new appointment using the details entered by the user.
    private void createAppointment() {
        try {
            ConsoleDisplay.sectionTitle("Create Appointment");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter appointment ID: ")
            );

            String ownerId = prompts.readInput(
                    ConsoleColors.prompt("Enter owner ID: ")
            );

            String microchip = prompts.readInput(
                    ConsoleColors.prompt("Enter pet microchip number: ")
            );

            displayVeterinarians();

            String vetId = prompts.readInput(
                    ConsoleColors.prompt("Enter veterinarian staff ID: ")
            );

            LocalDateTime appointmentDate = prompts.readDate(
                    ConsoleColors.prompt(
                            "Enter appointment date (yyyy-MM-ddTHH:mm): "
                    )
            );

            System.out.println(
                    ConsoleColors.description(
                            "Priority options: Routine, Urgent, Emergency"
                    )
            );

            String priority = prompts.readInput(
                    ConsoleColors.prompt("Enter priority: ")
            );

            double baseFee = prompts.readFee();

            Appointment appointment = appointmentService.bookAppointment(
                    id, ownerId, microchip, vetId, appointmentDate,
                    priority, baseFee);

            System.out.println(
                    ConsoleColors.success("Appointment created successfully.")
            );

            displayAppointmentDetails(appointment);

        } catch (IllegalArgumentException | PetCareException e) {
            prompts.displayError(e);
        }
    }

    // Lists the veterinarians who can be assigned.
    private void displayVeterinarians() {
        for (Veterinarian vet : appointmentService.getActiveVeterinarians()) {
            ConsoleDisplay.detail(vet.getStaffId(), vet.getFullName());
        }
    }

    // Gets all appointments and displays their details.
    private void viewAllAppointments() {
        ConsoleDisplay.sectionTitle("Appointment Records");

        List<Appointment> appointments =
                appointmentService.getAllAppointments();

        if (appointments.isEmpty()) {
            System.out.println(
                    ConsoleColors.warning("No appointments found.")
            );
            return;
        }

        for (Appointment appointment : appointments) {
            displayAppointmentDetails(appointment);
        }

        System.out.println(
                ConsoleColors.heading(
                        "Total appointments: " + appointments.size()
                )
        );
    }

    // Finds one appointment using its ID.
    private void searchAppointment() {
        ConsoleDisplay.sectionTitle("Search Appointment");

        String id = prompts.readInput(
                ConsoleColors.prompt("Enter appointment ID: ")
        );

        if (!id.matches("a-[0-9]{10}")) {
            System.out.println(
                    ConsoleColors.error(
                            "Invalid appointment ID format. "
                                    + "Use a- followed by 10 digits."
                    )
            );
            return;
        }

        displayAppointmentDetails(appointmentService.requireAppointment(id));
    }

    // Several filters can be combined. Press Enter to skip one.
    private void filterAppointments() {
        ConsoleDisplay.sectionTitle("Search with Filters");
        System.out.println(ConsoleColors.description(
                "Press Enter to skip a filter."));

        AppointmentFilter filter = new AppointmentFilter();

        filter.setStatus(prompts.readInput(ConsoleColors.prompt(
                "Status (Scheduled, InTreatment, Discharged): ")));
        filter.setPriority(prompts.readInput(ConsoleColors.prompt(
                "Priority (Routine, Urgent, Emergency): ")));
        filter.setSpecies(prompts.readInput(ConsoleColors.prompt(
                "Species (e.g. Dog, Cat, Rabbit): ")));
        filter.setDateRange(
                prompts.readDay("From date (yyyy-MM-dd): "),
                prompts.readDay("To date (yyyy-MM-dd): "));
        filter.setOwnerId(prompts.readInput(
                ConsoleColors.prompt("Owner ID: ")));

        List<Appointment> results = reportService.searchAppointments(filter);

        results.forEach(this::displayAppointmentDetails);
        System.out.println(ConsoleColors.heading(
                "Matching appointments: " + results.size()));
    }

    // Displays all information stored for one appointment.
    private void displayAppointmentDetails(Appointment appointment) {
        ConsoleDisplay.divider();

        ConsoleDisplay.detail("Appointment ID", appointment.getId());
        ConsoleDisplay.detail("Booking date", appointment.getBookingDate());
        ConsoleDisplay.detail("Owner ID", appointment.getOwnerId());
        ConsoleDisplay.detail("Microchip", appointment.getMicrochipNumber());
        ConsoleDisplay.detail("Veterinarian", appointment.getAssignedVetId());
        ConsoleDisplay.detail(
                "Appointment date",
                appointment.getAppointmentDate()
        );

        ConsoleDisplay.detail(
                "Priority",
                appointment.getPriority()
        );

        ConsoleDisplay.detail(
                "Base fee",
                ConsoleDisplay.money(appointment.getBaseFee())
        );

        System.out.println(
                ConsoleColors.title(
                        "Fee: "
                                + ConsoleDisplay.money(appointment.getFee())
                )
        );

        ConsoleDisplay.detail("Status", appointment.getStatus());
        ConsoleDisplay.detail("Documents", appointment.getDocuments());
    }

    // Adds a PDF document filename to an existing appointment.
    private void addAppointmentDocument() {
        try {
            ConsoleDisplay.sectionTitle("Add PDF Document");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter appointment ID: ")
            );

            Appointment appointment =
                    appointmentService.requireAppointment(id);

            String documentName = prompts.readInput(
                    ConsoleColors.prompt(
                            "Enter document name (e.g. BloodTest.pdf): "
                    )
            );

            String filename = id + "_"
                    + appointment.getMicrochipNumber()
                    + "_" + documentName;

            appointmentService.addAppointmentDocument(id, filename);

            System.out.println(
                    ConsoleColors.success("Document added successfully.")
            );

            ConsoleDisplay.detail("Saved filename", filename);

        } catch (IllegalArgumentException | PetCareException e) {
            prompts.displayError(e);
        }
    }

    // Changes the status. The service rejects moves that are not allowed.
    private void updateAppointmentStatus() {
        try {
            ConsoleDisplay.sectionTitle("Update Appointment Status");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter appointment ID: ")
            );

            Appointment appointment =
                    appointmentService.requireAppointment(id);

            ConsoleDisplay.detail("Current status", appointment.getStatus());

            AppointmentStatus newStatus = prompts.readChoice(
                    AppointmentStatus.values(), "Select new status: ");

            if (newStatus == null) {
                System.out.println(
                        ConsoleColors.error("Invalid status choice."));
                return;
            }

            appointmentService.updateAppointmentStatus(id, newStatus);

            System.out.println(
                    ConsoleColors.success(
                            "Appointment status updated successfully."
                    )
            );

            ConsoleDisplay.detail("New status", appointment.getStatus());
            ConsoleDisplay.detail(
                    "Fee", ConsoleDisplay.money(appointment.getFee()));

        } catch (IllegalArgumentException | PetCareException e) {
            prompts.displayError(e);
        }
    }

    // Upgrades the appointment priority and shows the updated fee.
    private void upgradeAppointmentPriority() {
        try {
            ConsoleDisplay.sectionTitle("Upgrade Appointment Priority");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter appointment ID: ")
            );

            Appointment appointment =
                    appointmentService.requireAppointment(id);

            ConsoleDisplay.detail(
                    "Current priority", appointment.getPriority());

            System.out.println(
                    ConsoleColors.description("Current fee: ")
                            + ConsoleColors.title(
                            ConsoleDisplay.money(appointment.getFee())
                    )
            );

            Priority newPriority = prompts.readChoice(
                    Priority.values(), "Select new priority: ");

            if (newPriority == null) {
                System.out.println(
                        ConsoleColors.error("Invalid priority choice."));
                return;
            }

            appointmentService.upgradeAppointmentPriority(id, newPriority);

            System.out.println(
                    ConsoleColors.success("Priority upgraded successfully.")
            );

            ConsoleDisplay.detail("New priority", appointment.getPriority());

            System.out.println(
                    ConsoleColors.title(
                            "Updated fee: "
                                    + ConsoleDisplay.money(appointment.getFee())
                    )
            );

        } catch (IllegalArgumentException | PetCareException e) {
            prompts.displayError(e);
        }
    }
}
