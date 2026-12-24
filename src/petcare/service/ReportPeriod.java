package petcare.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * The periods the manager can report on.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public enum ReportPeriod {
    DAY,
    WEEK,
    MONTH;

    // Weeks run from Monday to Sunday.
    public LocalDate getFirstDay(LocalDate date) {
        return switch (this) {
            case DAY -> date;
            case WEEK -> date.with(DayOfWeek.MONDAY);
            case MONTH -> date.withDayOfMonth(1);
        };
    }

    public LocalDate getLastDay(LocalDate date) {
        return switch (this) {
            case DAY -> date;
            case WEEK -> date.with(DayOfWeek.SUNDAY);
            case MONTH -> date.with(TemporalAdjusters.lastDayOfMonth());
        };
    }
}
