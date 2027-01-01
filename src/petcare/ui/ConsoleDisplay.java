package petcare.ui;

import petcare.model.Pet;

/**
 * Screen layout shared by all the menus, so every screen looks the same.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class ConsoleDisplay {

    private static final String DIVIDER =
            "------------------------------------------------";

    private ConsoleDisplay() {
    }

    static void divider() {
        System.out.println(ConsoleColors.divider(DIVIDER));
    }

    // The heading printed before each action.
    static void sectionTitle(String title) {
        System.out.println();
        System.out.println(ConsoleColors.heading("--- " + title + " ---"));
    }

    // One "label: value" line.
    static void detail(String label, Object value) {
        System.out.println(ConsoleColors.description(label + ": ")
                + ConsoleColors.colour(
                String.valueOf(value), ConsoleColors.WHITE));
    }

    // The pet lines shared by the screens that show pet details.
    static void petSummary(Pet pet) {
        detail("Microchip", pet.getMicrochipNumber());
        detail("Name", pet.getName());
        detail("Species", pet.getSpecies());
        System.out.println(
                ConsoleColors.description(pet.getTypeDescription()));
        detail("Care complexity", pet.getCareComplexityFactor());
    }

    static String money(double amount) {
        return String.format("%.2f", amount);
    }
}
