package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseAlreadyEnrolledException;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseNotEnlistedException;

import java.util.Map;

final class EnrollmentValidator {

    private EnrollmentValidator() {

    }

    static void validateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
    }

    static void validateCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
    }

    static void validateCourseCode(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be null or blank");
        }
    }

    static void ensureCourseNotEnlisted(Map<String, CourseEnrollment> courses, String courseCode) {
        if (courses.containsKey(courseCode)) {
            throw new CourseAlreadyEnrolledException("Course is already enlisted");
        }
    }

    static CourseEnrollment getEnrollmentOrThrow(Map<String, CourseEnrollment> courses, String courseCode) {
        validateCourseCode(courseCode);
        CourseEnrollment enrollment = courses.get(courseCode);

        if (enrollment == null) {
            throw new CourseNotEnlistedException("Course is not enlisted");
        }

        return enrollment;
    }
}
