package petcare.ui;

import petcare.model.Role;
import petcare.service.AuthService;
import java.util.ArrayList;
import java.util.List;

/**
 * A numbered menu that only lists the options the current role may use.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class ActionMenu {

    private static final String DIVIDER =
            "------------------------------------------------";

    private final AuthService auth;
    private final ConsolePrompts prompts;
    private final Runnable header;
    private final String backLabel;
    private final List<Option> options = new ArrayList<>();

    ActionMenu(
            AuthService auth,
            ConsolePrompts prompts,
            Runnable header,
            String backLabel
    ) {
        this.auth = auth;
        this.prompts = prompts;
        this.header = header;
        this.backLabel = backLabel;
    }

    ActionMenu add(String label, Runnable action, Role... allowed) {
        options.add(new Option(label, action, allowed));
        return this;
    }

    // Keeps showing the menu until the user chooses 0.
    void show() {
        while (true) {
            display();

            String choice = prompts.readInput(
                    ConsoleColors.prompt("Select an option: "));

            if (prompts.isEndOfInput() || "0".equals(choice)) {
                return;
            }

            run(choice);
        }
    }

    private void display() {
        System.out.println();
        header.run();
        System.out.println(ConsoleColors.divider(DIVIDER));

        for (int i = 0; i < options.size(); i++) {
            if (auth.hasRole(options.get(i).allowed())) {
                System.out.println("  " + ConsoleColors.option(
                        (i + 1) + ".", options.get(i).label()));
            }
        }

        System.out.println("  " + ConsoleColors.option("0.", backLabel));
        System.out.println(ConsoleColors.divider(DIVIDER));
    }

    // Every error is caught here, so a rejected action never stops the app.
    private void run(String choice) {
        for (int i = 0; i < options.size(); i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                try {
                    // A hidden number is refused, not run.
                    auth.require(options.get(i).allowed());
                    options.get(i).action().run();
                } catch (RuntimeException e) {
                    prompts.displayError(e);
                }
                return;
            }
        }
        prompts.displayInvalidChoice();
    }

    private record Option(String label, Runnable action, Role[] allowed) {
    }
}
