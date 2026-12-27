package petcare.ui;

import petcare.exception.InvalidInputException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Handles common input and messages used by the console menus.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class ConsolePrompts {

    private final Scanner scanner;
    private boolean endOfInput;

    ConsolePrompts(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null.");
        }

        this.scanner = scanner;
    }

    // Reads a line from the user and removes extra spaces.
    String readInput(String prompt) {
        System.out.print(prompt);

        if (!scanner.hasNextLine()) {
            endOfInput = true;
            return "";
        }

        return scanner.nextLine().trim();
    }

    // Checks whether there is no more input to read.
    boolean isEndOfInput() {
        return endOfInput;
    }

    // Reads a date and reports an error if the format is incorrect.
    LocalDateTime readDate(String prompt) {
        String value = readInput(prompt);

        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException(
                    "Invalid date format. Use yyyy-MM-ddTHH:mm."
            );
        }
    }

    // Reads a date without a time. Returns null if left blank.
    LocalDate readDay(String prompt) {
        String value = readInput(ConsoleColors.prompt(prompt));

        if (value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException(
                    "Invalid date format. Use yyyy-MM-dd.");
        }
    }

    // Reads the base fee. The amount is checked when the booking is made.
    double readFee() {
        String value = readInput(
                ConsoleColors.prompt("Enter base fee: ")
        );

        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(
                    "Base fee must be a valid number."
            );
        }
    }

    // Asks the user to confirm before deleting a record.
    boolean confirmDeletion() {
        while (true) {
            String answer = readInput(
                    ConsoleColors.prompt("Confirm deactivation? (Y/N): ")
            );

            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println(
                    ConsoleColors.warning("Please enter Y or N.")
            );
        }
    }

    // Keeps asking until the user enters non-empty text.
    String readNonBlankText(String prompt, String fieldName) {
        while (true) {
            String value = readInput(prompt);

            if (value.isBlank()) {
                System.out.println(
                        ConsoleColors.error(
                                fieldName + " cannot be empty."
                        )
                );
            } else if (value.contains("|") || value.contains("\n")
                    || value.contains("\r")) {
                System.out.println(
                        ConsoleColors.error(
                                fieldName + " contains invalid characters."
                        )
                );
            } else {
                return value;
            }
        }
    }

    // Keeps asking until the user enters a valid date.
    LocalDateTime readDateWithRetry(String prompt) {
        while (true) {
            String value = readInput(prompt);

            try {
                return LocalDateTime.parse(value);
            } catch (DateTimeParseException e) {
                System.out.println(
                        ConsoleColors.error(
                                "Invalid date format. Use yyyy-MM-ddTHH:mm."
                        )
                );
            }
        }
    }

    // Lists the values with numbers. Returns null for any other answer.
    <T> T readChoice(T[] values, String question) {
        for (int i = 0; i < values.length; i++) {
            System.out.println(ConsoleColors.option(
                    (i + 1) + ".", values[i].toString()));
        }

        String choice = readInput(ConsoleColors.prompt(question));

        for (int i = 0; i < values.length; i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                return values[i];
            }
        }
        return null;
    }

    // Shows a message when the menu choice is not valid.
    void displayInvalidChoice() {
        System.out.println(
                ConsoleColors.error("Invalid choice. Please try again.")
        );
    }

    // Shows an error message returned by input checking or the manager.
    void displayError(RuntimeException e) {
        System.out.println(
                ConsoleColors.error(
                        e.getClass().getSimpleName() + ": " + e.getMessage())
        );
    }
}
