package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.comparators;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;

import java.util.Comparator;
import java.util.Map;

public class StudentLoadComparator implements Comparator<Student> {

    private final Map<String, Integer> courseCounts;

    public StudentLoadComparator(Map<String, Integer> courseCounts) {
        this.courseCounts = courseCounts;
    }

    @Override
    public int compare(Student first, Student second) {
        int firstCount = courseCounts.getOrDefault(first.facultyNumber(), 0);
        int secondCount = courseCounts.getOrDefault(second.facultyNumber(), 0);

        if (firstCount != secondCount) {
            return Integer.compare(secondCount, firstCount);
        }

        return first.facultyNumber().compareTo(second.facultyNumber());
    }
}
