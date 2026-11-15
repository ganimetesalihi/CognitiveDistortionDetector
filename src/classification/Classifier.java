package classification;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import detection.Match;

// Weighted conflict-resolution classifier.
// 1) Drops a match if a longer match covers it ("ruined" inside "my life is ruined").
// 2) Scores each remaining match with the first rule that applies.
// 3) Adds the scores per distortion category; the highest total wins.
public class Classifier {

    // Totals below this are too weak to report
    public static final double MIN_SCORE = 1.0;

    // Order matters: the first rule that applies is used
    private final List<DistortionRule> rules = List.of(
            new NegationRule(),
            new AbsoluteWordRule(),
            new KeywordRule());

    // Scores every match, prints how each was judged, returns the total per category
    public Map<String, Double> classify(String text, List<Match> matches) {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (Match m : removeCovered(matches)) {
            DistortionRule rule = ruleFor(m, text);
            double s = rule.score(m, text);
            System.out.printf("  %-22s %-26s %.2f (%s)%n",
                    "\"" + m.getPhrase() + "\"", m.getDistortion(), s, rule.name());
            totals.merge(m.getDistortion(), s, Double::sum);
        }
        return totals;
    }

    // The category (or categories, if tied) with the highest total
    public List<String> strongest(Map<String, Double> totals) {
        List<String> best = new ArrayList<>();
        double bestScore = MIN_SCORE - 1e-9;
        for (Map.Entry<String, Double> e : totals.entrySet()) {
            if (e.getValue() > bestScore + 1e-9) {
                best.clear();
                best.add(e.getKey());
                bestScore = e.getValue();
            } else if (Math.abs(e.getValue() - bestScore) < 1e-9) {
                best.add(e.getKey());
            }
        }
        return best;
    }

    private DistortionRule ruleFor(Match m, String text) {
        for (DistortionRule r : rules) {
            if (r.appliesTo(m, text)) {
                return r;
            }
        }
        return rules.get(rules.size() - 1);
    }

    // Remove matches that lie completely inside a longer match
    private List<Match> removeCovered(List<Match> matches) {
        List<Match> kept = new ArrayList<>();
        for (Match a : matches) {
            boolean covered = false;
            for (Match b : matches) {
                boolean inside = a.getStart() >= b.getStart() && a.getEnd() <= b.getEnd();
                boolean longer = (b.getEnd() - b.getStart()) > (a.getEnd() - a.getStart());
                if (a != b && inside && longer) {
                    covered = true;
                    break;
                }
            }
            if (!covered) {
                kept.add(a);
            }
        }
        return kept;
    }
}