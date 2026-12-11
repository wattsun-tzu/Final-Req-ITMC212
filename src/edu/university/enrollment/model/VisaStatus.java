package edu.university.enrollment.model;

/**
 * Strongly-typed enumeration for international exchange student visa status.
 * Replaces error-prone raw String comparisons from the legacy codebase.
 */
public enum VisaStatus {
    ACTIVE,
    EXPIRED,
    PENDING;

    public static VisaStatus fromString(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Visa status cannot be empty.");
        }
        try {
            return VisaStatus.valueOf(input.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                "Invalid visa status '" + input + "'. Valid values: ACTIVE, EXPIRED, PENDING."
            );
        }
    }
}
