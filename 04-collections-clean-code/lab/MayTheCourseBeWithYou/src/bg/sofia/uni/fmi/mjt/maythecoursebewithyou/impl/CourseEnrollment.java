package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.AlreadyEnrolledException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl.EnrollmentValidator.validateCourse;

class CourseEnrollment {

    private final Course course;
    private final Set<String> seated;
    private final Set<String> waitlist;

    CourseEnrollment(Course course) {
        validateCourse(course);

        this.course = course;
        this.seated = new HashSet<>();
        this.waitlist = new LinkedHashSet<>();
    }

    boolean enroll(String facultyNumber) {

        if (seated.contains(facultyNumber) || waitlist.contains(facultyNumber)) {
            throw new AlreadyEnrolledException("Student is already enrolled or waitlisted");
        }

        if (seated.size() < course.capacity()) {
            seated.add(facultyNumber);
            return true;
        }

        waitlist.add(facultyNumber);
        return false;
    }

    boolean drop(String facultyNumber) {

        if (waitlist.remove(facultyNumber)) {
            return true;
        }

        if (!seated.remove(facultyNumber)) {
            return false;
        }

        if (!waitlist.isEmpty()) {
            Iterator<String> iterator = waitlist.iterator();
            String nextStudent = iterator.next();

            iterator.remove();
            seated.add(nextStudent);
        }

        return true;
    }

    Course course() {
        return course;
    }

    int seatedCount() {
        return seated.size();
    }

    int waitlistCount() {
        return waitlist.size();
    }

    Set<String> seatedIds() {
        return Collections.unmodifiableSet(new HashSet<>(seated));
    }

    List<String> waitlistIds() {
        return Collections.unmodifiableList(new ArrayList<>(waitlist));
    }

}