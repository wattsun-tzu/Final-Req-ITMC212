package edu.university.enrollment.interfaces;

/**
 * Capability interface for university entities subject to tuition or fee assessment
 * and payment processing.
 */
public interface Billable {
    double calculateGrossAssessment();
    double calculateNetBalance();
    boolean processPayment(double amount);
    double getTotalPaid();
}
