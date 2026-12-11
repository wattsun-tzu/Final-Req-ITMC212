package edu.university.enrollment.strategy;

/**
 * Strategy interface for computing scholarship, grant, or discount deductions.
 * Resolves the legacy LSP violation where applyScholarshipOrGrant(double)
 * inconsistently expected a percentage in some classes and a flat PHP amount in others.
 */
public interface GrantPolicy {
    void configure(double value);
    double calculateDiscount(double grossAmount);
    String getInputPrompt();
    String getSummary();
}
