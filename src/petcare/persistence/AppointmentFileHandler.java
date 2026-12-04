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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Handles reading, validating and writing appointment records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentFileHandler {

    private static final Path FILE_PATH =
            Path.of("data", "appointments.txt");

    private static final String SCHEDULED = "Scheduled";
    private static final String IN_TREATMENT = "InTreatment";
    private static final String DISCHARGED = "Discharged";

    // Loads appointment records from the text file.
    public ArrayList<Appointment> loadAppointments(
            List<Owner> owners,
            List<Pet> pets
    ) throws IOException {
        validateInputLists(owners, pets);

        ArrayList<Appointment> appointments = new ArrayList<>();
        Set<String> registeredIds = new HashSet<>();

        if (!Files.exists(FILE_PATH)) {
            Files.createDirectories(FILE_PATH.getParent());
            Files.createFile(FILE_PATH);
            return appointments;
        }

        List<String> lines = Files.readAllLines(
                FILE_PATH, StandardCharsets.UTF_8
        );

        int lineNumber = 0;

        for (String line : lines) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] data = line.split("\\|", -1);

            if (data.length != 10) {
                System.out.println(
                        "Invalid appointment data at line " + lineNumber
                );
                continue;
            }

            try {
                Appointment appointment =
                        parseAppointment(data, owners, pets);

                if (!registeredIds.add(appointment.getId())) {
                    System.out.println(
                            "Duplicate appointment ID at line " + lineNumber
                    );
                    continue;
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

    // Checks that the owner and pet lists contain valid records.
    private void validateInputLists(
            List<Owner> owners,
            List<Pet> pets
    ) {
        if (owners == null || pets == null) {
            throw new IllegalArgumentException(
                    "Owner and pet lists cannot be null."
            );
        }

        for (Owner owner : owners) {
            if (owner == null) {
                throw new IllegalArgumentException(
                        "Owner list cannot contain null records."
                );
            }
        }

        for (Pet pet : pets) {
            if (pet == null) {
                throw new IllegalArgumentException(
                        "Pet list cannot contain null records."
                );
            }
        }
    }

    // Reads one appointment record and checks its details.
    private Appointment parseAppointment(
            String[] data,
            List<Owner> owners,
            List<Pet> pets
    ) {
        String id = data[0].trim();
        String ownerId = data[2].trim();
        String microchipNumber = data[3].trim();
        String priority = data[5].trim();
        String documentData = data[6].trim();
        String status = data[9].trim();

        validateStatus(status);

        LocalDateTime bookingDate =
                LocalDateTime.parse(data[1].trim());

        LocalDateTime appointmentDate =
                LocalDateTime.parse(data[4].trim());

        double baseFee = Double.parseDouble(data[7].trim());
        double savedFee = Double.parseDouble(data[8].trim());

        if (!Double.isFinite(savedFee)) {
            throw new IllegalArgumentException(
                    "Saved fee must be a finite number."
            );
        }

        Appointment appointment = new Appointment(
                id,
                bookingDate,
                ownerId,
                microchipNumber,
                appointmentDate,
                priority,
                baseFee
        );

        if (DISCHARGED.equals(status)) {
            validateHistoricalRelationships(
                    pets, ownerId, microchipNumber, appointmentDate
            );
        } else {
            validateActiveRelationships(
                    owners, pets, ownerId, microchipNumber, appointmentDate
            );
        }

        validateSavedFee(savedFee, appointment.getFee());
        restoreDocuments(appointment, documentData);
        restoreStatus(appointment, status);

        return appointment;
    }

    // Checks the owner and pet for an active appointment.
    private void validateActiveRelationships(
            List<Owner> owners,
            List<Pet> pets,
            String ownerId,
            String microchipNumber,
            LocalDateTime appointmentDate
    ) {
        Owner owner = findOwner(owners, ownerId);

        if (owner == null) {
            throw new IllegalArgumentException(
                    "Appointment references a non-existent owner."
            );
        }

        Pet pet = findPet(pets, microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException(
                    "Appointment references a non-existent pet."
            );
        }

        validatePetRelationship(pet, ownerId, appointmentDate);
    }

    // Checks a discharged appointment using the available pet record.
    private void validateHistoricalRelationships(
            List<Pet> pets,
            String ownerId,
            String microchipNumber,
            LocalDateTime appointmentDate
    ) {
        Pet pet = findPet(pets, microchipNumber);

        if (pet == null) {
            return;
        }

        validatePetRelationship(pet, ownerId, appointmentDate);
    }

    // Checks that the pet belongs to the owner and the appointment
    // is before the wellness plan expiry date.
    private void validatePetRelationship(
            Pet pet,
            String ownerId,
            LocalDateTime appointmentDate
    ) {
        if (!pet.getOwnerId().equals(ownerId)) {
            throw new IllegalArgumentException(
                    "Pet does not belong to the specified owner."
            );
        }

        if (!appointmentDate.isBefore(
                pet.getWellnessPlanExpiryDate())) {
            throw new IllegalArgumentException(
                    "Appointment must be before the wellness plan expiry date."
            );
        }
    }

    // Checks that the saved fee matches the calculated fee.
    private void validateSavedFee(
            double savedFee,
            double calculatedFee
    ) {
        if (Math.abs(savedFee - calculatedFee) > 0.001) {
            throw new IllegalArgumentException(
                    "Saved fee does not match the calculated fee."
            );
        }
    }

    // Restores the PDF documents attached to an appointment.
    private void restoreDocuments(
            Appointment appointment,
            String documentData
    ) {
        if (documentData.isEmpty() || documentData.equals("-")) {
            return;
        }

        String[] documents = documentData.split(";", -1);

        for (String document : documents) {
            appointment.addDocument(document.trim());
        }
    }

    // Restores the appointment's saved status.
    private void restoreStatus(Appointment appointment, String status) {
        if (SCHEDULED.equals(status)) {
            return;
        }

        appointment.updateStatus(IN_TREATMENT);

        if (DISCHARGED.equals(status)) {
            appointment.updateStatus(DISCHARGED);
        }
    }

    // Checks that the appointment status is valid.
    private void validateStatus(String status) {
        if (!SCHEDULED.equals(status)
                && !IN_TREATMENT.equals(status)
                && !DISCHARGED.equals(status)) {
            throw new IllegalArgumentException(
                    "Invalid appointment status."
            );
        }
    }

    // Saves all appointments to the text file.
    public void saveAppointments(
            List<Appointment> appointments
    ) throws IOException {
        if (appointments == null) {
            throw new IllegalArgumentException(
                    "Appointment list cannot be null."
            );
        }

        ArrayList<String> lines = new ArrayList<>();
        Set<String> registeredIds = new HashSet<>();

        for (Appointment appointment : appointments) {
            if (appointment == null) {
                throw new IllegalArgumentException(
                        "Appointment cannot be null."
                );
            }

            if (!registeredIds.add(appointment.getId())) {
                throw new IllegalArgumentException(
                        "Duplicate appointment ID: " + appointment.getId()
                );
            }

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

    // Finds an owner using their ID.
    private Owner findOwner(List<Owner> owners, String ownerId) {
        for (Owner owner : owners) {
            if (owner.getId().equals(ownerId)) {
                return owner;
            }
        }

        return null;
    }

    // Finds a pet using its microchip number.
    private Pet findPet(List<Pet> pets, String microchipNumber) {
        for (Pet pet : pets) {
            if (pet.getMicrochipNumber().equals(microchipNumber)) {
                return pet;
            }
        }

        return null;
    }
}
