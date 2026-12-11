package edu.university.enrollment.strategy;

/**
 * Per-course flat audit fee strategy for External Auditors:
 * courseCount * feePerCourse (ignores credit units).
 */
public class AuditPerCourseBillingStrategy implements BillingStrategy {
    private final double feePerCourse;

    public AuditPerCourseBillingStrategy(double feePerCourse) {
        if (feePerCourse < 0) {
            throw new IllegalArgumentException("Audit fee per course must be non-negative.");
        }
        this.feePerCourse = feePerCourse;
    }

    @Override
    public double calculateGrossFee(int totalUnits, int courseCount) {
        return courseCount * feePerCourse;
    }

    @Override
    public String getDescription() {
        return String.format("PHP %.2f flat fee per audited course", feePerCourse);
    }

    public double getFeePerCourse() {
        return feePerCourse;
    }
}
