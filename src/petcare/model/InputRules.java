package petcare.model;

import petcare.exception.InvalidInputException;

/**
 * The format rules for IDs and text fields, kept in one place.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public final class InputRules {

    private InputRules() {
    }

    public static String requireUserId(String value) {
        return requireFormat(value, "u-[0-9]{5}",
                "User ID must be u- and 5 digits.");
    }

    public static String requireStaffId(String value) {
        return requireFormat(value, "s-[0-9]{5}",
                "Staff ID must be s- and 5 digits.");
    }

    public static String requireOwnerId(String value) {
        return requireFormat(value, "o-[0-9]{7}",
                "Owner ID must be o- and 7 digits.");
    }

    public static String requireAppointmentId(String value) {
        return requireFormat(value, "a-[0-9]{10}",
                "Appointment ID must be a- and 10 digits.");
    }

    public static String requireMicrochip(String value) {
        return requireFormat(value, "[0-9]{10}",
                "Microchip number must contain exactly 10 digits.");
    }

    public static String requirePhone(String value) {
        return requireFormat(value, "[0-9]{10}",
                "Phone number must contain exactly 10 digits.");
    }

    public static String requireEmail(String value) {
        return requireFormat(value, "[^@\\s]+@[^@\\s]+",
                "Email must have one @ with text on both sides.");
    }

    // Rejects blank text and the characters used as file separators.
    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
        if (value.contains("|") || value.contains(";")
                || value.contains("\n") || value.contains("\r")) {
            throw new InvalidInputException(
                    fieldName + " cannot contain | ; or line breaks.");
        }
        return value.trim();
    }

    private static String requireFormat(
            String value, String pattern, String message) {
        if (value == null || !value.matches(pattern)) {
            throw new InvalidInputException(message);
        }
        return value;
    }
}
