package petcare.ui;

/**
 * Stores the colours used in the PetCare console menus.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class ConsoleColors {

    private static final String RESET_CODE = "\u001B[0m";

    // Colours are on by default unless the user or terminal disables them.
    private static final boolean COLOURS_ENABLED =
            !Boolean.getBoolean("petcare.noColor")
                    && System.getenv("NO_COLOR") == null
                    && !"dumb".equalsIgnoreCase(System.getenv("TERM"));

    // Main PetCare colours: pastel pink and cream.
    private static final String PINK = "\u001B[38;5;218m";
    static final String CREAM = "\u001B[38;5;230m";

    // Other colours used for different messages and information.
    private static final String LAVENDER = "\u001B[38;5;183m";
    private static final String GREY = "\u001B[38;5;245m";
    static final String SAGE = "\u001B[38;5;151m";
    static final String PEACH = "\u001B[38;5;215m";
    static final String RED = "\u001B[38;5;203m";
    static final String WHITE = "\u001B[38;5;255m";

    // Prevents this class from being created as an object.
    private ConsoleColors() {
    }

    // Adds a colour to the text and resets it afterwards.
    static String colour(String text, String colour) {
        if (!COLOURS_ENABLED || colour == null || colour.isEmpty()) {
            return text;
        }

        return colour + text + RESET_CODE;
    }

    // Uses cream for the application title.
    static String title(String text) {
        return colour(text, CREAM);
    }

    // Uses pink for menu headings.
    static String heading(String text) {
        return colour(text, PINK);
    }

    // Shows the option number and its name in different colours.
    static String option(String number, String text) {
        return colour(number, CREAM) + " " + colour(text, WHITE);
    }

    // Uses grey for extra information under menu options.
    static String description(String text) {
        return colour(text, GREY);
    }

    // Uses lavender for input instructions.
    static String prompt(String text) {
        return colour(text, LAVENDER);
    }

    // Shows a successful action in sage green.
    static String success(String text) {
        return colour("[SUCCESS] " + text, SAGE);
    }

    // Shows warnings in peach.
    static String warning(String text) {
        return colour("[WARNING] " + text, PEACH);
    }

    // Shows errors in red.
    static String error(String text) {
        return colour("[ERROR] " + text, RED);
    }

    // Uses pink for menu divider lines.
    static String divider(String text) {
        return colour(text, PINK);
    }
}
