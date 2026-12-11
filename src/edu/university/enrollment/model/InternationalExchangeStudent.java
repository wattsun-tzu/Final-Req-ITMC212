package edu.university.enrollment.model;

import edu.university.enrollment.interfaces.GrantEligible;
import edu.university.enrollment.strategy.FlatExchangeBillingStrategy;
import edu.university.enrollment.strategy.GrantPolicy;
import edu.university.enrollment.strategy.SurchargeDiscountPolicy;

/**
 * Concrete domain model for an International Exchange Student.
 * Enforces ACTIVE visa status for both enrollment and clearance.
 * Billing: PHP 5,000 admin fee + PHP 7,500 foreign surcharge | Grant: Partner MOU % on surcharge.
 */
public class InternationalExchangeStudent extends AcademicStudent implements GrantEligible {
    private static final int MAX_UNITS = 18;
    private static final double ADMIN_FEE = 5000.0;
    private static final double FOREIGN_SURCHARGE = 7500.0;

    private final String homeUniversity;
    private VisaStatus visaStatus;
    private final GrantPolicy grantPolicy;

    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, VisaStatus visaStatus) {
        super(id, fullName, new FlatExchangeBillingStrategy(ADMIN_FEE, FOREIGN_SURCHARGE), MAX_UNITS);
        if (homeUniversity == null || homeUniversity.trim().isEmpty()) {
            throw new IllegalArgumentException("Home university must not be empty.");
        }
        this.homeUniversity = homeUniversity.trim();
        setVisaStatus(visaStatus);
        this.grantPolicy = new SurchargeDiscountPolicy(FOREIGN_SURCHARGE);
    }

    public String getHomeUniversity() {
        return homeUniversity;
    }

    public VisaStatus getVisaStatus() {
        return visaStatus;
    }

    public void setVisaStatus(VisaStatus visaStatus) {
        if (visaStatus == null) {
            throw new IllegalArgumentException("Visa status cannot be null.");
        }
        this.visaStatus = visaStatus;
    }

    @Override
    public boolean enrollCourse(Course course) {
        if (visaStatus != VisaStatus.ACTIVE) {
            System.out.println("[ERROR] Cannot enroll " + getFullName() + ". Visa status is " + visaStatus + " (must be ACTIVE).");
            return false;
        }
        return super.enrollCourse(course);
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
    public boolean isCleared() {
        return calculateNetBalance() <= 0.0 && visaStatus == VisaStatus.ACTIVE;
    }

    @Override
    public String evaluateClearance() {
        if (isCleared()) {
            return "[CLEARANCE] Exchange student " + getFullName() + " is CLEARED for departure/exams.";
        }
        return String.format(
            "[CLEARANCE] HOLD: Check balance (PHP %.2f) or visa status (%s).",
            calculateNetBalance(), visaStatus
        );
    }

    @Override
    public String getRoleTag() {
        return "EXCHANGE";
    }

    @Override
    public String getListSummary() {
        return String.format("[EXCHANGE] %s - %s (%s | Visa: %s)", getId(), getFullName(), homeUniversity, visaStatus);
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] Exchange Student " + getFullName() + " from " + homeUniversity + " (Visa: " + visaStatus + ")";
    }

    @Override
    public String formatOfficialRecord() {
        return String.format(
            "=== EXCHANGE RECORD: %s [%s] (%s) ===%n"
            + "Visa: %s | Units: %d / %d%n"
            + "Courses: %s%n"
            + "Gross Fees: PHP %.2f | %s (-PHP %.2f) | Paid: PHP %.2f%n"
            + "Current Balance: PHP %.2f",
            getFullName(), getId(), homeUniversity, visaStatus, getTotalUnits(), getMaxUnitLoad(),
            getEnrolledCourses(), calculateGrossAssessment(),
            grantPolicy.getSummary(), getAppliedGrantAmount(), getTotalPaid(),
            calculateNetBalance()
        );
    }
}
