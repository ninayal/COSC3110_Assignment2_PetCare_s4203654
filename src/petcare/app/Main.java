package petcare.app;
import petcare.manager.ClinicManager;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Appointment;
import petcare.persistence.OwnerFileHandler;
import petcare.persistence.PetFileHandler;
import petcare.persistence.AppointmentFileHandler;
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
    public static void main(String[] args) {
        ClinicManager manager = new ClinicManager();

        OwnerFileHandler ownerHandler = new OwnerFileHandler();
        PetFileHandler petHandler = new PetFileHandler();
        AppointmentFileHandler appointmentHandler =
                new AppointmentFileHandler();

        try {
            // Load owners first
            ArrayList<Owner> owners = ownerHandler.loadOwners();

            for (Owner owner : owners) {
                manager.addOwner(owner);
            }

            // Load pets after owners
            ArrayList<Pet> pets = petHandler.loadPets(owners);

            for (Pet pet : pets) {
                manager.addPet(pet);
            }

            // Load appointments after owners and pets
            ArrayList<Appointment> appointments =
                    appointmentHandler.loadAppointments(owners, pets);

            for (Appointment appointment : appointments) {
                manager.addAppointment(appointment);
            }

            System.out.println("PetCare data loaded successfully.");
            System.out.println("Owners: " + owners.size());
            System.out.println("Pets: " + pets.size());
            System.out.println("Appointments: " + appointments.size());

            // Start the console menu
            Scanner scanner = new Scanner(System.in);
            ConsoleMenu menu = new ConsoleMenu(manager, scanner);

            menu.start();

            // Save all records when the user exits
            System.out.println("\nSaving clinic data...");

            ownerHandler.saveOwners(manager.getAllOwners());
            petHandler.savePets(manager.getAllPets());
            appointmentHandler.saveAppointments(
                    manager.getAllAppointments()
            );

            System.out.println("All data saved successfully.");
            System.out.println("Thank you for using PetCare!");

        } catch (IOException | IllegalArgumentException
                 | IllegalStateException e) {
            System.out.println("Application error: " + e.getMessage());
        }
    }
}
