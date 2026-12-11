package edu.university.enrollment.model;

import edu.university.enrollment.interfaces.GrantEligible;
import edu.university.enrollment.strategy.FlatGrantPolicy;
import edu.university.enrollment.strategy.GrantPolicy;
import edu.university.enrollment.strategy.PerUnitBillingStrategy;

/**
 * Concrete domain model for a Graduate Student.
 * Max load: 12 units | Billing: PHP 2,800/unit + PHP 6,000 lab & library fee | Grant: flat PHP research grant.
 */
public class GraduateStudent extends AcademicStudent implements GrantEligible {
    private static final int MAX_UNITS = 12;
    private static final double RATE_PER_UNIT = 2800.0;
    private static final double LAB_AND_LIBRARY_FEE = 6000.0;

    private String thesisTopic;
    private final GrantPolicy grantPolicy;

    public GraduateStudent(String id, String fullName, String thesisTopic) {
        super(id, fullName, new PerUnitBillingStrategy(RATE_PER_UNIT, LAB_AND_LIBRARY_FEE, "Lab & Library Fee"), MAX_UNITS);
        setThesisTopic(thesisTopic);
        this.grantPolicy = new FlatGrantPolicy("Research Grant");
    }

    public String getThesisTopic() {
        return thesisTopic;
    }

    public void setThesisTopic(String thesisTopic) {
        if (thesisTopic == null || thesisTopic.trim().isEmpty()) {
            throw new IllegalArgumentException("Thesis topic must not be empty.");
        }
        this.thesisTopic = thesisTopic.trim();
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
            return "[CLEARANCE] Grad student " + getFullName() + " is CLEARED.";
        }
        return String.format("[CLEARANCE] HOLD: Balance remaining PHP %.2f", calculateNetBalance());
    }

    @Override
    public String getRoleTag() {
        return "GRAD";
    }

    @Override
    public String getListSummary() {
        return String.format("[GRAD] %s - %s (Thesis: %s)", getId(), getFullName(), thesisTopic);
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] Grad Student " + getFullName() + " (" + getId() + ") | Thesis: " + thesisTopic;
    }

    @Override
    public String formatOfficialRecord() {
        return String.format(
            "=== GRADUATE RECORD: %s [%s] ===%n"
            + "Thesis: %s | Units: %d / %d%n"
            + "Courses: %s%n"
            + "Gross Assessment: PHP %.2f | %s (-PHP %.2f) | Paid: PHP %.2f%n"
            + "Current Balance: PHP %.2f",
            getFullName(), getId(), thesisTopic, getTotalUnits(), getMaxUnitLoad(),
            getEnrolledCourses(), calculateGrossAssessment(),
            grantPolicy.getSummary(), getAppliedGrantAmount(), getTotalPaid(),
            calculateNetBalance()
        );
    }
}
