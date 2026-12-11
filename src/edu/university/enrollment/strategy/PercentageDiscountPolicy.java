package edu.university.enrollment.strategy;

/**
 * Percentage-based discount policy (0.0 to 1.0, e.g., 0.20 = 20% off gross fee).
 * Used by RegularUndergrad (academic scholarships) and ExternalAuditor (corporate partner discounts).
 */
public class PercentageDiscountPolicy implements GrantPolicy {
    private double discountRate = 0.0;
    private final String label;

    public PercentageDiscountPolicy(String label) {
        this.label = label;
    }

    @Override
    public void configure(double rate) {
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException("Discount rate must be between 0.0 and 1.0 (e.g., 0.20 for 20%).");
        }
        this.discountRate = rate;
    }

    @Override
    public double calculateDiscount(double grossAmount) {
        return grossAmount * discountRate;
    }

    @Override
    public String getInputPrompt() {
        return "Enter " + label + " rate (0.0 to 1.0, e.g., 0.20 for 20%): ";
    }

    @Override
    public String getSummary() {
        return String.format("%s (%.1f%%)", label, discountRate * 100.0);
    }

    public double getDiscountRate() {
        return discountRate;
    }
}
