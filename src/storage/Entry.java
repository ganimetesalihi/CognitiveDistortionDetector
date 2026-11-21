package storage;

import java.time.LocalDate;
import java.util.List;

// One journal entry: when it was written, what it says,
// and which distortion(s) the classifier found strongest.
public class Entry {
    private final LocalDate date;
    private final String text;
    private final List<String> distortions;

    public Entry(LocalDate date, String text, List<String> distortions) {
        this.date = date;
        this.text = text;
        this.distortions = List.copyOf(distortions);
    }

    public LocalDate getDate() { return date; }
    public String getText() { return text; }
    public List<String> getDistortions() { return distortions; }

    @Override
    public String toString() {
        String found = distortions.isEmpty() ? "none" : String.join(", ", distortions);
        return date + ": " + text + "  [" + found + "]";
    }
}