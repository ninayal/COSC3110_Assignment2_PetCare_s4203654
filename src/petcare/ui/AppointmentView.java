package petcare.ui;

import petcare.model.Appointment;
import petcare.service.LoyaltyTier;
import java.util.List;
import java.util.function.Function;

/**
 * How appointments look on screen: one card, or a table of many.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class AppointmentView {

    private AppointmentView() {
    }

    // Everything stored for one appointment.
    static void card(Appointment appointment) {
        ConsoleDisplay.divider();
        ConsoleDisplay.detail("Appointment ID", appointment.getId());
        ConsoleDisplay.detail("Status", ConsoleColors.colour(
                String.valueOf(appointment.getStatus()),
                ConsoleColors.statusColour(appointment.getStatus())));
        ConsoleDisplay.detail("Priority", ConsoleColors.colour(
                String.valueOf(appointment.getPriority()),
                ConsoleColors.priorityColour(appointment.getPriority())));
        ConsoleDisplay.detail("Appointment date",
                ConsoleDisplay.dateTime(appointment.getAppointmentDate()));
        ConsoleDisplay.detail("Booking date",
                ConsoleDisplay.dateTime(appointment.getBookingDate()));
        ConsoleDisplay.detail("Owner ID", appointment.getOwnerId());
        ConsoleDisplay.detail("Microchip", appointment.getMicrochipNumber());
        ConsoleDisplay.detail("Veterinarian", appointment.getAssignedVetId());
        ConsoleDisplay.detail("Base fee",
                ConsoleDisplay.money(appointment.getBaseFee()));
        ConsoleDisplay.detail("Fee", ConsoleColors.colour(
                ConsoleDisplay.money(appointment.getFee()),
                ConsoleColors.BOLD + ConsoleColors.CREAM));
        ConsoleDisplay.detail("Documents", documents(appointment));
        ConsoleDisplay.divider();
    }

    static void table(
            List<Appointment> appointments,
            Function<Appointment, String> speciesOf) {
        ConsoleTable table = new ConsoleTable("ID", "Date", "Owner",
                "Microchip", "Species", "Vet", "Priority", "Status", "Fee");

        for (Appointment appointment : appointments) {
            table.row(appointment.getId(),
                    ConsoleDisplay.dateTime(appointment.getAppointmentDate()),
                    appointment.getOwnerId(),
                    appointment.getMicrochipNumber(),
                    speciesOf.apply(appointment),
                    appointment.getAssignedVetId(),
                    priority(appointment),
                    status(appointment),
                    ConsoleTable.money(appointment.getFee()));
        }
        table.print();
    }

    // Shows each step from the base fee to the amount charged.
    static void dischargeBill(
            Appointment appointment, LoyaltyTier tier, double priorityFee) {
        double discount = priorityFee - appointment.getFee();
        long percent = priorityFee == 0
                ? 0 : Math.round(discount * 100 / priorityFee);

        ConsoleDisplay.detail("Base fee",
                ConsoleDisplay.money(appointment.getBaseFee()));
        ConsoleDisplay.detail("After priority",
                ConsoleDisplay.money(priorityFee)
                        + " (" + appointment.getPriority() + ")");
        ConsoleDisplay.detail("Loyalty tier", tier);
        ConsoleDisplay.detail("Discount",
                ConsoleDisplay.money(discount) + " (" + percent + "%)");
        ConsoleDisplay.detail("Final fee", ConsoleColors.colour(
                ConsoleDisplay.money(appointment.getFee()),
                ConsoleColors.BOLD + ConsoleColors.CREAM));
    }

    // The queue is already sorted, so the first column shows the order.
    static void queue(List<Appointment> appointments) {
        ConsoleTable table = new ConsoleTable("No", "Priority", "Date",
                "ID", "Owner", "Microchip", "Vet", "Status");
        int position = 1;

        for (Appointment appointment : appointments) {
            table.row(position++,
                    priority(appointment),
                    ConsoleDisplay.dateTime(appointment.getAppointmentDate()),
                    appointment.getId(),
                    appointment.getOwnerId(),
                    appointment.getMicrochipNumber(),
                    appointment.getAssignedVetId(),
                    status(appointment));
        }
        table.print();
    }

    // The owner's billing history.
    static void bills(List<Appointment> appointments) {
        ConsoleTable table = new ConsoleTable("ID", "Date", "Microchip",
                "Priority", "Status", "Base fee", "Fee");

        for (Appointment appointment : appointments) {
            table.row(appointment.getId(),
                    ConsoleDisplay.dateTime(appointment.getAppointmentDate()),
                    appointment.getMicrochipNumber(),
                    priority(appointment),
                    status(appointment),
                    ConsoleTable.money(appointment.getBaseFee()),
                    ConsoleTable.money(appointment.getFee()));
        }
        table.print();
    }

    private static ConsoleTable.Cell priority(Appointment appointment) {
        return ConsoleTable.text(appointment.getPriority(),
                ConsoleColors.priorityColour(appointment.getPriority()));
    }

    private static ConsoleTable.Cell status(Appointment appointment) {
        return ConsoleTable.text(appointment.getStatus(),
                ConsoleColors.statusColour(appointment.getStatus()));
    }

    private static String documents(Appointment appointment) {
        return appointment.getDocuments().isEmpty()
                ? "none" : String.join(", ", appointment.getDocuments());
    }
}
