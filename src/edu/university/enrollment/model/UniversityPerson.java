package edu.university.enrollment.model;

import edu.university.enrollment.interfaces.Billable;
import edu.university.enrollment.interfaces.Clearable;
import edu.university.enrollment.interfaces.Enrollable;
import edu.university.enrollment.strategy.BillingStrategy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Abstract root entity for all persons registered in the university system.
 * Encapsulates common identity, course list, payment ledger, and billing strategy
 * while delegating role-specific behavior to subclasses.
 */
public abstract class UniversityPerson implements Enrollable, Billable, Clearable {
    private final String id;
    private final String fullName;
    private final List<Course> enrolledCourses;
    private final BillingStrategy billingStrategy;
    private double totalPaid;

    protected UniversityPerson(String id, String fullName, BillingStrategy billingStrategy) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID must not be empty.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name must not be empty.");
        }
        this.id = id.trim();
        this.fullName = fullName.trim();
        this.billingStrategy = Objects.requireNonNull(billingStrategy, "BillingStrategy must not be null.");
        this.enrolledCourses = new ArrayList<>();
        this.totalPaid = 0.0;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public BillingStrategy getBillingStrategy() {
        return billingStrategy;
    }

    @Override
    public List<Course> getEnrolledCourses() {
        return Collections.unmodifiableList(enrolledCourses);
    }

    protected List<Course> getMutableCourses() {
        return enrolledCourses;
    }

    /**
     * Dynamically computes total units from enrolled courses, permanently eliminating
     * the legacy unit-drift bug when dropping courses.
     */
    public int getTotalUnits() {
        int sum = 0;
        for (Course c : enrolledCourses) {
            sum += c.getUnits();
        }
        return sum;
    }

    protected boolean hasCourse(String courseCode) {
        if (courseCode == null) return false;
        String normalized = courseCode.trim().toUpperCase();
        for (Course c : enrolledCourses) {
            if (c.getCode().equalsIgnoreCase(normalized)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean dropCourse(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            return false;
        }
        String normalized = courseCode.trim().toUpperCase();
        return enrolledCourses.removeIf(c -> c.getCode().equalsIgnoreCase(normalized));
    }

    @Override
    public double calculateGrossAssessment() {
        return billingStrategy.calculateGrossFee(getTotalUnits(), enrolledCourses.size());
    }

    @Override
    public double calculateNetBalance() {
        return calculateGrossAssessment() - totalPaid;
    }

    @Override
    public boolean processPayment(double amount) {
        if (amount <= 0) {
            return false;
        }
        this.totalPaid += amount;
        return true;
    }

    @Override
    public double getTotalPaid() {
        return totalPaid;
    }

    @Override
    public boolean isCleared() {
        return calculateNetBalance() <= 0.0;
    }

    @Override
    public String evaluateClearance() {
        if (isCleared()) {
            return "[CLEARANCE] " + fullName + " is CLEARED.";
        }
        return String.format("[CLEARANCE] HOLD: %s still owes PHP %.2f", fullName, calculateNetBalance());
    }

    public abstract String getRoleTag();
    public abstract String getListSummary();
    public abstract String getRegistrationMessage();
    public abstract String formatOfficialRecord();
}
