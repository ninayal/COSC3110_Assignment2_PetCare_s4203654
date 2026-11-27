package petcare.app;
import petcare.manager.ClinicManager;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Appointment;
import petcare.persistence.OwnerFileHandler;
import petcare.persistence.PetFileHandler;
import petcare.persistence.AppointmentFileHandler;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
/**
 * Tests integration between file handlers and ClinicManager.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class FilePersistenceIntegrationTest {
    public static void main(String[] args) {
        ClinicManager manager = new ClinicManager();

        OwnerFileHandler ownerHandler = new OwnerFileHandler();
        PetFileHandler petHandler = new PetFileHandler();
        AppointmentFileHandler appointmentHandler =
                new AppointmentFileHandler();

        // Fixed date for consistent testing
        LocalDateTime testDate =
                LocalDateTime.of(2026, 11, 27, 9, 0);

        try {
            // Load owners
            ArrayList<Owner> owners = ownerHandler.loadOwners();

            for (Owner owner : owners) {
                manager.addOwner(owner);
            }

            // Load pets
            ArrayList<Pet> pets = petHandler.loadPets(owners);

            for (Pet pet : pets) {
                manager.addPet(pet);
            }

            // Load appointments
            ArrayList<Appointment> appointments =
                    appointmentHandler.loadAppointments(owners, pets);

            for (Appointment appointment : appointments) {
                manager.addAppointment(appointment);
            }

            // Verify loaded records
            System.out.println("===== DATA INTEGRATION =====");
            System.out.println("Owners: " + manager.getAllOwners().size());
            System.out.println("Pets: " + manager.getAllPets().size());
            System.out.println("Appointments: "
                    + manager.getAllAppointments().size());

            // Verify triage queue
            System.out.println("\n===== TRIAGE QUEUE =====");

            int activeAppointments = manager.getTriageQueue().size();

            System.out.println("Active appointments: "
                    + activeAppointments);

            // Verify wellness plan alerts
            System.out.println("\n===== WELLNESS PLAN ALERTS =====");

            int expiringPets =
                    manager.getPetsExpiringWithin30Days(testDate).size();

            int expiredPets =
                    manager.getExpiredPets(testDate).size();

            System.out.println("Expiring soon: " + expiringPets);
            System.out.println("Expired: " + expiredPets);

            // Final verification
            boolean passed =
                    manager.getAllOwners().size() == 15
                            && manager.getAllPets().size() == 15
                            && manager.getAllAppointments().size() == 15
                            && activeAppointments == 13
                            && expiringPets == 2
                            && expiredPets == 1;

            System.out.println();

            if (passed) {
                System.out.println(
                        "PASSED: All integration tests completed."
                );
            } else {
                System.out.println(
                        "FAILED: Some integration tests did not pass."
                );
            }

        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Integration error: " + e.getMessage());
        }
    }
}
