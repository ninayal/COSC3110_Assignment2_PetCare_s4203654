package petcare.app;

import petcare.manager.ClinicManager;
import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.persistence.AppointmentFileHandler;
import petcare.persistence.OwnerFileHandler;
import petcare.persistence.PetFileHandler;
import petcare.ui.ConsoleMenu;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Starts the PetCare management system.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Main {

    // Starts the application.
    public static void main(String[] args) {
        ClinicManager manager = new ClinicManager();

        OwnerFileHandler ownerHandler = new OwnerFileHandler();
        PetFileHandler petHandler = new PetFileHandler();
        AppointmentFileHandler appointmentHandler =
                new AppointmentFileHandler();

        try {
            // Load the saved clinic records.
            loadData(
                    manager,
                    ownerHandler,
                    petHandler,
                    appointmentHandler
            );

            // Show how many records were loaded.
            displayStartupSummary(manager);

            // Start the console menu.
            Scanner scanner = new Scanner(System.in);
            ConsoleMenu menu = new ConsoleMenu(manager, scanner);

            menu.start();

            // Save the records when the user exits.
            saveData(
                    manager,
                    ownerHandler,
                    petHandler,
                    appointmentHandler
            );

            System.out.println("\nThank you for using PetCare!");

        } catch (IOException | IllegalArgumentException
                 | IllegalStateException e) {

            System.out.println("\nApplication error: " + e.getMessage());
        }
    }

    // Loads owners, pets and appointments in the correct order.
    private static void loadData(
            ClinicManager manager,
            OwnerFileHandler ownerHandler,
            PetFileHandler petHandler,
            AppointmentFileHandler appointmentHandler
    ) throws IOException {

        // Load owners first.
        ArrayList<Owner> owners = ownerHandler.loadOwners();

        for (Owner owner : owners) {
            manager.addOwner(owner);
        }

        // Load pets after their owners are available.
        ArrayList<Pet> pets = petHandler.loadPets(owners);

        for (Pet pet : pets) {
            manager.addPet(pet);
        }

        // Load appointments after owners and pets.
        ArrayList<Appointment> appointments =
                appointmentHandler.loadAppointments(owners, pets);

        for (Appointment appointment : appointments) {
            manager.restoreAppointment(appointment);
        }

        System.out.println("PetCare data loaded successfully.");
    }

    // Displays the number of records loaded from the files.
    private static void displayStartupSummary(ClinicManager manager) {
        System.out.println("Owners: " + manager.getAllOwners().size());
        System.out.println("Pets: " + manager.getAllPets().size());
        System.out.println(
                "Appointments: " + manager.getAllAppointments().size()
        );
    }

    // Saves all clinic records when the application exits.
    private static void saveData(
            ClinicManager manager,
            OwnerFileHandler ownerHandler,
            PetFileHandler petHandler,
            AppointmentFileHandler appointmentHandler
    ) throws IOException {

        System.out.println("\nSaving clinic data...");

        ownerHandler.saveOwners(manager.getAllOwners());
        petHandler.savePets(manager.getAllPets());
        appointmentHandler.saveAppointments(
                manager.getAllAppointments()
        );

        System.out.println("All data saved successfully.");
    }
}
