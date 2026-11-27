package petcare.app;
import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.persistence.OwnerFileHandler;
import petcare.persistence.PetFileHandler;
import petcare.persistence.AppointmentFileHandler;
import java.io.IOException;
import java.util.ArrayList;
/**
 * Tests appointment file operations.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentFileHandlerTest {
    public static void main(String[] args) {
        OwnerFileHandler ownerHandler = new OwnerFileHandler();
        PetFileHandler petHandler = new PetFileHandler();
        AppointmentFileHandler appointmentHandler = new AppointmentFileHandler();

        try {
            // Load owners and pets first
            ArrayList<Owner> owners = ownerHandler.loadOwners();
            ArrayList<Pet> pets = petHandler.loadPets(owners);

            // Load appointments
            System.out.println("===== LOAD APPOINTMENTS =====");

            ArrayList<Appointment> appointments =
                    appointmentHandler.loadAppointments(owners, pets);

            System.out.println("Total appointments: " + appointments.size());

            for (Appointment appointment : appointments) {
                System.out.println(
                        appointment.getId() + " | "
                                + appointment.getPriority() + " | "
                                + appointment.getFee() + " | "
                                + appointment.getStatus()
                );
            }

            // Check appointment priorities and fees
            System.out.println("\n===== VERIFY PRIORITIES AND FEES =====");

            for (Appointment appointment : appointments) {
                double expectedFee;

                switch (appointment.getPriority()) {
                    case "Routine":
                        expectedFee = appointment.getBaseFee();
                        break;
                    case "Urgent":
                        expectedFee = appointment.getBaseFee() * 1.25;
                        break;
                    case "Emergency":
                        expectedFee = appointment.getBaseFee() * 1.50;
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid priority.");
                }

                if (Math.abs(appointment.getFee() - expectedFee) < 0.001) {
                    System.out.println("PASSED: " + appointment.getId());
                } else {
                    throw new AssertionError(
                            "Incorrect fee: " + appointment.getId()
                    );
                }
            }

            // Save appointments
            System.out.println("\n===== SAVE APPOINTMENTS =====");

            appointmentHandler.saveAppointments(appointments);
            System.out.println("Appointments saved successfully.");

            // Load saved data again
            System.out.println("\n===== VERIFY SAVED DATA =====");

            ArrayList<Appointment> savedAppointments =
                    appointmentHandler.loadAppointments(owners, pets);

            if (savedAppointments.size() != appointments.size()) {
                throw new AssertionError("Appointment count does not match.");
            }

            System.out.println("PASSED: Appointment count is correct.");

            // Verify status, priority, documents and fee
            for (int i = 0; i < appointments.size(); i++) {
                Appointment original = appointments.get(i);
                Appointment saved = savedAppointments.get(i);

                if (!original.getStatus().equals(saved.getStatus())
                        || !original.getPriority().equals(saved.getPriority())
                        || !original.getDocuments().equals(saved.getDocuments())
                        || original.getFee() != saved.getFee()) {

                    throw new AssertionError(
                            "Appointment data does not match: " + original.getId()
                    );
                }
            }

            System.out.println("PASSED: Status restored correctly.");
            System.out.println("PASSED: Priority restored correctly.");
            System.out.println("PASSED: Documents restored correctly.");
            System.out.println("PASSED: Fees restored correctly.");
            System.out.println("Total saved appointments: "
                    + savedAppointments.size());

            System.out.println("\n==================================");
            System.out.println("APPOINTMENT FILE TESTS COMPLETED");
            System.out.println("==================================");

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}