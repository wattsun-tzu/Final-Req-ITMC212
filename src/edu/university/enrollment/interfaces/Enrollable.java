package edu.university.enrollment.interfaces;

import edu.university.enrollment.model.Course;
import java.util.List;

/**
 * Capability interface for university entities that can enroll in and drop courses.
 * Segregated from billing and payroll concerns (Interface Segregation Principle).
 */
public interface Enrollable {
    boolean enrollCourse(Course course);
    boolean dropCourse(String courseCode);
    List<Course> getEnrolledCourses();
}
