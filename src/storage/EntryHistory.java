package storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Stores journal entries by date (several entries per day are allowed)
// and saves them to a text file. Line format: date|distortion1;distortion2|text
public class EntryHistory {
    private final Map<LocalDate, List<Entry>> entries = new TreeMap<>();
    private int count = 0;

    public void addEntry(Entry entry) {
        entries.computeIfAbsent(entry.getDate(), d -> new ArrayList<>()).add(entry);
        count++;
    }

    public void printAll() {
        if (entries.isEmpty()) {
            System.out.println("No entries yet.");
            return;
        }
        for (List<Entry> day : entries.values()) {
            for (Entry e : day) {
                System.out.println(e);
            }
        }
    }

    public int size() {
        return count;
    }

    // How many entries had each distortion as their strongest pattern
    public Map<String, Integer> countDistortions() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (List<Entry> day : entries.values()) {
            for (Entry e : day) {
                for (String d : e.getDistortions()) {
                    counts.merge(d, 1, Integer::sum);
                }
            }
        }
        return counts;
    }

    public void saveToFile(String fileName) throws IOException {
        List<String> lines = new ArrayList<>();
        for (List<Entry> day : entries.values()) {
            for (Entry e : day) {
                // '|' separates the fields, so it must not appear inside the text
                String text = e.getText().strip().replace("\r", "").replace("\n", " ").replace("|", "/");
                lines.add(e.getDate() + "|" + String.join(";", e.getDistortions()) + "|" + text);
            }
        }
        Files.write(Paths.get(fileName), lines);
    }

    // Reads entries back; bad lines are skipped.
    // Also reads the old format "date|text" (no distortions).
    public void loadFromFile(String fileName) throws IOException {
        Path path = Paths.get(fileName);
        if (!Files.exists(path)) {
            return;
        }
        for (String line : Files.readAllLines(path)) {
            String[] parts = line.split("\\|", 3);
            try {
                if (parts.length == 3) {
                    List<String> found = parts[1].isBlank()
                            ? List.of() : Arrays.asList(parts[1].split(";"));
                    addEntry(new Entry(LocalDate.parse(parts[0]), parts[2], found));
                } else if (parts.length == 2) {
                    addEntry(new Entry(LocalDate.parse(parts[0]), parts[1], List.of()));
                }
            } catch (DateTimeParseException ex) {
                System.out.println("Skipping history line with a bad date: " + line);
            }
        }
    }
}