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

    private final AuthService auth;
    private final ConsolePrompts prompts;
    private final Runnable header;
    private final String backLabel;
    private final List<Option> options = new ArrayList<>();
    private String currentGroup = "";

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

    // Options added after this are listed under the group heading.
    ActionMenu group(String name) {
        currentGroup = name;
        return this;
    }

    ActionMenu add(String label, Runnable action, Role... allowed) {
        options.add(new Option(label, action, allowed, currentGroup, ""));
        return this;
    }

    // A short explanation shown beside the option that was just added.
    ActionMenu hint(String text) {
        Option last = options.remove(options.size() - 1);
        options.add(new Option(last.label(), last.action(), last.allowed(),
                last.group(), text));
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

    // Numbers stay the same for every role, even when some are hidden.
    private void display() {
        System.out.println();
        ConsoleDisplay.headerRule();
        header.run();
        ConsoleDisplay.headerRule();
        String shownGroup = "";

        for (int i = 0; i < options.size(); i++) {
            Option option = options.get(i);

            if (!auth.hasRole(option.allowed())) {
                continue;
            }
            if (!option.group().equals(shownGroup)) {
                shownGroup = option.group();
                System.out.println(ConsoleColors.heading("  " + shownGroup));
            }
            printOption(i + 1, option);
        }

        System.out.println("  " + ConsoleColors.option("[0]", backLabel));
        ConsoleDisplay.divider();
    }

    private void printOption(int number, Option option) {
        String label = option.hint().isEmpty()
                ? option.label()
                : String.format("%-25s", option.label());

        System.out.println("  " + ConsoleColors.option(
                "[" + number + "]", label)
                + ConsoleColors.description(option.hint()));
    }

    // Every error is caught here, so a rejected action never stops the app.
    private void run(String choice) {
        for (int i = 0; i < options.size(); i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                try {
                    // A hidden number is refused, not run.
                    auth.require(options.get(i).allowed());
                    options.get(i).action().run();
                } catch (InputCancelledException e) {
                    System.out.println(ConsoleColors.warning("Cancelled."));
                } catch (RuntimeException e) {
                    prompts.displayError(e);
                }
                return;
            }
        }
        prompts.displayInvalidChoice();
    }

    private record Option(String label, Runnable action, Role[] allowed,
                          String group, String hint) {
    }
}
