package petcare.ui;

/**
 * Stores the colours used in the PetCare console menus.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public final class ConsoleColors {

    private static final String RESET_CODE = "\u001B[0m";

    // Colours are on by default unless the user or terminal disables them.
    private static boolean coloursEnabled =
            !Boolean.getBoolean("petcare.noColor")
                    && System.getenv("NO_COLOR") == null
                    && !"dumb".equalsIgnoreCase(System.getenv("TERM"));

    // Main PetCare colours: pastel pink and cream.
    public static final String PINK = "\u001B[38;5;218m";
    public static final String CREAM = "\u001B[38;5;230m";

    // Other colours used for different messages and information.
    public static final String ROSE = "\u001B[38;5;211m";
    public static final String LAVENDER = "\u001B[38;5;183m";
    public static final String SAGE = "\u001B[38;5;151m";
    public static final String PEACH = "\u001B[38;5;215m";
    public static final String RED = "\u001B[38;5;203m";
    public static final String GREY = "\u001B[38;5;245m";
    public static final String WHITE = "\u001B[38;5;255m";

    // These names are kept so the other menu files still work.
    public static final String TEAL = PINK;
    public static final String MINT = SAGE;
    public static final String BLUE = LAVENDER;
    public static final String PURPLE = LAVENDER;
    public static final String ORANGE = PEACH;

    // Prevents this class from being created as an object.
    private ConsoleColors() {
    }

    // Turns console colours on or off.
    public static void setColoursEnabled(boolean enabled) {
        coloursEnabled = enabled;
    }

    // Checks whether colours are currently enabled.
    public static boolean isColoursEnabled() {
        return coloursEnabled;
    }

    // Adds a colour to the text and resets it afterwards.
    public static String colour(String text, String colour) {
        if (!coloursEnabled || colour == null || colour.isEmpty()) {
            return text;
        }

        return colour + text + RESET_CODE;
    }

    // Uses cream for the application title.
    public static String title(String text) {
        return colour(text, CREAM);
    }

    // Uses pink for menu headings.
    public static String heading(String text) {
        return colour(text, PINK);
    }

    // Shows the option number and its name in different colours.
    public static String option(String number, String text) {
        return colour(number, CREAM) + " " + colour(text, WHITE);
    }

    // Uses grey for extra information under menu options.
    public static String description(String text) {
        return colour(text, GREY);
    }

    // Uses lavender for input instructions.
    public static String prompt(String text) {
        return colour(text, LAVENDER);
    }

    // Shows a successful action in sage green.
    public static String success(String text) {
        return colour("[SUCCESS] " + text, SAGE);
    }

    // Shows warnings in peach.
    public static String warning(String text) {
        return colour("[WARNING] " + text, PEACH);
    }

    // Shows errors in red.
    public static String error(String text) {
        return colour("[ERROR] " + text, RED);
    }

    // Uses pink for menu divider lines.
    public static String divider(String text) {
        return colour(text, PINK);
    }
}
