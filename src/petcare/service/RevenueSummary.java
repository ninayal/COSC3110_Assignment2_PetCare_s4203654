package petcare.service;

/**
 * Totals for a group of discharged appointments.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class RevenueSummary {

    private int appointmentCount;
    private double revenue;
    private double savings;

    // Only the report service adds to the totals.
    void add(double fee, double saved) {
        appointmentCount++;
        revenue += fee;
        savings += saved;
    }

    public int getAppointmentCount() {
        return appointmentCount;
    }

    public double getRevenue() {
        return Math.round(revenue * 100) / 100.0;
    }

    public double getSavings() {
        return Math.round(savings * 100) / 100.0;
    }
}
