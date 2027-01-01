package petcare.ui;

import petcare.service.AuthService;

/**
 * The parent of every menu screen. show() is the same for all of them;
 * each subclass only gives its title and its options.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
abstract class Menu {

    protected final AuthService auth;
    protected final ConsolePrompts prompts;

    Menu(AuthService auth, ConsolePrompts prompts) {
        this.auth = auth;
        this.prompts = prompts;
    }

    // Builds the option list and runs it until the user goes back.
    final void show() {
        ActionMenu menu = new ActionMenu(
                auth, prompts, this::printHeader, backLabel());
        addOptions(menu);
        menu.show();
    }

    abstract String title();

    abstract void addOptions(ActionMenu menu);

    // Main menus replace this with the dashboard of the signed in user.
    void printHeader() {
        ConsoleDisplay.breadcrumb(title(), auth.getCurrentUser());
    }

    String backLabel() {
        return "Back";
    }
}
