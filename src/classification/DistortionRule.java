package classification;

import java.util.Set;

import detection.Match;

// A rule decides how much one detected phrase counts toward its distortion.
// Subclasses give different scores in different situations (polymorphism).
public abstract class DistortionRule {

    // Does this rule handle this match?
    public abstract boolean appliesTo(Match m, String text);

    // How much does this match count? (higher = stronger evidence)
    public abstract double score(Match m, String text);

    // Short name, shown in the output
    public abstract String name();

    // ----- helpers that all rules can use -----

    // The sentence that contains the match
    protected static String sentenceOf(Match m, String text) {
        int from = m.getStart();
        while (from > 0 && ".!?".indexOf(text.charAt(from - 1)) < 0) {
            from--;
        }
        int to = m.getEnd();
        while (to < text.length() - 1 && ".!?".indexOf(text.charAt(to + 1)) < 0) {
            to++;
        }
        return text.substring(from, to + 1).toLowerCase();
    }

    // Up to 'count' words just before the match, in the same part of the sentence
    // (stops at . ! ? , ; : so that "She didn't reply, so she must be angry" is not negated)
    protected static String[] wordsBefore(Match m, String text, int count) {
        int from = m.getStart();
        while (from > 0 && ".!?,;:".indexOf(text.charAt(from - 1)) < 0) {
            from--;
        }
        String before = text.substring(from, m.getStart()).toLowerCase().replace('\u2019', '\'').strip();
        if (before.isEmpty()) {
            return new String[0];
        }
        String[] all = before.split("[^a-z']+");
        int n = Math.min(count, all.length);
        String[] result = new String[n];
        for (int i = 0; i < n; i++) {
            result[i] = all[all.length - n + i];
        }
        return result;
    }

    protected static boolean containsAny(String[] words, Set<String> set) {
        for (String w : words) {
            if (set.contains(w)) {
                return true;
            }
        }
        return false;
    }
}