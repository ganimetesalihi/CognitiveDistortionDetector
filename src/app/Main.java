import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        String entry = Files.readString(Paths.get("entry.txt")).strip();
        System.out.println("Entry: " + entry);
        System.out.println();

        // Build the detector from the phrase file
        KeywordTrie trie = new KeywordTrie();
        int loaded = PhraseLoader.loadInto(trie, "distortions.txt");
        trie.buildFailureLinks();
        System.out.println("Loaded " + loaded + " trigger phrases.");

        // Detect distortions in the entry
        List<Match> matches = trie.search(entry);
        if (matches.isEmpty()) {
            System.out.println("No distortions detected.");
        } else {
            for (Match m : matches) {
                System.out.println("Detected: " + m);
            }
        }
        System.out.println();

        // Save the entry in the history
        EntryHistory history = new EntryHistory();
        history.loadFromFile("history.txt");
        history.addEntry(LocalDate.now(), entry);
        history.printAll();
        System.out.println("Entries stored: " + history.size());
        history.saveToFile("history.txt");
    }
}
