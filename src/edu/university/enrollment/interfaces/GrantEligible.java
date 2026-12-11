package edu.university.enrollment.interfaces;

/**
 * Capability interface for university entities eligible for scholarships,
 * research grants, MOU waivers, or corporate discounts.
 */
public interface GrantEligible {
    void applyGrant(double value);
    double getAppliedGrantAmount();
    String getGrantPromptLabel();
}
