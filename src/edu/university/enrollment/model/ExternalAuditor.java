package edu.university.enrollment.model;

import edu.university.enrollment.interfaces.GrantEligible;
import edu.university.enrollment.strategy.AuditPerCourseBillingStrategy;
import edu.university.enrollment.strategy.GrantPolicy;
import edu.university.enrollment.strategy.PercentageDiscountPolicy;

/**
 * Concrete domain model for an External Auditor.
 * Extends UniversityPerson directly (NOT AcademicStudent) because auditors do not earn
 * academic credit units and receive a Certificate of Attendance rather than a transcript.
 */
public class ExternalAuditor extends UniversityPerson implements GrantEligible {
    private static final double FEE_PER_AUDITED_COURSE = 2000.0;

    private final String organization;
    private final GrantPolicy grantPolicy;

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName, new AuditPerCourseBillingStrategy(FEE_PER_AUDITED_COURSE));
        if (organization == null || organization.trim().isEmpty()) {
            throw new IllegalArgumentException("External organization must not be empty.");
        }
        this.organization = organization.trim();
        this.grantPolicy = new PercentageDiscountPolicy("Corporate Partner Discount");
    }

    public String getOrganization() {
        return organization;
    }

    @Override
    public boolean enrollCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must not be null.");
        }
        if (hasCourse(course.getCode())) {
            System.out.println("[WARN] " + getFullName() + " is already auditing " + course.getCode() + ".");
            return false;
        }
        // Auditors earn 0 academic credit units regardless of the course's credit load
        getMutableCourses().add(new Course(course.getCode(), 0));
        return true;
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
        return "[CLEARANCE] Library/Campus pass " + (isCleared() ? "ACTIVE" : "SUSPENDED");
    }

    @Override
    public String getRoleTag() {
        return "AUDITOR";
    }

    @Override
    public String getListSummary() {
        return String.format("[AUDITOR] %s - %s (%s)", getId(), getFullName(), organization);
    }

    @Override
    public String getRegistrationMessage() {
        return "[REG] External Auditor " + getFullName() + " from " + organization;
    }

    @Override
    public String formatOfficialRecord() {
        return String.format(
            "=== CERTIFICATE OF ATTENDANCE (NO CREDIT): %s [%s] ===%n"
            + "Organization: %s%n"
            + "Audited Courses: %s%n"
            + "Gross Audit Fees: PHP %.2f | %s (-PHP %.2f) | Paid: PHP %.2f%n"
            + "Current Balance: PHP %.2f",
            getFullName(), getId(), organization, getEnrolledCourses(),
            calculateGrossAssessment(), grantPolicy.getSummary(),
            getAppliedGrantAmount(), getTotalPaid(), calculateNetBalance()
        );
    }
}
