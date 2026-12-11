package edu.university.enrollment.strategy;

/**
 * Flat currency grant policy (e.g., PHP 10,000 research grant for Graduate Students).
 * Clamps discount to grossAmount so tuition cannot drop below zero from grants alone.
 */
public class FlatGrantPolicy implements GrantPolicy {
    private double flatAmount = 0.0;
    private final String label;

    public FlatGrantPolicy(String label) {
        this.label = label;
    }

    @Override
    public void configure(double amount) {
        if (amount < 0.0) {
            throw new IllegalArgumentException("Grant amount cannot be negative.");
        }
        this.flatAmount = amount;
    }

    @Override
    public double calculateDiscount(double grossAmount) {
        return Math.min(grossAmount, flatAmount);
    }

    @Override
    public String getInputPrompt() {
        return "Enter flat " + label + " amount in PHP: ";
    }

    @Override
    public String getSummary() {
        return String.format("%s (PHP %.2f)", label, flatAmount);
    }

    public double getFlatAmount() {
        return flatAmount;
    }
}
