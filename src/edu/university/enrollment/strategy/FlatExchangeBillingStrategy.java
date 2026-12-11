package edu.university.enrollment.strategy;

/**
 * Flat-fee billing strategy for International Exchange Students:
 * adminFee + foreignStudentSurcharge (tuition waived under partner MOU).
 */
public class FlatExchangeBillingStrategy implements BillingStrategy {
    private final double adminFee;
    private final double foreignStudentSurcharge;

    public FlatExchangeBillingStrategy(double adminFee, double foreignStudentSurcharge) {
        if (adminFee < 0 || foreignStudentSurcharge < 0) {
            throw new IllegalArgumentException("Fees must be non-negative.");
        }
        this.adminFee = adminFee;
        this.foreignStudentSurcharge = foreignStudentSurcharge;
    }

    @Override
    public double calculateGrossFee(int totalUnits, int courseCount) {
        return adminFee + foreignStudentSurcharge;
    }

    @Override
    public String getDescription() {
        return String.format("Admin Fee PHP %.2f + Foreign Surcharge PHP %.2f", adminFee, foreignStudentSurcharge);
    }

    public double getAdminFee() {
        return adminFee;
    }

    public double getForeignStudentSurcharge() {
        return foreignStudentSurcharge;
    }
}
