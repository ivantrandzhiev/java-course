package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import static bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl.EnrollmentValidator.getEnrollmentOrThrow;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.comparators.StudentLoadComparator;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.comparators.CourseContentionComparator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StatisticsDashboardImpl implements StatisticsDashboard {

    private final Map<String, CourseEnrollment> courses;
    private final Map<String, Student> students;

    StatisticsDashboardImpl(Map<String, CourseEnrollment> courses, Map<String, Student> students) {
        this.courses = Collections.unmodifiableMap(courses);
        this.students = Collections.unmodifiableMap(students);
    }

    private List<Student> resolveStudents(Collection<String> facultyNumbers) {
        List<Student> result = new ArrayList<>();

        for (String facultyNumber : facultyNumbers) {
            result.add(students.get(facultyNumber));
        }

        return result;
    }

    @Override
    public Set<Course> getMostContestedCourses() {

        List<Course> result = new ArrayList<>();
        Map<String, Integer> waitlistCounts = new HashMap<>();
        Map<String, Integer> seatedCounts = new HashMap<>();

        for (Map.Entry<String, CourseEnrollment> entry : courses.entrySet()) {
            String courseCode = entry.getKey();
            CourseEnrollment enrollment = entry.getValue();

            result.add(enrollment.course());

            waitlistCounts.put(courseCode, enrollment.waitlistCount());
            seatedCounts.put(courseCode, enrollment.seatedCount());
        }

        result.sort(new CourseContentionComparator(waitlistCounts, seatedCounts));

        return Collections.unmodifiableSet(new LinkedHashSet<>(result));
    }

    @Override
    public List<Student> getBusiestStudents() {
        Map<String, Integer> courseCounts = new HashMap<>();

        for (Map.Entry<String, CourseEnrollment> entry : courses.entrySet()) {
            for (String facultyNumber : entry.getValue().seatedIds()) {
                int count = courseCounts.getOrDefault(facultyNumber, 0);
                courseCounts.put(facultyNumber, count + 1);
            }
        }

        List<Student> result = new ArrayList<>(students.values());

        result.sort(new StudentLoadComparator(courseCounts));

        return Collections.unmodifiableList(result);
    }

    @Override
    public Map<String, Integer> countStudentsPerCourse() {

        Map<String, Integer> result = new HashMap<>();

        for (Map.Entry<String, CourseEnrollment> entry : courses.entrySet()) {
            result.put(entry.getKey(), entry.getValue().seatedCount());
        }

        return Collections.unmodifiableMap(result);
    }

    @Override
    public Set<Student> getEnrolledStudents(String courseCode) {

        CourseEnrollment enrollment = getEnrollmentOrThrow(courses, courseCode);

        Set<Student> result = new HashSet<>(resolveStudents(enrollment.seatedIds()));

        return Collections.unmodifiableSet(result);
    }

    @Override
    public List<Student> getWaitlist(String courseCode) {

        CourseEnrollment enrollment = getEnrollmentOrThrow(courses, courseCode);

        return Collections.unmodifiableList(resolveStudents(enrollment.waitlistIds()));
    }
}
