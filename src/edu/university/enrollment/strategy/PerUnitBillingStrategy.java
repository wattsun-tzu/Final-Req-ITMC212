package edu.university.enrollment.strategy;

/**
 * Standard per-unit tuition billing strategy: (totalUnits * ratePerUnit) + fixedFee.
 * Used by Regular Undergraduates (1500/u + 4500), Graduate Students (2800/u + 6000),
 * and Teaching Assistants (2800/u + 6000).
 */
public class PerUnitBillingStrategy implements BillingStrategy {
    private final double ratePerUnit;
    private final double fixedFee;
    private final String feeLabel;

    public PerUnitBillingStrategy(double ratePerUnit, double fixedFee, String feeLabel) {
        if (ratePerUnit < 0 || fixedFee < 0) {
            throw new IllegalArgumentException("Rates and fixed fees must be non-negative.");
        }
        this.ratePerUnit = ratePerUnit;
        this.fixedFee = fixedFee;
        this.feeLabel = feeLabel;
    }

    @Override
    public double calculateGrossFee(int totalUnits, int courseCount) {
        return (totalUnits * ratePerUnit) + fixedFee;
    }

    @Override
    public String getDescription() {
        return String.format("PHP %.2f/unit + PHP %.2f (%s)", ratePerUnit, fixedFee, feeLabel);
    }

    public double getRatePerUnit() {
        return ratePerUnit;
    }

    public double getFixedFee() {
        return fixedFee;
    }
}
