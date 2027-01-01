package petcare.ui;

import petcare.model.User;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Screen layout and number formats shared by all the menus.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class ConsoleDisplay {

    private static final String DIVIDER = "-".repeat(64);
    private static final String HEADER_RULE = "=".repeat(64);
    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ConsoleDisplay() {
    }

    static void divider() {
        System.out.println(ConsoleColors.divider(DIVIDER));
    }

    // The thicker line that frames a menu.
    static void headerRule() {
        System.out.println(ConsoleColors.divider(HEADER_RULE));
    }

    // Tells the user where they are and who is signed in.
    static void breadcrumb(String screen, User user) {
        System.out.println(ConsoleColors.heading("  PetCare > " + screen)
                + ConsoleColors.description("    " + user.getFullName()
                + " (" + user.getRole() + ")"));
    }

    // The heading printed before each action.
    static void sectionTitle(String title) {
        System.out.println();
        System.out.println(ConsoleColors.heading("--- " + title + " ---"));
    }

    // One "label  value" line, with the values lined up.
    static void detail(String label, Object value) {
        System.out.println(
                ConsoleColors.description(String.format("  %-18s", label))
                        + ConsoleColors.colour(
                        String.valueOf(value), ConsoleColors.WHITE));
    }

    static void total(String label, int count) {
        System.out.println(ConsoleColors.heading(label + ": " + count));
    }

    // Thousands separators make large amounts easy to read.
    static String money(double amount) {
        String pattern = amount == Math.rint(amount)
                ? "%,.0f VND" : "%,.2f VND";
        return String.format(Locale.US, pattern, amount);
    }

    static String dateTime(LocalDateTime value) {
        return value.format(DATE_TIME);
    }
}
