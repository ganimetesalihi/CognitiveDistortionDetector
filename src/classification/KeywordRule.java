package classification;

import detection.Match;

// Default rule: every phrase counts, and longer phrases count more
// because they are more specific ("my life is ruined" > "ruined").
public class KeywordRule extends DistortionRule {

    @Override
    public boolean appliesTo(Match m, String text) {
        return true;   // fallback: handles every match
    }

    @Override
    public double score(Match m, String text) {
        int words = m.getPhrase().split(" ").length;
        return 1.0 + 0.25 * (words - 1);
    }

    @Override
    public String name() {
        return "keyword";
    }
}