package storage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// One journal entry: when it was written, what it says,
// and which distortions were detected in it (total of at least 1.0).
public class Entry {
    private final LocalDate date;
    private final String text;
    private final List<String> distortions;

    public Entry(LocalDate date, String text, List<String> distortions) {
        this.date = date;
        this.text = text;
        this.distortions = new ArrayList<>(distortions);
    }

    public LocalDate getDate() { return date; }
    public String getText() { return text; }
    public List<String> getDistortions() { return distortions; }

    @Override
    public String toString() {
        String found = "none";
        if (!distortions.isEmpty()) {
            found = String.join(", ", distortions);
        }
        return date + ": " + text + "  [" + found + "]";
    }
}