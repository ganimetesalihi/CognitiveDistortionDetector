package classification;

import java.util.Set;

import detection.Match;

// Absolute words ("always", "never", "everything"...) are only strong evidence
// when the person talks about themselves: "I always fail" vs "the sun always rises".
public class AbsoluteWordRule extends DistortionRule {

    private static final Set<String> ABSOLUTES = Set.of(
            "always", "never", "everything", "nothing ever", "every time",
            "nobody", "everyone", "no one ever", "all the time", "everyone thinks", "completely");

    @Override
    public boolean appliesTo(Match m, String text) {
        return ABSOLUTES.contains(m.getPhrase());
    }

    @Override
    public double score(Match m, String text) {
        // split the sentence into words and look for I, me, my or myself
        String[] words = sentenceOf(m, text).replace('\u2019', '\'').split("[^a-z']+");
        for (String w : words) {
            if (w.equals("i") || w.equals("i'm") || w.equals("me") || w.equals("my") || w.equals("myself")) {
                return 1.5;   // the writer talks about themselves
            }
        }
        return 0.5;
    }

    @Override
    public String name() {
        return "absolute word";
    }
}