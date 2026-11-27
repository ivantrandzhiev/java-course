package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.comparators;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;

import java.util.Comparator;
import java.util.Map;

public class CourseContentionComparator implements Comparator<Course> {

    private final Map<String, Integer> waitlistCounts;
    private final Map<String, Integer> seatedCounts;

    public CourseContentionComparator(Map<String, Integer> waitlistCounts, Map<String, Integer> seatedCounts) {
        this.waitlistCounts = waitlistCounts;
        this.seatedCounts = seatedCounts;
    }

    @Override
    public int compare(Course first, Course second) {
        int firstWaitlist = waitlistCounts.get(first.code());
        int secondWaitlist = waitlistCounts.get(second.code());

        if (firstWaitlist != secondWaitlist) {
            return Integer.compare(secondWaitlist, firstWaitlist);
        }

        int firstSeated = seatedCounts.get(first.code());
        int secondSeated = seatedCounts.get(second.code());

        if (firstSeated != secondSeated) {
            return Integer.compare(secondSeated, firstSeated);
        }

        int titleComparison = first.title().compareTo(second.title());

        if (titleComparison != 0) {
            return titleComparison;
        }

        return first.code().compareTo(second.code());
    }
}