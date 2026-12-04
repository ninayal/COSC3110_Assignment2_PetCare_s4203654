package petcare.ui;

/**
 * Coordinates navigation between PetCare console workspaces.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.manager.ClinicManager;

import java.util.Scanner;

public class ConsoleMenu {
    private final OwnerMenu ownerMenu;
    private final PetMenu petMenu;
    private final AppointmentMenu appointmentMenu;
    private final DashboardMenu dashboardMenu;
    private final Scanner scanner;

    public ConsoleMenu(ClinicManager manager, Scanner scanner) {
        if (manager == null || scanner == null) {
            throw new IllegalArgumentException("Manager and scanner cannot be null.");
        }
        this.scanner = scanner;
        this.ownerMenu = new OwnerMenu(manager, scanner);
        this.petMenu = new PetMenu(manager, scanner);
        this.appointmentMenu = new AppointmentMenu(manager, scanner);
        this.dashboardMenu = new DashboardMenu(manager, scanner);
    }

    /**
     * Starts the main navigation loop.
     */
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
                default -> System.out.println("Invalid choice. Please select 1–5.");
            }
        }
    }

    private void displayMainMenu() {
        System.out.println();
        System.out.println("       /\\_/\\\\");
        System.out.println("      ( o.o )       PETCARE");
        System.out.println("       > ^ <        VETERINARY MANAGEMENT");
        System.out.println("------------------------------------------------");
        System.out.println("  MAIN MENU");
        System.out.println("------------------------------------------------");
        System.out.println("  1. Owner Directory");
        System.out.println("     Manage registered owner profiles");
        System.out.println();
        System.out.println("  2. Pet Records");
        System.out.println("     Register and maintain clinic pets");
        System.out.println();
        System.out.println("  3. Appointments");
        System.out.println("     Bookings, documents, status and priority");
        System.out.println();
        System.out.println("  4. Clinic Dashboard");
        System.out.println("     Triage queue and wellness plan alerts");
        System.out.println();
        System.out.println("  5. Save and Exit");
        System.out.println("------------------------------------------------");
        System.out.print("  Select an option [1–5]: ");
    }
}
