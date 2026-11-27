
package petcare.persistence;

import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reading and writing appointment records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentFileHandler {
    private static final Path FILE_PATH = Path.of("data", "appointments.txt");

    // Load appointments from the file
    public ArrayList<Appointment> loadAppointments(
            List<Owner> owners, List<Pet> pets) throws IOException {

        if (owners == null || pets == null) {
            throw new IllegalArgumentException("Owner and pet lists cannot be null.");
        }

        ArrayList<Appointment> appointments = new ArrayList<>();

        if (!Files.exists(FILE_PATH)) {
            Files.createDirectories(FILE_PATH.getParent());
            Files.createFile(FILE_PATH);
            return appointments;
        }

        List<String> lines = Files.readAllLines(FILE_PATH, StandardCharsets.UTF_8);
        int lineNumber = 0;

        for (String line : lines) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] data = line.split("\\|", -1);

            if (data.length != 10) {
                System.out.println("Invalid appointment data at line " + lineNumber);
                continue;
            }

            try {
                String id = data[0].trim();
                String ownerId = data[2].trim();
                String microchipNumber = data[3].trim();

                // Check whether the owner exists
                boolean ownerExists = false;

                for (Owner owner : owners) {
                    if (owner.getId().equals(ownerId)) {
                        ownerExists = true;
                        break;
                    }
                }

                if (!ownerExists) {
                    System.out.println("Owner not found at line " + lineNumber);
                    continue;
                }

                // Find the pet linked to this appointment
                Pet linkedPet = null;

                for (Pet pet : pets) {
                    if (pet.getMicrochipNumber().equals(microchipNumber)) {
                        linkedPet = pet;
                        break;
                    }
                }

                if (linkedPet == null || !linkedPet.getOwnerId().equals(ownerId)) {
                    System.out.println("Invalid pet relationship at line " + lineNumber);
                    continue;
                }

                // Prevent duplicate appointment IDs
                boolean duplicate = false;

                for (Appointment existing : appointments) {
                    if (existing.getId().equals(id)) {
                        duplicate = true;
                        break;
                    }
                }

                if (duplicate) {
                    System.out.println("Duplicate appointment ID at line " + lineNumber);
                    continue;
                }

                // Parse appointment information
                LocalDateTime bookingDate = LocalDateTime.parse(data[1].trim());
                LocalDateTime appointmentDate = LocalDateTime.parse(data[4].trim());
                String priority = data[5].trim();
                double baseFee = Double.parseDouble(data[7].trim());
                double savedFee = Double.parseDouble(data[8].trim());

                // Create appointment and calculate its fee
                Appointment appointment = new Appointment(
                        id,
                        bookingDate,
                        ownerId,
                        microchipNumber,
                        appointmentDate,
                        priority,
                        baseFee
                );

                // Check wellness plan expiry date
                if (!appointmentDate.isBefore(
                        linkedPet.getWellnessPlanExpiryDate())) {
                    throw new IllegalArgumentException(
                            "Appointment must be before the wellness plan expiry date."
                    );
                }

                // Verify the saved fee against the calculated fee
                if (Math.abs(savedFee - appointment.getFee()) > 0.001) {
                    throw new IllegalArgumentException(
                            "Saved fee does not match the calculated fee."
                    );
                }

                // Restore attached documents
                String documentData = data[6].trim();

                if (!documentData.isEmpty() && !documentData.equals("-")) {
                    String[] documents = documentData.split(";", -1);

                    for (String document : documents) {
                        appointment.addDocument(document.trim());
                    }
                }

                // Restore appointment status
                String status = data[9].trim();

                if (status.equals("InTreatment")) {
                    appointment.updateStatus("InTreatment");
                } else if (status.equals("Discharged")) {
                    appointment.updateStatus("InTreatment");
                    appointment.updateStatus("Discharged");
                } else if (!status.equals("Scheduled")) {
                    throw new IllegalArgumentException("Invalid appointment status.");
                }

                appointments.add(appointment);

            } catch (RuntimeException e) {
                System.out.println(
                        "Invalid appointment at line " + lineNumber
                                + ": " + e.getMessage()
                );
            }
        }

        return appointments;
    }

    // Save appointments to the file
    public void saveAppointments(List<Appointment> appointments) throws IOException {
        if (appointments == null) {
            throw new IllegalArgumentException(
                    "Appointment list cannot be null."
            );
        }

        ArrayList<String> lines = new ArrayList<>();

        for (Appointment appointment : appointments) {
            if (appointment == null) {
                throw new IllegalArgumentException(
                        "Appointment cannot be null."
                );
            }

            // Save documents as a semicolon-separated list
            String documents = appointment.getDocuments().isEmpty()
                    ? "-"
                    : String.join(";", appointment.getDocuments());

            String line = appointment.getId() + "|"
                    + appointment.getBookingDate() + "|"
                    + appointment.getOwnerId() + "|"
                    + appointment.getMicrochipNumber() + "|"
                    + appointment.getAppointmentDate() + "|"
                    + appointment.getPriority() + "|"
                    + documents + "|"
                    + appointment.getBaseFee() + "|"
                    + appointment.getFee() + "|"
                    + appointment.getStatus();

            lines.add(line);
        }

        Files.createDirectories(FILE_PATH.getParent());

        Files.write(
                FILE_PATH,
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }
}
