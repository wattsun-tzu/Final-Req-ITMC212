package edu.university.enrollment.interfaces;

/**
 * Capability interface for university entities requiring academic, financial,
 * or campus clearance verification.
 */
public interface Clearable {
    boolean isCleared();
    String evaluateClearance();
}
