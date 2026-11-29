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
 * Starts and manages the PetCare management system.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Main {

    /**
     * Application entry point.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        ClinicManager manager = new ClinicManager();

        OwnerFileHandler ownerHandler = new OwnerFileHandler();
        PetFileHandler petHandler = new PetFileHandler();
        AppointmentFileHandler appointmentHandler = new AppointmentFileHandler();

        try {
            // Load existing clinic records.
            loadData(manager, ownerHandler, petHandler, appointmentHandler);

            // Display loaded record counts.
            displayStartupSummary(manager);

            // Start the console interface.
            Scanner scanner = new Scanner(System.in);

            ConsoleMenu menu = new ConsoleMenu(manager, scanner);

            menu.start();

            // Save all records when the user exits.
            saveData(manager, ownerHandler, petHandler, appointmentHandler);

            System.out.println("\nThank you for using PetCare!");

        } catch (IOException | IllegalArgumentException | IllegalStateException e) {

            System.out.println("\nApplication error: " + e.getMessage());
        }
    }

    /**
     * Loads owners, pets and appointments in dependency order.
     * <p>
     * Owners must be loaded before pets, and pets must be loaded
     * before appointments.
     *
     * @param manager            clinic manager
     * @param ownerHandler       owner file handler
     * @param petHandler         pet file handler
     * @param appointmentHandler appointment file handler
     * @throws IOException if a data file cannot be read
     */
    private static void loadData(ClinicManager manager, OwnerFileHandler ownerHandler, PetFileHandler petHandler, AppointmentFileHandler appointmentHandler) throws IOException {

        // Step 1: Load owners.
        ArrayList<Owner> owners = ownerHandler.loadOwners();

        for (Owner owner : owners) {
            manager.addOwner(owner);
        }

        // Step 2: Load pets using the existing owners.
        ArrayList<Pet> pets = petHandler.loadPets(owners);

        for (Pet pet : pets) {
            manager.addPet(pet);
        }

        // Step 3: Load appointments after owners and pets.
        ArrayList<Appointment> appointments = appointmentHandler.loadAppointments(owners, pets);

        for (Appointment appointment : appointments) {
            manager.restoreAppointment(appointment);
        }

        System.out.println("PetCare data loaded successfully.");
    }

    /**
     * Displays the number of records loaded into the manager.
     *
     * @param manager clinic manager
     */
    private static void displayStartupSummary(ClinicManager manager) {

        System.out.println("Owners: " + manager.getAllOwners().size());
        System.out.println("Pets: " + manager.getAllPets().size());
        System.out.println("Appointments: " + manager.getAllAppointments().size());
    }

    /**
     * Saves all clinic records when the application exits.
     *
     * @param manager            clinic manager
     * @param ownerHandler       owner file handler
     * @param petHandler         pet file handler
     * @param appointmentHandler appointment file handler
     * @throws IOException if a data file cannot be written
     */
    private static void saveData(ClinicManager manager, OwnerFileHandler ownerHandler, PetFileHandler petHandler, AppointmentFileHandler appointmentHandler) throws IOException {

        System.out.println("\nSaving clinic data...");

        ownerHandler.saveOwners(manager.getAllOwners());

        petHandler.savePets(manager.getAllPets());

        appointmentHandler.saveAppointments(manager.getAllAppointments());

        System.out.println("All data saved successfully.");
    }
}
