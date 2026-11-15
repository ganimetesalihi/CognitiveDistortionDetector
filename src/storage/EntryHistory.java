package storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Stores journal entries by date (several entries per day are allowed)
// and saves them to a text file.
public class EntryHistory {
    private final Map<LocalDate, List<String>> entries = new TreeMap<>();
    private int count = 0;

    public void addEntry(LocalDate date, String text) {
        entries.computeIfAbsent(date, d -> new ArrayList<>()).add(text);
        count++;
    }

    public void printAll() {
        if (entries.isEmpty()) {
            System.out.println("No entries yet.");
            return;
        }
        for (Map.Entry<LocalDate, List<String>> e : entries.entrySet()) {
            for (String text : e.getValue()) {
                System.out.println(e.getKey() + ": " + text);
            }
        }
    }

    public int size() {
        return count;
    }

    // Save every entry as one line: date|text
    public void saveToFile(String fileName) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<LocalDate, List<String>> e : entries.entrySet()) {
            for (String text : e.getValue()) {
                String oneLine = text.strip().replace("\r", "").replace("\n", " ");
                lines.add(e.getKey() + "|" + oneLine);
            }
        }
        Files.write(Paths.get(fileName), lines);
    }

    // Read entries back from the file, if it exists; bad lines are skipped
    public void loadFromFile(String fileName) throws IOException {
        Path path = Paths.get(fileName);
        if (!Files.exists(path)) {
            return;
        }
        for (String line : Files.readAllLines(path)) {
            String[] parts = line.split("\\|", 2);
            if (parts.length != 2) {
                continue;
            }
            try {
                addEntry(LocalDate.parse(parts[0]), parts[1]);
            } catch (java.time.format.DateTimeParseException ex) {
                System.out.println("Skipping history line with a bad date: " + line);
            }
        }
    }
}