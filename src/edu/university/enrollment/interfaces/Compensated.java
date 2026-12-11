package edu.university.enrollment.interfaces;

/**
 * Capability interface for university entities who receive institutional
 * compensation (e.g., Teaching Assistants receiving a monthly stipend).
 * Decouples payroll compensation from tuition scholarships.
 */
public interface Compensated {
    double getMonthlyStipend();
    void setMonthlyStipend(double newStipend);
    void applyStipendRaise(double percentageRate);
}
