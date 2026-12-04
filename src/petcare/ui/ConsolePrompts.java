package petcare.ui;

/**
 * Shared console input and feedback helpers.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

final class ConsolePrompts {
    private final Scanner scanner;
    private boolean endOfInput;

    ConsolePrompts(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null.");
        }
        this.scanner = scanner;
    }

    String readInput(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            endOfInput = true;
            return "";
        }
        return scanner.nextLine().trim();
    }

    boolean isEndOfInput() {
        return endOfInput;
    }

    LocalDateTime readDate(String prompt) {
        String value = readInput(prompt);
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date format. Use yyyy-MM-ddTHH:mm."
            );
        }
    }

    double readPositiveFee() {
        String value = readInput("Enter base fee: ");
        try {
            double fee = Double.parseDouble(value);
            if (!Double.isFinite(fee) || fee <= 0) {
                throw new IllegalArgumentException(
                        "Base fee must be a positive finite number."
                );
            }
            return fee;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Base fee must be a valid number."
            );
        }
    }

    boolean confirmDeletion() {
        while (true) {
            String answer = readInput("Confirm deletion? (Y/N): ");
            if (answer.equalsIgnoreCase("Y")) return true;
            if (answer.equalsIgnoreCase("N")) return false;
            System.out.println("Please enter Y or N.");
        }
    }

    String readNonBlankText(String prompt, String fieldName) {
        while (true) {
            String value = readInput(prompt);
            if (value.isBlank()) {
                System.out.println("Error: " + fieldName + " cannot be empty.");
            } else if (value.contains("|") || value.contains("\n")
                    || value.contains("\r")) {
                System.out.println(
                        "Error: " + fieldName + " contains invalid characters."
                );
            } else {
                return value;
            }
        }
    }

    LocalDateTime readDateWithRetry(String prompt) {
        while (true) {
            String value = readInput(prompt);
            try {
                return LocalDateTime.parse(value);
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Error: Invalid date format. Use yyyy-MM-ddTHH:mm."
                );
            }
        }
    }

    void displayInvalidChoice() {
        System.out.println("Invalid choice. Please try again.");
    }

    void displayError(IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
    }
}
