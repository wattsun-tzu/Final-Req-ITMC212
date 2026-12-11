package edu.university.enrollment.model;

import edu.university.enrollment.interfaces.Compensated;
import edu.university.enrollment.strategy.PerUnitBillingStrategy;

/**
 * Concrete domain model for a Teaching Assistant (TA).
 * Extends AcademicStudent (enrolls in graduate courses) and implements Compensated
 * (receives a monthly payroll stipend). Decouples payroll compensation from scholarships.
 */
public class TeachingAssistant extends AcademicStudent implements Compensated {
    private static final int MAX_UNITS = 12;
    private static final double RATE_PER_UNIT = 2800.0;
    private static final double LAB_AND_LIBRARY_FEE = 6000.0;
    private static final double DEFAULT_MONTHLY_STIPEND = 18000.0;

    private final String assignedCourse;
    private double monthlyStipend;

    public TeachingAssistant(String id, String fullName, String assignedCourse) {
        super(id, fullName, new PerUnitBillingStrategy(RATE_PER_UNIT, LAB_AND_LIBRARY_FEE, "Lab & Library Fee"), MAX_UNITS);
        if (assignedCourse == null || assignedCourse.trim().isEmpty()) {
            throw new IllegalArgumentException("Assigned course must not be empty.");
        }
        this.assignedCourse = assignedCourse.trim();
        this.monthlyStipend = DEFAULT_MONTHLY_STIPEND;
    }

    public String getAssignedCourse() {
        return assignedCourse;
    }

    @Override
    public double getMonthlyStipend() {
        return monthlyStipend;
    }

    @Override
    public void setMonthlyStipend(double newStipend) {
        if (newStipend < 0) {
            throw new IllegalArgumentException("Monthly stipend cannot be negative.");
        }
        this.monthlyStipend = newStipend;
    }

    @Override
    public void applyStipendRaise(double percentageRate) {
        if (percentageRate < 0.0 || percentageRate > 1.0) {
            throw new IllegalArgumentException("Stipend raise rate must be between 0.0 and 1.0 (e.g., 0.10 for 10%).");
        }
        this.monthlyStipend += (this.monthlyStipend * percentageRate);
    }

    /**
     * Net ledger offsets gross tuition against monthly payroll stipend and payments made.
     * Negative net balance indicates net stipend credit payable to the TA.
     */
    @Override
    public double calculateNetBalance() {
        return calculateGrossAssessment() - monthlyStipend - getTotalPaid();
    }

    @Override
    public String evaluateClearance() {
        if (isCleared()) {
            return "[CLEARANCE] TA " + getFullName() + " is CLEARED.";
        }
        return String.format("[CLEARANCE] HOLD: TA owes PHP %.2f", calculateNetBalance());
    }

    @Override
    public String getRoleTag() {
        return "TA";
    }

    @Override
    public String getListSummary() {
        return String.format("[TA] %s - %s (Assisting: %s)", getId(), getFullName(), assignedCourse);
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] Teaching Assistant " + getFullName() + " assigned to assist " + assignedCourse;
    }

    @Override
    public String formatOfficialRecord() {
        return String.format(
            "=== TA RECORD: %s [%s] (Assisting: %s) ===%n"
            + "Units: %d / %d | Enrolled: %s%n"
            + "Gross Tuition: PHP %.2f | Monthly Stipend Offset: -PHP %.2f | Paid: PHP %.2f%n"
            + "Net Ledger Balance: PHP %.2f",
            getFullName(), getId(), assignedCourse, getTotalUnits(), getMaxUnitLoad(),
            getEnrolledCourses(), calculateGrossAssessment(), monthlyStipend,
            getTotalPaid(), calculateNetBalance()
        );
    }
}
