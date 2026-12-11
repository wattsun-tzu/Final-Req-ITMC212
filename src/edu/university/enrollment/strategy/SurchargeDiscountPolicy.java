package edu.university.enrollment.strategy;

/**
 * Partner MOU discount policy applied specifically to the foreign student surcharge.
 * Fixes the legacy bug where re-running tuition assessment erased the MOU discount.
 */
public class SurchargeDiscountPolicy implements GrantPolicy {
    private final double surchargeBase;
    private double discountRate = 0.0;

    public SurchargeDiscountPolicy(double surchargeBase) {
        if (surchargeBase < 0.0) {
            throw new IllegalArgumentException("Surcharge base must be non-negative.");
        }
        this.surchargeBase = surchargeBase;
    }

    @Override
    public void configure(double rate) {
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException("MOU discount rate must be between 0.0 and 1.0.");
        }
        this.discountRate = rate;
    }

    @Override
    public double calculateDiscount(double grossAmount) {
        return Math.min(grossAmount, surchargeBase * discountRate);
    }

    @Override
    public String getInputPrompt() {
        return "Enter partner MOU surcharge discount rate (0.0 to 1.0, e.g., 0.50 for 50%): ";
    }

    @Override
    public String getSummary() {
        return String.format("Partner MOU Surcharge Discount (%.1f%% of PHP %.2f)", discountRate * 100.0, surchargeBase);
    }

    public double getDiscountRate() {
        return discountRate;
    }
}
