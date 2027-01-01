package petcare.service;

import petcare.exception.InvalidInputException;
import petcare.model.AppointmentStatus;
import petcare.model.InputRules;
import petcare.model.Priority;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Search conditions for appointments. An empty condition is ignored.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentFilter {

    private AppointmentStatus status;
    private Priority priority;
    private String species;
    private String ownerId;
    private LocalDate fromDate;
    private LocalDate toDate;

    public void setStatus(String value) {
        status = match(value, "Status", AppointmentStatus.values());
    }

    public void setPriority(String value) {
        priority = match(value, "Priority", Priority.values());
    }

    public void setSpecies(String value) {
        species = clean(value);
    }

    public void setOwnerId(String value) {
        String text = clean(value);
        ownerId = text == null ? null : InputRules.requireOwnerId(text);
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

    public AppointmentStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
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

    // Values are case-sensitive, the same as everywhere else.
    private <T> T match(String value, String field, T[] allowed) {
        String text = clean(value);

        if (text == null) {
            return null;
        }
        for (T option : allowed) {
            if (option.toString().equals(text)) {
                return option;
            }
        }
        throw new InvalidInputException(field + " must be one of: "
                + Arrays.stream(allowed).map(String::valueOf)
                .collect(Collectors.joining(", ")));
    }
}
