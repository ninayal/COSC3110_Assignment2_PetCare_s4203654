package petcare.ui;

/**
 * Handles the appointment menu and its operations.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.manager.ClinicManager;
import petcare.model.Appointment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;

public class AppointmentMenu {

    private static final String DIVIDER =
            "------------------------------------------------";

    private final ClinicManager manager;
    private final ConsolePrompts prompts;

    public AppointmentMenu(ClinicManager manager, Scanner scanner) {
        if (manager == null || scanner == null) {
            throw new IllegalArgumentException(
                    "Manager and scanner cannot be null."
            );
        }

        this.manager = manager;
        this.prompts = new ConsolePrompts(scanner);
    }

    // Keeps showing the appointment menu until the user goes back.
    public void show() {
        boolean running = true;

        while (running && !prompts.isEndOfInput()) {
            displayMenu();

            String choice = prompts.readInput(
                    ConsoleColors.prompt("Select an option [1-8]: ")
            );

            switch (choice) {
                case "1" -> createAppointment();
                case "2" -> viewAllAppointments();
                case "3" -> searchAppointment();
                case "4" -> addAppointmentDocument();
                case "5" -> updateAppointmentStatus();
                case "6" -> upgradeAppointmentPriority();
                case "7" -> deleteAppointment();
                case "8" -> running = false;
                default -> displayInvalidChoice();
            }
        }
    }

    // Prints all appointment options.
    private void displayMenu() {
        System.out.println();
        System.out.println(ConsoleColors.heading("  APPOINTMENT MANAGEMENT"));
        displayDivider();

        displayOption("1.", "Create Appointment");
        displayOption("2.", "View All Appointments");
        displayOption("3.", "Search Appointment");
        displayOption("4.", "Add PDF Document");
        displayOption("5.", "Update Appointment Status");
        displayOption("6.", "Upgrade Appointment Priority");
        displayOption("7.", "Delete Appointment");
        displayOption("8.", "Back to Main Menu");

        displayDivider();
    }

    // Displays one menu option.
    private void displayOption(String number, String text) {
        System.out.println(
                "  " + ConsoleColors.option(number, text)
        );
    }

    // Uses the same divider style as the other menus.
    private void displayDivider() {
        System.out.println(ConsoleColors.divider(DIVIDER));
    }

    // Shows a message when the selected option is not available.
    private void displayInvalidChoice() {
        System.out.println(
                ConsoleColors.error(
                        "Invalid choice. Please select an option from 1 to 8."
                )
        );
    }

    // Creates a new appointment using the details entered by the user.
    private void createAppointment() {
        try {
            displaySectionTitle("Create Appointment");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter appointment ID: ")
            );

            String ownerId = prompts.readInput(
                    ConsoleColors.prompt("Enter owner ID: ")
            );

            String microchip = prompts.readInput(
                    ConsoleColors.prompt("Enter pet microchip number: ")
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

            double baseFee = prompts.readPositiveFee();

            LocalDateTime bookingDate = LocalDateTime.now();

            Appointment appointment = new Appointment(
                    id,
                    bookingDate,
                    ownerId,
                    microchip,
                    appointmentDate,
                    priority,
                    baseFee
            );

            manager.addAppointment(appointment);

            System.out.println(
                    ConsoleColors.success("Appointment created successfully.")
            );

            displayAppointmentDetails(appointment);

        } catch (IllegalArgumentException e) {
            displayError(e);
        }
    }

    // Gets all appointments and displays their details.
    private void viewAllAppointments() {
        displaySectionTitle("Appointment Records");

        ArrayList<Appointment> appointments =
                manager.getAllAppointments();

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
        displaySectionTitle("Search Appointment");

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

        Appointment appointment = manager.findAppointmentById(id);

        if (appointment == null) {
            System.out.println(
                    ConsoleColors.warning("Appointment not found.")
            );
            return;
        }

        displayAppointmentDetails(appointment);
    }

    // Displays all information stored for one appointment.
    private void displayAppointmentDetails(Appointment appointment) {
        displayDivider();

        displayDetail("Appointment ID", appointment.getId());
        displayDetail("Booking date", appointment.getBookingDate().toString());
        displayDetail("Owner ID", appointment.getOwnerId());
        displayDetail("Microchip", appointment.getMicrochipNumber());
        displayDetail(
                "Appointment date",
                appointment.getAppointmentDate().toString()
        );

        displayDetail(
                "Priority",
                appointment.getPriority()
        );

        displayDetail(
                "Base fee",
                String.format("%.2f", appointment.getBaseFee())
        );

        System.out.println(
                ConsoleColors.title(
                        "Final fee: "
                                + String.format("%.2f", appointment.getFee())
                )
        );

        displayDetail("Status", appointment.getStatus());
        displayDetail("Documents", appointment.getDocuments().toString());
    }

    // Prints one appointment detail with a consistent layout.
    private void displayDetail(String label, String value) {
        System.out.println(
                ConsoleColors.description(label + ": ")
                        + ConsoleColors.WHITE + value
                        + "\u001B[0m"
        );
    }

    // Adds a PDF document filename to an existing appointment.
    private void addAppointmentDocument() {
        try {
            displaySectionTitle("Add PDF Document");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter appointment ID: ")
            );

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println(
                        ConsoleColors.warning("Appointment not found.")
                );
                return;
            }

            String documentName = prompts.readInput(
                    ConsoleColors.prompt(
                            "Enter document name (e.g. BloodTest.pdf): "
                    )
            );

            String filename = id + "_"
                    + appointment.getMicrochipNumber()
                    + "_" + documentName;

            manager.addAppointmentDocument(id, filename);

            System.out.println(
                    ConsoleColors.success("Document added successfully.")
            );

            displayDetail("Saved filename", filename);

        } catch (IllegalArgumentException e) {
            displayError(e);
        }
    }

    // Moves an appointment to its next allowed status.
    private void updateAppointmentStatus() {
        try {
            displaySectionTitle("Update Appointment Status");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter appointment ID: ")
            );

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println(
                        ConsoleColors.warning("Appointment not found.")
                );
                return;
            }

            System.out.println(
                    ConsoleColors.description("Current status: ")
                            + ConsoleColors.heading(appointment.getStatus())
            );

            String newStatus;

            if ("Scheduled".equals(appointment.getStatus())) {
                System.out.println(
                        ConsoleColors.option("1.", "InTreatment")
                );

                String choice = prompts.readInput(
                        ConsoleColors.prompt("Select new status: ")
                );

                if (!"1".equals(choice)) {
                    System.out.println(
                            ConsoleColors.error(
                                    "Invalid status choice. Select 1."
                            )
                    );
                    return;
                }

                newStatus = "InTreatment";

            } else if ("InTreatment".equals(appointment.getStatus())) {
                System.out.println(
                        ConsoleColors.option("1.", "Discharged")
                );

                String choice = prompts.readInput(
                        ConsoleColors.prompt("Select new status: ")
                );

                if (!"1".equals(choice)) {
                    System.out.println(
                            ConsoleColors.error(
                                    "Invalid status choice. Select 1."
                            )
                    );
                    return;
                }

                newStatus = "Discharged";

            } else {
                System.out.println(
                        ConsoleColors.warning(
                                "Appointment is already discharged. "
                                        + "No further status update is allowed."
                        )
                );
                return;
            }

            manager.updateAppointmentStatus(id, newStatus);

            System.out.println(
                    ConsoleColors.success(
                            "Appointment status updated successfully."
                    )
            );

            displayDetail("New status", appointment.getStatus());

        } catch (IllegalArgumentException e) {
            displayError(e);
        }
    }

    // Upgrades the appointment priority and shows the updated fee.
    private void upgradeAppointmentPriority() {
        try {
            displaySectionTitle("Upgrade Appointment Priority");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter appointment ID: ")
            );

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println(
                        ConsoleColors.warning("Appointment not found.")
                );
                return;
            }

            displayDetail("Current priority", appointment.getPriority());

            System.out.println(
                    ConsoleColors.description("Current fee: ")
                            + ConsoleColors.title(
                            String.format("%.2f", appointment.getFee())
                    )
            );

            System.out.println(
                    ConsoleColors.option("1.", "Urgent")
            );

            System.out.println(
                    ConsoleColors.option("2.", "Emergency")
            );

            String choice = prompts.readInput(
                    ConsoleColors.prompt("Select new priority: ")
            );

            String newPriority;

            switch (choice) {
                case "1" -> newPriority = "Urgent";
                case "2" -> newPriority = "Emergency";
                default -> {
                    System.out.println(
                            ConsoleColors.error("Invalid priority choice.")
                    );
                    return;
                }
            }

            manager.upgradeAppointmentPriority(id, newPriority);

            System.out.println(
                    ConsoleColors.success("Priority upgraded successfully.")
            );

            displayDetail("New priority", appointment.getPriority());

            System.out.println(
                    ConsoleColors.title(
                            "Updated fee: "
                                    + String.format("%.2f", appointment.getFee())
                    )
            );

        } catch (IllegalArgumentException e) {
            displayError(e);
        }
    }

    // Deletes an appointment after the user confirms the action.
    private void deleteAppointment() {
        try {
            displaySectionTitle("Delete Appointment");

            String id = prompts.readInput(
                    ConsoleColors.prompt("Enter appointment ID: ")
            );

            Appointment appointment = manager.findAppointmentById(id);

            if (appointment == null) {
                System.out.println(
                        ConsoleColors.warning("Appointment not found.")
                );
                return;
            }

            displayDetail("Appointment status", appointment.getStatus());

            if (!prompts.confirmDeletion()) {
                System.out.println(
                        ConsoleColors.warning("Deletion cancelled.")
                );
                return;
            }

            manager.deleteAppointment(id);

            System.out.println(
                    ConsoleColors.success("Appointment deleted successfully.")
            );

        } catch (IllegalArgumentException e) {
            displayError(e);
        }
    }

    // Displays a coloured heading before each appointment action.
    private void displaySectionTitle(String title) {
        System.out.println();
        System.out.println(ConsoleColors.heading("--- " + title + " ---"));
    }

    // Displays an error returned by the manager or input validation.
    private void displayError(IllegalArgumentException e) {
        System.out.println(
                ConsoleColors.error("Error: " + e.getMessage())
        );
    }
}
