//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    static void main(String[] args) {
        System.out.println(DNAAnalyzer.longestRepeatingSequence("abracadabra"));
        // abra

        System.out.println(DNAAnalyzer.longestRepeatingSequence("ATACTCGGTACTCT"));
        // TACTC

        System.out.println(DNAAnalyzer.longestRepeatingSequence("AAAAA"));
        // AAAA

        System.out.println(DNAAnalyzer.longestRepeatingSequence("ABCABC"));
        // ABC

        System.out.println(DNAAnalyzer.longestRepeatingSequence("ABCDE"));
        // ""

        System.out.println(DNAAnalyzer.longestRepeatingSequence(""));
        // ""
    }
}