package petcare.persistence;

import petcare.model.Appointment;
import petcare.model.AppointmentStatus;
import petcare.model.Priority;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.service.PricingService;

import java.io.IOException;
import java.math.BigDecimal;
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

    private final TextDataFile file = new TextDataFile("appointments.txt");
    private final PricingService pricing;

    public AppointmentFileHandler(PricingService pricing) {
        this.pricing = pricing;
    }

    // Loads appointment records from the text file.
    public ArrayList<Appointment> loadAppointments(
            List<Owner> owners,
            List<Pet> pets
    ) throws IOException {
        validateInputLists(owners, pets);

        ArrayList<Appointment> appointments = new ArrayList<>();
        Set<String> registeredIds = new HashSet<>();

        int lineNumber = 0;

        for (String line : file.readLines()) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] data = line.split("\\|", -1);

            if (data.length != 11) {
                file.reject(line,
                        "Invalid appointment data at line " + lineNumber);
                continue;
            }

            try {
                Appointment appointment =
                        parseAppointment(data, owners, pets);

                if (!registeredIds.add(appointment.getId())) {
                    file.reject(line,
                            "Duplicate appointment ID at line " + lineNumber);
                    continue;
                }

                appointments.add(appointment);

            } catch (RuntimeException e) {
                file.reject(line, "Invalid appointment at line " + lineNumber
                        + ": " + e.getMessage());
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
    // id|booking|owner|microchip|vet|date|priority|documents|base|fee|status
    private Appointment parseAppointment(
            String[] data,
            List<Owner> owners,
            List<Pet> pets
    ) {
        String ownerId = data[2].trim();
        String microchipNumber = data[3].trim();
        AppointmentStatus status =
                AppointmentStatus.fromLabel(data[10].trim());

        LocalDateTime appointmentDate =
                LocalDateTime.parse(data[5].trim());
        double baseFee = Double.parseDouble(data[8].trim());
        double savedFee = Double.parseDouble(data[9].trim());
        Priority priority = Priority.fromLabel(data[6].trim());
        boolean discharged = status == AppointmentStatus.DISCHARGED;

        Appointment appointment = new Appointment(
                data[0].trim(),
                LocalDateTime.parse(data[1].trim()),
                ownerId,
                microchipNumber,
                data[4].trim(),
                appointmentDate,
                priority,
                baseFee,
                pricing.getPriorityFee(baseFee, priority)
        );

        validateRelationships(owners, pets, ownerId, microchipNumber,
                appointmentDate, discharged);

        if (!pricing.isValidFee(savedFee, baseFee, priority, discharged)) {
            throw new IllegalArgumentException(
                    "Saved fee does not match the pricing rules.");
        }

        restoreDocuments(appointment, data[7].trim());
        restoreStatus(appointment, status, savedFee);

        return appointment;
    }

    // Past visits are kept even if the wellness plan date changed later.
    private void validateRelationships(
            List<Owner> owners,
            List<Pet> pets,
            String ownerId,
            String microchipNumber,
            LocalDateTime appointmentDate,
            boolean discharged
    ) {
        if (findOwner(owners, ownerId) == null) {
            throw new IllegalArgumentException(
                    "Appointment references a non-existent owner.");
        }

        Pet pet = findPet(pets, microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException(
                    "Appointment references a non-existent pet.");
        }

        if (!pet.getOwnerId().equals(ownerId)) {
            throw new IllegalArgumentException(
                    "Pet does not belong to the specified owner.");
        }

        if (!discharged && !appointmentDate.isBefore(
                pet.getWellnessPlanExpiryDate())) {
            throw new IllegalArgumentException(
                    "Appointment must be before the wellness plan expiry date.");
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
    private void restoreStatus(
            Appointment appointment, AppointmentStatus status,
            double savedFee) {
        if (status == AppointmentStatus.SCHEDULED) {
            return;
        }

        appointment.startTreatment();

        if (status == AppointmentStatus.DISCHARGED) {
            appointment.discharge(savedFee);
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
                    + appointment.getAssignedVetId() + "|"
                    + appointment.getAppointmentDate() + "|"
                    + appointment.getPriority() + "|"
                    + documents + "|"
                    + plainNumber(appointment.getBaseFee()) + "|"
                    + plainNumber(appointment.getFee()) + "|"
                    + appointment.getStatus();

            lines.add(line);
        }

        file.writeLines(lines);
    }

    // Writes large amounts as 10000000.0 instead of 1.0E7.
    private String plainNumber(double amount) {
        String text = BigDecimal.valueOf(amount).toPlainString();
        return text.contains(".") ? text : text + ".0";
    }

    // Finds an owner using their ID.
    private Owner findOwner(List<Owner> owners, String ownerId) {
        for (Owner owner : owners) {
            if (owner.getOwnerId().equals(ownerId)) {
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
