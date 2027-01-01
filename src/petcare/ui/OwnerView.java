package petcare.ui;

import petcare.service.LoyaltyTier;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.UserStatus;
import java.util.List;
import java.util.function.Function;

/**
 * How owners look on screen.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class OwnerView {

    private OwnerView() {
    }

    static void card(Owner owner, LoyaltyTier tier) {
        ConsoleDisplay.divider();
        ConsoleDisplay.detail("Full name", owner.getFullName());
        ConsoleDisplay.detail("Owner ID", owner.getOwnerId());
        ConsoleDisplay.detail("Phone number", owner.getPhoneNumber());
        ConsoleDisplay.detail("Email", owner.getEmail());
        ConsoleDisplay.detail("Username", owner.getUsername());
        ConsoleDisplay.detail("Account status", owner.getStatus());
        ConsoleDisplay.detail("Active pets", activePets(owner));
        ConsoleDisplay.detail("Loyalty tier", ConsoleColors.colour(
                String.valueOf(tier),
                ConsoleColors.BOLD + ConsoleColors.PEACH));
        ConsoleDisplay.detail("Total spent",
                ConsoleDisplay.money(owner.getTotalDischargedSpending()));
        ConsoleDisplay.divider();
    }

    static void table(List<Owner> owners, Function<Owner, LoyaltyTier> tier) {
        ConsoleTable table = new ConsoleTable("Owner ID", "Full name",
                "Phone", "Tier", "Total spent", "Pets", "Account");

        for (Owner owner : owners) {
            String colour = owner.getStatus() == UserStatus.ACTIVE
                    ? ConsoleColors.SAGE : ConsoleColors.RED;

            table.row(owner.getOwnerId(), owner.getFullName(),
                    owner.getPhoneNumber(), tier.apply(owner),
                    ConsoleTable.money(owner.getTotalDischargedSpending()),
                    activePets(owner),
                    ConsoleTable.text(owner.getStatus(), colour));
        }
        table.print();
    }

    private static long activePets(Owner owner) {
        return owner.getPets().stream().filter(Pet::isActive).count();
    }
}
