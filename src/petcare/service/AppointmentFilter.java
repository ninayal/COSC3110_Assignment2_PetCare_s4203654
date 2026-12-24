package petcare.service;

import petcare.exception.InvalidInputException;
import java.time.LocalDate;

/**
 * Search conditions for appointments. An empty condition is ignored.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentFilter {

    private String status;
    private String priority;
    private String species;
    private String ownerId;
    private LocalDate fromDate;
    private LocalDate toDate;

    public void setStatus(String value) {
        status = match(value, "Status",
                "Scheduled", "InTreatment", "Discharged");
    }

    public void setPriority(String value) {
        priority = match(value, "Priority",
                "Routine", "Urgent", "Emergency");
    }

    public void setSpecies(String value) {
        species = clean(value);
    }

    public void setOwnerId(String value) {
        String text = clean(value);

        if (text != null && !text.matches("o-[0-9]{7}")) {
            throw new InvalidInputException(
                    "Owner ID must be o- and 7 digits.");
        }
        ownerId = text;
    }

    // Both ends of the date range are included.
    public void setDateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidInputException(
                    "The start date is after the end date.");
        }
        fromDate = from;
        toDate = to;
    }

    public String getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public String getSpecies() {
        return species;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    // Accepts any letter case and returns the standard spelling.
    private String match(String value, String field, String... allowed) {
        String text = clean(value);

        if (text == null) {
            return null;
        }
        for (String option : allowed) {
            if (option.equalsIgnoreCase(text)) {
                return option;
            }
        }
        throw new InvalidInputException(
                field + " must be one of: " + String.join(", ", allowed));
    }
}
