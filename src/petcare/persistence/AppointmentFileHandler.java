package petcare.persistence;

import petcare.model.Appointment;
import petcare.model.AppointmentStatus;
import petcare.model.Priority;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Handles reading, validating and writing appointment records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentFileHandler {

    private final TextDataFile file;
    private final Consumer<Appointment> loadRules;

    // The business rules are passed in, so this class only handles the file.
    public AppointmentFileHandler(
            Consumer<Appointment> loadRules, Consumer<String> warnings) {
        this.file = new TextDataFile("appointments.txt", warnings);
        this.loadRules = loadRules;
    }

    // Loads appointment records from the text file.
    public ArrayList<Appointment> loadAppointments() throws IOException {
        ArrayList<Appointment> appointments = new ArrayList<>();
        Set<String> registeredIds = new HashSet<>();
        int lineNumber = 0;

        for (String line : file.readLines()) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            try {
                Appointment appointment = parseAppointment(line);

                if (!registeredIds.add(appointment.getId())) {
                    throw new IllegalArgumentException(
                            "Duplicate appointment ID.");
                }
                appointments.add(appointment);

            } catch (RuntimeException e) {
                file.reject(line, "Invalid appointment at line " + lineNumber
                        + ": " + e.getMessage());
            }
        }
        return appointments;
    }

    // Reads one appointment record and checks its details.
    // id|booking|owner|microchip|vet|date|priority|documents|base|fee|status
    private Appointment parseAppointment(String line) {
        String[] data = line.split("\\|", -1);

        if (data.length != 11) {
            throw new IllegalArgumentException("Wrong field count.");
        }

        Appointment appointment = new Appointment(
                data[0].trim(),
                LocalDateTime.parse(data[1].trim()),
                data[2].trim(),
                data[3].trim(),
                data[4].trim(),
                LocalDateTime.parse(data[5].trim()),
                Priority.fromLabel(data[6].trim()),
                Double.parseDouble(data[8].trim()),
                Double.parseDouble(data[9].trim())
        );

        restoreDocuments(appointment, data[7].trim());
        restoreStatus(appointment,
                AppointmentStatus.fromLabel(data[10].trim()));
        loadRules.accept(appointment);

        return appointment;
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

    // Restores the appointment's saved status. The saved fee is kept.
    private void restoreStatus(
            Appointment appointment, AppointmentStatus status) {
        if (status == AppointmentStatus.SCHEDULED) {
            return;
        }

        appointment.startTreatment();

        if (status == AppointmentStatus.DISCHARGED) {
            appointment.discharge(appointment.getFee());
        }
    }

    // Saves all appointments to the text file.
    public void saveAppointments(
            List<Appointment> appointments
    ) throws IOException {
        file.writeLines(appointments.stream().map(this::toLine).toList());
    }

    private String toLine(Appointment appointment) {
        String documents = appointment.getDocuments().isEmpty()
                ? "-"
                : String.join(";", appointment.getDocuments());

        return String.join("|",
                appointment.getId(),
                appointment.getBookingDate().toString(),
                appointment.getOwnerId(),
                appointment.getMicrochipNumber(),
                appointment.getAssignedVetId(),
                appointment.getAppointmentDate().toString(),
                appointment.getPriority().toString(),
                documents,
                plainNumber(appointment.getBaseFee()),
                plainNumber(appointment.getFee()),
                appointment.getStatus().toString());
    }

    // Writes large amounts as 10000000.0 instead of 1.0E7.
    private String plainNumber(double amount) {
        String text = BigDecimal.valueOf(amount).toPlainString();
        return text.contains(".") ? text : text + ".0";
    }
}
