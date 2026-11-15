package detection;

// One detected trigger phrase in a piece of text
public class Match {
    private final String phrase;
    private final String distortion;
    private final int start;   // index of the first character
    private final int end;     // index of the last character

    public Match(String phrase, String distortion, int start, int end) {
        this.phrase = phrase;
        this.distortion = distortion;
        this.start = start;
        this.end = end;
    }

    public String getPhrase() { return phrase; }
    public String getDistortion() { return distortion; }
    public int getStart() { return start; }
    public int getEnd() { return end; }

    @Override
    public String toString() {
        return "\"" + phrase + "\" -> " + distortion + " (characters " + start + "-" + end + ")";
    }
} 