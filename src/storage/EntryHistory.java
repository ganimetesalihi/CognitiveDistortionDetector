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

// The journal history: entries kept in a skip list ordered by date,
// saved to a text file. Line format: date|distortion1;distortion2|text
public class EntryHistory {
    private final SkipList entries = new SkipList();

    public void addEntry(Entry entry) {
        entries.add(entry);
    }

    public List<Entry> all() {
        return entries.all();
    }

    public List<Entry> between(LocalDate from, LocalDate to) {
        return entries.range(from, to);
    }

    public int size() {
        return entries.size();
    }

    public void printAll() {
        print(all());
    }

    public static void print(List<Entry> list) {
        if (list.isEmpty()) {
            System.out.println("No entries.");
            return;
        }
        for (Entry e : list) {
            System.out.println(e);
        }
    }

    // How many entries contain each distortion
    public Map<String, Integer> countDistortions() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Entry e : all()) {
            for (String d : e.getDistortions()) {
                if (counts.containsKey(d)) {
                    counts.put(d, counts.get(d) + 1);
                } else {
                    counts.put(d, 1);
                }
            }
        }
        return counts;
    }

    public void saveToFile(String fileName) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Entry e : all()) {
            // '|' separates the fields, so it must not appear inside the text
            String text = e.getText().strip().replace("\r", "").replace("\n", " ").replace("|", "/");
            lines.add(e.getDate() + "|" + String.join(";", e.getDistortions()) + "|" + text);
        }
        SafeFile.write(fileName, lines);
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
                    List<String> found = new ArrayList<>();
                    if (!parts[1].isBlank()) {
                        found = Arrays.asList(parts[1].split(";"));
                    }
                    addEntry(new Entry(LocalDate.parse(parts[0]), parts[2], found));
                } else if (parts.length == 2) {
                    addEntry(new Entry(LocalDate.parse(parts[0]), parts[1], List.of()));
                } else if (!line.isBlank()) {
                    System.out.println("Skipping a history line in the wrong format: " + line);
                }
            } catch (DateTimeParseException ex) {
                System.out.println("Skipping history line with a bad date: " + line);
            }
        }
    }
}