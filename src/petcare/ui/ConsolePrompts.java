package petcare.ui;

import petcare.exception.InvalidInputException;
import petcare.exception.PetCareException;
import petcare.model.InputRules;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.function.Function;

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

    // A question in the usual prompt style.
    String ask(String question) {
        return readInput(ConsoleColors.prompt(question));
    }

    // Reads a date and reports an error if the format is incorrect.
    LocalDateTime readDate(String prompt) {
        return parseDateTime(readInput(prompt));
    }

    // A space between the date and the time is accepted as well as T.
    static LocalDateTime parseDateTime(String value) {
        try {
            return LocalDateTime.parse(value.replaceFirst(
                    "^(\\d{4}-\\d{2}-\\d{2}) +", "$1T"));
        } catch (DateTimeParseException e) {
            throw new InvalidInputException(
                    "Invalid date format. Use yyyy-MM-ddTHH:mm.");
        }
    }

    // Reads a date without a time. Returns null if left blank.
    LocalDate readDay(String prompt) {
        String value = ask(prompt);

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

    // Only plain amounts are accepted, such as 500000 or 250000.50.
    double readFee() {
        String value = ask("Enter base fee (VND): ");

        if (!value.matches("-?[0-9]+(\\.[0-9]{1,2})?")) {
            throw new InvalidInputException(
                    "Base fee must be a plain number, e.g. 500000.");
        }
        return Double.parseDouble(value);
    }

    // Asks the user to confirm before deactivating a record.
    boolean confirmDeletion() {
        return readYesNo("Confirm deactivation? (Y/N): ");
    }

    boolean readYesNo(String question) {
        return readUntilValid(question, answer -> {
            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("N")) {
                return false;
            }
            throw new InvalidInputException("Please enter Y or N.");
        });
    }

    // Keeps asking until the text can be saved to a data file.
    String readText(String question, String fieldName) {
        return readUntilValid(question,
                value -> InputRules.requireText(value, fieldName));
    }

    // Asks again until the answer is accepted. Typing "cancel", or running
    // out of input, stops the whole form instead of looping.
    <T> T readUntilValid(String question, Function<String, T> parser) {
        while (true) {
            String answer = ask(question);

            if (endOfInput || answer.equalsIgnoreCase("cancel")) {
                throw new InputCancelledException();
            }
            try {
                return parser.apply(answer);
            } catch (PetCareException | IllegalArgumentException e) {
                displayError(e);
            }
        }
    }

    // Lists the values with numbers and returns the one chosen.
    <T> T readChoice(T[] values, String question) {
        for (int i = 0; i < values.length; i++) {
            System.out.println("  " + ConsoleColors.option(
                    "[" + (i + 1) + "]", values[i].toString()));
        }

        String choice = ask(question);

        for (int i = 0; i < values.length; i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                return values[i];
            }
        }
        throw new InvalidInputException(
                "Please choose a number from 1 to " + values.length + ".");
    }

    // Shows a message when the menu choice is not valid.
    void displayInvalidChoice() {
        System.out.println(
                ConsoleColors.error(
                        "Invalid choice. Enter a number from the menu.")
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
