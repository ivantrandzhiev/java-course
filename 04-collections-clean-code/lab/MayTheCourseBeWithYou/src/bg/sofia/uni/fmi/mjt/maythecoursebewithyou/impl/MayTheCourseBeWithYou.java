package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.MayTheCourseBeWithYouAPI;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;

import java.util.HashMap;
import java.util.Map;

import static bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl.EnrollmentValidator.validateStudent;
import static bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl.EnrollmentValidator.validateCourse;
import static bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl.EnrollmentValidator.ensureCourseNotEnlisted;
import static bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl.EnrollmentValidator.getEnrollmentOrThrow;

public class MayTheCourseBeWithYou implements MayTheCourseBeWithYouAPI {

    private final Map<String, CourseEnrollment> courses;
    private final Map<String, Student> students;
    private final StatisticsDashboard dashboard;

    public MayTheCourseBeWithYou() {
        this.courses = new HashMap<>();
        this.students = new HashMap<>();
        this.dashboard = new StatisticsDashboardImpl(courses, students);
    }

    @Override
    public void enlistCourse(Course course) {
        validateCourse(course);
        ensureCourseNotEnlisted(courses, course.code());

        courses.put(course.code(), new CourseEnrollment(course));
    }

    @Override
    public Course delistCourse(String courseCode) {
        CourseEnrollment enrollment = getEnrollmentOrThrow(courses, courseCode);

        courses.remove(courseCode);

        return enrollment.course();
    }

    @Override
    public boolean enroll(Student student, String courseCode) {
        validateStudent(student);
        CourseEnrollment enrollment = getEnrollmentOrThrow(courses, courseCode);

        boolean isSeated = enrollment.enroll(student.facultyNumber());
        students.putIfAbsent(student.facultyNumber(), student);

        return isSeated;
    }

    @Override
    public boolean drop(Student student, String courseCode) {
        validateStudent(student);
        CourseEnrollment enrollment = getEnrollmentOrThrow(courses, courseCode);

        return enrollment.drop(student.facultyNumber());
    }

    @Override
    public StatisticsDashboard getStatisticsDashboard() {
        return dashboard;
    }
}
