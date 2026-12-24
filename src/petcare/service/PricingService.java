package petcare.service;

import petcare.exception.InvalidInputException;

/**
 * Calculates priority fees and loyalty discounts.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class PricingService {

    private static final double ROUTINE_MULTIPLIER = 1.00;
    private static final double URGENT_MULTIPLIER = 1.25;
    private static final double EMERGENCY_MULTIPLIER = 1.50;

    // A tier starts only when spending is greater than its threshold.
    private static final double SILVER_THRESHOLD = 5_000_000;
    private static final double GOLD_THRESHOLD = 15_000_000;
    private static final double PLATINUM_THRESHOLD = 35_000_000;

    private static final double STANDARD_DISCOUNT = 0.00;
    private static final double SILVER_DISCOUNT = 0.05;
    private static final double GOLD_DISCOUNT = 0.10;
    private static final double PLATINUM_DISCOUNT = 0.15;

    public LoyaltyTier getTier(double totalSpending) {
        if (totalSpending > PLATINUM_THRESHOLD) {
            return LoyaltyTier.PLATINUM;
        }
        if (totalSpending > GOLD_THRESHOLD) {
            return LoyaltyTier.GOLD;
        }
        if (totalSpending > SILVER_THRESHOLD) {
            return LoyaltyTier.SILVER;
        }
        return LoyaltyTier.STANDARD;
    }

    public double getDiscountRate(LoyaltyTier tier) {
        return switch (tier) {
            case STANDARD -> STANDARD_DISCOUNT;
            case SILVER -> SILVER_DISCOUNT;
            case GOLD -> GOLD_DISCOUNT;
            case PLATINUM -> PLATINUM_DISCOUNT;
        };
    }

    // The fee shown until the appointment is discharged.
    public double getPriorityFee(double baseFee, String priority) {
        return round(baseFee * getMultiplier(priority));
    }

    // The fee at discharge, using spending from before this appointment.
    public double getFinalFee(
            double baseFee, String priority, double previousSpending) {
        double priorityFee = baseFee * getMultiplier(priority);
        double discount =
                priorityFee * getDiscountRate(getTier(previousSpending));
        return round(priorityFee - discount);
    }

    public double getSavings(double fee, double baseFee, String priority) {
        return round(getPriorityFee(baseFee, priority) - fee);
    }

    // No tier is saved, so work it out from the discount that was given.
    public LoyaltyTier getAppliedTier(
            double fee, double baseFee, String priority) {
        double ratio = 1 - fee / (baseFee * getMultiplier(priority));
        LoyaltyTier nearest = LoyaltyTier.STANDARD;

        for (LoyaltyTier tier : LoyaltyTier.values()) {
            if (Math.abs(ratio - getDiscountRate(tier))
                    < Math.abs(ratio - getDiscountRate(nearest))) {
                nearest = tier;
            }
        }
        return nearest;
    }

    // Checks a fee read from the file against the pricing rules.
    public boolean isValidFee(
            double fee, double baseFee, String priority, boolean discharged) {
        if (!discharged) {
            return isSame(fee, getPriorityFee(baseFee, priority));
        }

        for (LoyaltyTier tier : LoyaltyTier.values()) {
            double expected = round(baseFee * getMultiplier(priority)
                    * (1 - getDiscountRate(tier)));

            if (isSame(fee, expected)) {
                return true;
            }
        }
        return false;
    }

    private double getMultiplier(String priority) {
        if ("Routine".equals(priority)) {
            return ROUTINE_MULTIPLIER;
        }
        if ("Urgent".equals(priority)) {
            return URGENT_MULTIPLIER;
        }
        if ("Emergency".equals(priority)) {
            return EMERGENCY_MULTIPLIER;
        }
        throw new InvalidInputException(
                "Priority must be Routine, Urgent or Emergency.");
    }

    private boolean isSame(double first, double second) {
        return Math.abs(first - second) <= 0.01;
    }

    private double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
