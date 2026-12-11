package edu.university.enrollment.model;

import edu.university.enrollment.interfaces.GrantEligible;
import edu.university.enrollment.strategy.GrantPolicy;
import edu.university.enrollment.strategy.PerUnitBillingStrategy;
import edu.university.enrollment.strategy.PercentageDiscountPolicy;

/**
 * Concrete domain model for a Regular Undergraduate Student.
 * Max load: 24 units | Billing: PHP 1,500/unit + PHP 4,500 misc fee | Grant: % scholarship.
 */
public class RegularUndergrad extends AcademicStudent implements GrantEligible {
    private static final int MAX_UNITS = 24;
    private static final double RATE_PER_UNIT = 1500.0;
    private static final double MISC_FEE = 4500.0;

    private final String program;
    private final GrantPolicy grantPolicy;

    public RegularUndergrad(String id, String fullName, String program) {
        super(id, fullName, new PerUnitBillingStrategy(RATE_PER_UNIT, MISC_FEE, "Misc Fee"), MAX_UNITS);
        if (program == null || program.trim().isEmpty()) {
            throw new IllegalArgumentException("Degree program must not be empty.");
        }
        this.program = program.trim();
        this.grantPolicy = new PercentageDiscountPolicy("Academic Scholarship");
    }

    public String getProgram() {
        return program;
    }

    @Override
    public void applyGrant(double value) {
        grantPolicy.configure(value);
    }

    @Override
    public double getAppliedGrantAmount() {
        return grantPolicy.calculateDiscount(calculateGrossAssessment());
    }

    @Override
    public String getGrantPromptLabel() {
        return grantPolicy.getInputPrompt();
    }

    @Override
    public double calculateNetBalance() {
        double gross = calculateGrossAssessment();
        double discount = grantPolicy.calculateDiscount(gross);
        return Math.max(0.0, gross - discount) - getTotalPaid();
    }

    @Override
    public String evaluateClearance() {
        if (isCleared()) {
            return "[CLEARANCE] " + getFullName() + " is CLEARED for exams.";
        }
        return String.format("[CLEARANCE] HOLD: %s still owes PHP %.2f", getFullName(), calculateNetBalance());
    }

    @Override
    public String getRoleTag() {
        return "UNDERGRAD";
    }

    @Override
    public String getListSummary() {
        return String.format("[UNDERGRAD] %s - %s (%s)", getId(), getFullName(), program);
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] Undergrad " + getFullName() + " (" + getId() + ") registered under " + program;
    }

    @Override
    public String formatOfficialRecord() {
        return String.format(
            "=== OFFICIAL RECORD: %s [%s] ===%n"
            + "Program: %s | Units: %d / %d%n"
            + "Courses: %s%n"
            + "Gross Assessment: PHP %.2f | %s (-PHP %.2f) | Paid: PHP %.2f%n"
            + "Current Balance: PHP %.2f",
            getFullName(), getId(), program, getTotalUnits(), getMaxUnitLoad(),
            getEnrolledCourses(), calculateGrossAssessment(),
            grantPolicy.getSummary(), getAppliedGrantAmount(), getTotalPaid(),
            calculateNetBalance()
        );
    }
}
