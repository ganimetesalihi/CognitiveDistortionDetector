package classification;

import java.util.Set;

import detection.Match;

// Absolute words ("always", "never", "everything"...) are only strong evidence
// when the person talks about themselves: "I always fail" vs "the sun always rises".
public class AbsoluteWordRule extends DistortionRule {

    private static final Set<String> ABSOLUTES = Set.of(
            "always", "never", "everything", "nothing ever", "every time",
            "nobody", "everyone thinks", "completely");

    @Override
    public boolean appliesTo(Match m, String text) {
        return ABSOLUTES.contains(m.getPhrase());
    }

    @Override
    public double score(Match m, String text) {
        String sentence = sentenceOf(m, text);
        boolean aboutSelf = sentence.matches(".*\\b(i|me|my|myself)\\b.*");
        return aboutSelf ? 1.5 : 0.5;
    }

    @Override
    public String name() {
        return "absolute word";
    }
}