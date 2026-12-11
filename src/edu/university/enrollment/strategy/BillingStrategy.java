package edu.university.enrollment.strategy;

/**
 * Strategy interface for computing gross tuition or institutional fees.
 * Decouples billing formulas from domain entity classes (Open/Closed Principle).
 */
public interface BillingStrategy {
    double calculateGrossFee(int totalUnits, int courseCount);
    String getDescription();
}
