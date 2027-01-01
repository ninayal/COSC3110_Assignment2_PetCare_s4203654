package petcare.app;

import petcare.exception.PetCareException;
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
            app.getLoadWarnings().forEach(System.out::println);
            System.out.println("PetCare data loaded successfully.");

            app.createMenu(new Scanner(System.in)).start();

            app.saveAll();

            System.out.println("\nThank you for using PetCare!");

        } catch (IOException | IllegalArgumentException
                 | PetCareException e) {
            System.out.println("\nApplication error: " + e.getMessage());
        }
    }
}
