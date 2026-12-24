package petcare.ui;

/**
 * Controls the main menu and opens the different PetCare menus.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.service.AppointmentService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import petcare.service.ReportService;
import java.util.Scanner;

public class ConsoleMenu {

    private static final String DIVIDER =
            "------------------------------------------------";

    private final OwnerMenu ownerMenu;
    private final PetMenu petMenu;
    private final AppointmentMenu appointmentMenu;
    private final DashboardMenu dashboardMenu;
    private final Scanner scanner;

    public ConsoleMenu(
            OwnerService ownerService,
            PetService petService,
            AppointmentService appointmentService,
            ReportService reportService,
            Scanner scanner
    ) {
        this.scanner = scanner;
        this.ownerMenu = new OwnerMenu(ownerService, scanner);
        this.petMenu = new PetMenu(petService, ownerService, scanner);
        this.appointmentMenu =
                new AppointmentMenu(appointmentService, scanner);
        this.dashboardMenu = new DashboardMenu(reportService, scanner);
    }

    // Keeps showing the main menu until the user chooses to exit.
    public void start() {
        boolean running = true;

        while (running) {
            displayMainMenu();

            if (!scanner.hasNextLine()) {
                break;
            }

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> ownerMenu.show();
                case "2" -> petMenu.show();
                case "3" -> appointmentMenu.show();
                case "4" -> dashboardMenu.show();
                case "5" -> running = false;
                default -> displayInvalidChoice();
            }
        }
    }

    // Prints the main menu and its available options.
    private void displayMainMenu() {
        System.out.println();
        displayLogo();
        displayDivider();

        System.out.println(ConsoleColors.heading("  MAIN MENU"));

        displayDivider();

        displayMenuOption(
                "1.",
                "Owner Directory",
                "Manage registered owner profiles"
        );

        displayMenuOption(
                "2.",
                "Pet Records",
                "Register and maintain clinic pets"
        );

        displayMenuOption(
                "3.",
                "Appointments",
                "Bookings, documents, status and priority"
        );

        displayMenuOption(
                "4.",
                "Clinic Dashboard",
                "Triage queue and wellness plan alerts"
        );

        System.out.println();
        System.out.println(
                ConsoleColors.option("5.", "Exit")
        );

        displayDivider();

        System.out.print(
                ConsoleColors.prompt("  Select an option [1-5]: ")
        );
    }

    // Displays the small cat logo and the application name.
    private void displayLogo() {
        System.out.println(
                ConsoleColors.title("             /\\_/\\\\")
        );
        System.out.println(
                ConsoleColors.title("            ( o.o )")
                        + "       "
                        + ConsoleColors.title("PETCARE")
        );
        System.out.println(
                ConsoleColors.title("             > ^ <")
                        + "        "
                        + ConsoleColors.heading("VETERINARY MANAGEMENT")
        );
    }

    // Prints one menu option with a short description underneath.
    private void displayMenuOption(
            String number,
            String title,
            String description
    ) {
        System.out.println();
        System.out.println(
                "  " + ConsoleColors.option(number, title)
        );
        System.out.println(
                "     " + ConsoleColors.description(description)
        );
    }

    // Uses the same divider throughout the menu.
    private void displayDivider() {
        System.out.println(ConsoleColors.divider(DIVIDER));
    }

    // Shows a message if the user enters an option that does not exist.
    private void displayInvalidChoice() {
        System.out.println();
        System.out.println(
                ConsoleColors.error(
                        "Invalid choice. Please select an option from 1 to 5."
                )
        );
    }
}
