import java.util.Objects;

public class DNAAnalyzer {

    public static String longestRepeatingSequence(String dna) {
        Objects.requireNonNull(dna, "DNA sequence cannot be null");

        int length = dna.length();
        int[] matchingLengths = new int[length];
        int maxLength = 0;
        int bestEndIndex = 0;

        for (int first = 0; first < length; first++) {
            for (int second = length - 1; second > first; second--) {
                matchingLengths[second] = calculateMatchingLength(dna, matchingLengths, first, second);

                if (matchingLengths[second] > maxLength) {
                    maxLength = matchingLengths[second];
                    bestEndIndex = first;
                }
            }
        }

        if (maxLength == 0) {
            return "";
        }

        return dna.substring(bestEndIndex - maxLength + 1, bestEndIndex + 1);
    }

    private static int calculateMatchingLength(String dna, int[] matchingLengths, int first, int second) {
        if (dna.charAt(first) != dna.charAt(second)) {
            return 0;
        }

        return matchingLengths[second - 1] + 1;
    }
}