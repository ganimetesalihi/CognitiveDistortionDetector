package detection;

public class Match {
    private final String phrase;
    private final String distortion;
    private final int start;
    private final int end;

    public Match(String phrase, String distortion, int start, int end) {
        this.phrase = phrase;
        this.distortion = distortion;
        this.start = start;
        this.end = end;
    }

    public String getDistortion() {
        return distortion;
    }
    public int getStart() {
        return start;
    }
    public int getEnd() {
        return end;
    }

    @Override 
    public String toString() {
        return "\"" + phrase + "\" -> " + distortion + " (characters " + start + "-" + end + ")";
    }

    
}
