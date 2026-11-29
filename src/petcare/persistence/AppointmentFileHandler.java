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

    private static final String SCHEDULED = "Scheduled";
    private static final String IN_TREATMENT = "InTreatment";
    private static final String DISCHARGED = "Discharged";

    /**
     * Loads appointment records from the local text file.
     *
     * @param owners existing owners
     * @param pets   existing pets
     * @return successfully loaded appointments
     * @throws IOException if the file cannot be read or created
     */
    public ArrayList<Appointment> loadAppointments(List<Owner> owners, List<Pet> pets) throws IOException {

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
                Appointment appointment = parseAppointment(data, owners, pets);

                if (findAppointment(appointments, appointment.getId()) != null) {

                    System.out.println("Duplicate appointment ID at line " + lineNumber);

                    continue;
                }

                appointments.add(appointment);

            } catch (RuntimeException e) {

                System.out.println("Invalid appointment at line " + lineNumber + ": " + e.getMessage());
            }
        }

        return appointments;
    }

    /**
     * Parses and validates one appointment record.
     *
     * @param data   appointment fields
     * @param owners existing owners
     * @param pets   existing pets
     * @return validated appointment
     */
    private Appointment parseAppointment(String[] data, List<Owner> owners, List<Pet> pets) {

        String id = data[0].trim();
        String ownerId = data[2].trim();
        String microchipNumber = data[3].trim();
        String priority = data[5].trim();
        String documentData = data[6].trim();
        String status = data[9].trim();

        validateStatus(status);

        LocalDateTime bookingDate = LocalDateTime.parse(data[1].trim());

        LocalDateTime appointmentDate = LocalDateTime.parse(data[4].trim());

        double baseFee = Double.parseDouble(data[7].trim());

        double savedFee = Double.parseDouble(data[8].trim());

        if (!Double.isFinite(savedFee)) {
            throw new IllegalArgumentException("Saved fee must be a finite number.");
        }

        // Construct appointment and apply model validation.
        Appointment appointment = new Appointment(id, bookingDate, ownerId, microchipNumber, appointmentDate, priority, baseFee);

        // Validate relationships according to appointment status.
        if (DISCHARGED.equals(status)) {

            validateHistoricalRelationships(pets, ownerId, microchipNumber, appointmentDate);

        } else {

            validateActiveRelationships(owners, pets, ownerId, microchipNumber, appointmentDate);
        }

        validateSavedFee(savedFee, appointment.getFee());

        restoreDocuments(appointment, documentData);

        restoreStatus(appointment, status);

        return appointment;
    }

    /**
     * Validates relationships for active appointments.
     * <p>
     * Active appointments must reference an existing owner
     * and pet with a valid wellness plan.
     *
     * @param owners          existing owners
     * @param pets            existing pets
     * @param ownerId         appointment owner ID
     * @param microchipNumber appointment pet microchip
     * @param appointmentDate appointment date
     */
    private void validateActiveRelationships(List<Owner> owners, List<Pet> pets, String ownerId, String microchipNumber, LocalDateTime appointmentDate) {

        Owner owner = findOwner(owners, ownerId);

        if (owner == null) {
            throw new IllegalArgumentException("Appointment references a non-existent owner.");
        }

        Pet pet = findPet(pets, microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException("Appointment references a non-existent pet.");
        }

        validatePetRelationship(pet, ownerId, appointmentDate);
    }

    /**
     * Validates relationships for discharged historical appointments.
     * <p>
     * Historical appointments are retained even if their owner
     * or pet has subsequently been removed.
     * <p>
     * If the pet still exists, its owner relationship and
     * wellness plan expiry must remain valid.
     *
     * @param pets            existing pets
     * @param ownerId         appointment owner ID
     * @param microchipNumber appointment pet microchip
     * @param appointmentDate appointment date
     */
    private void validateHistoricalRelationships(List<Pet> pets, String ownerId, String microchipNumber, LocalDateTime appointmentDate) {

        Pet pet = findPet(pets, microchipNumber);

        if (pet == null) {
            return;
        }

        validatePetRelationship(pet, ownerId, appointmentDate);
    }

    /**
     * Validates the relationship between a pet and an appointment.
     *
     * @param pet             associated pet
     * @param ownerId         appointment owner ID
     * @param appointmentDate appointment date
     */
    private void validatePetRelationship(Pet pet, String ownerId, LocalDateTime appointmentDate) {

        if (!pet.getOwnerId().equals(ownerId)) {
            throw new IllegalArgumentException("Pet does not belong to the specified owner.");
        }

        if (!appointmentDate.isBefore(pet.getWellnessPlanExpiryDate())) {

            throw new IllegalArgumentException("Appointment must be before the wellness plan expiry date.");
        }
    }

    /**
     * Verifies that the saved fee matches the calculated fee.
     *
     * @param savedFee      fee stored in the file
     * @param calculatedFee calculated appointment fee
     */
    private void validateSavedFee(double savedFee, double calculatedFee) {

        if (Math.abs(savedFee - calculatedFee) > 0.001) {
            throw new IllegalArgumentException("Saved fee does not match the calculated fee.");
        }
    }

    /**
     * Restores attached PDF document filenames.
     *
     * @param appointment  appointment to update
     * @param documentData stored document filenames
     */
    private void restoreDocuments(Appointment appointment, String documentData) {

        if (documentData.isEmpty() || documentData.equals("-")) {
            return;
        }

        String[] documents = documentData.split(";", -1);

        for (String document : documents) {
            appointment.addDocument(document.trim());
        }
    }

    /**
     * Restores the original appointment status.
     *
     * @param appointment appointment to update
     * @param status      stored status
     */
    private void restoreStatus(Appointment appointment, String status) {

        if (SCHEDULED.equals(status)) {
            return;
        }

        appointment.updateStatus(IN_TREATMENT);

        if (DISCHARGED.equals(status)) {
            appointment.updateStatus(DISCHARGED);
        }
    }

    /**
     * Validates an appointment status.
     *
     * @param status status to validate
     */
    private void validateStatus(String status) {

        if (!SCHEDULED.equals(status) && !IN_TREATMENT.equals(status) && !DISCHARGED.equals(status)) {

            throw new IllegalArgumentException("Invalid appointment status.");
        }
    }

    /**
     * Saves all appointment records to the local text file.
     *
     * @param appointments appointments to save
     * @throws IOException if the file cannot be written
     */
    public void saveAppointments(List<Appointment> appointments) throws IOException {

        if (appointments == null) {
            throw new IllegalArgumentException("Appointment list cannot be null.");
        }

        ArrayList<String> lines = new ArrayList<>();

        for (Appointment appointment : appointments) {

            if (appointment == null) {
                throw new IllegalArgumentException("Appointment cannot be null.");
            }

            String documents = appointment.getDocuments().isEmpty() ? "-" : String.join(";", appointment.getDocuments());

            String line = appointment.getId() + "|" + appointment.getBookingDate() + "|" + appointment.getOwnerId() + "|" + appointment.getMicrochipNumber() + "|" + appointment.getAppointmentDate() + "|" + appointment.getPriority() + "|" + documents + "|" + appointment.getBaseFee() + "|" + appointment.getFee() + "|" + appointment.getStatus();

            lines.add(line);
        }

        Files.createDirectories(FILE_PATH.getParent());

        Files.write(FILE_PATH, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }

    // ==============================
    // PRIVATE HELPER METHODS
    // ==============================

    private Owner findOwner(List<Owner> owners, String ownerId) {

        for (Owner owner : owners) {

            if (owner.getId().equals(ownerId)) {
                return owner;
            }
        }

        return null;
    }

    private Pet findPet(List<Pet> pets, String microchipNumber) {

        for (Pet pet : pets) {

            if (pet.getMicrochipNumber().equals(microchipNumber)) {
                return pet;
            }
        }

        return null;
    }

    private Appointment findAppointment(List<Appointment> appointments, String appointmentId) {

        for (Appointment appointment : appointments) {

            if (appointment.getId().equals(appointmentId)) {
                return appointment;
            }
        }

        return null;
    }
}
