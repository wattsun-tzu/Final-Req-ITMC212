package edu.university.enrollment.model;

import java.util.Objects;

/**
 * Immutable value object representing a university course and its credit units.
 * Eliminates the legacy bug where dropping a course hardcoded subtracting 3 units.
 */
public final class Course {
    private final String code;
    private final int units;

    public Course(String code, int units) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code must not be empty.");
        }
        if (units < 0) {
            throw new IllegalArgumentException("Course units cannot be negative.");
        }
        this.code = code.trim().toUpperCase();
        this.units = units;
    }

    public String getCode() {
        return code;
    }

    public int getUnits() {
        return units;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course course = (Course) o;
        return code.equalsIgnoreCase(course.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code.toUpperCase());
    }

    @Override
    public String toString() {
        return units > 0 ? code + " (" + units + "u)" : code + " [AUDIT]";
    }
}
