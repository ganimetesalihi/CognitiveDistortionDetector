package classification;

import java.util.Set;

import detection.Match;

// A negated phrase is weak evidence: "it is not a disaster" is not catastrophizing.
public class NegationRule extends DistortionRule {

    private static final Set<String> NEGATIONS = Set.of(
            "not", "don't", "dont", "isn't", "wasn't", "no", "doesn't", "didn't");

    @Override
    public boolean appliesTo(Match m, String text) {
        return containsAny(wordsBefore(m, text, 3), NEGATIONS);
    }

    @Override
    public double score(Match m, String text) {
        return 0.2;
    }

    @Override
    public String name() {
        return "negated";
    }
}