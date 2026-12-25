package petcare.app;

import petcare.exception.PetCareException;
import petcare.ui.ConsoleMenu;
import java.io.IOException;
import java.util.Scanner;

/**
 * Starts the PetCare management system.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Main {

    public static void main(String[] args) {
        try {
            AppContext app = new AppContext();
            System.out.println("PetCare data loaded successfully.");

            new ConsoleMenu(app.auth, app.ownerService, app.petService,
                    app.appointmentService, app.reportService,
                    app.auditService, app.userService,
                    new Scanner(System.in))
                    .start();

            app.dataService.saveAll();

            System.out.println("\nThank you for using PetCare!");

        } catch (IOException | IllegalArgumentException
                 | PetCareException e) {
            System.out.println("\nApplication error: " + e.getMessage());
        }
    }
}
