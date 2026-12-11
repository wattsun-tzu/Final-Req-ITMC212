package edu.university.enrollment.model;

import edu.university.enrollment.strategy.BillingStrategy;

/**
 * Abstract base class for credit-bearing university students.
 * Enforces credit-unit requirements and maximum unit load policies.
 * ExternalAuditor intentionally does NOT extend this class (LSP compliance).
 */
public abstract class AcademicStudent extends UniversityPerson {
    private final int maxUnitLoad;

    protected AcademicStudent(String id, String fullName, BillingStrategy billingStrategy, int maxUnitLoad) {
        super(id, fullName, billingStrategy);
        if (maxUnitLoad <= 0) {
            throw new IllegalArgumentException("Max unit load must be positive.");
        }
        this.maxUnitLoad = maxUnitLoad;
    }

    public int getMaxUnitLoad() {
        return maxUnitLoad;
    }

    @Override
    public boolean enrollCourse(Course course) {
        if (course == null || course.getUnits() <= 0) {
            throw new IllegalArgumentException("Credit-bearing courses must have at least 1 unit.");
        }
        if (hasCourse(course.getCode())) {
            System.out.println("[WARN] " + getFullName() + " is already enrolled in " + course.getCode() + ".");
            return false;
        }
        if (getTotalUnits() + course.getUnits() > maxUnitLoad) {
            System.out.println("[ERROR] Max unit load (" + maxUnitLoad + ") exceeded for " + getFullName() + ".");
            return false;
        }
        getMutableCourses().add(course);
        return true;
    }
}
