package app;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import classification.Classifier;
import detection.KeywordTrie;
import detection.Match;
import storage.EntryHistory;
import storage.PhraseLoader;

// Console menu: the part of the program the user sees.
public class Main {

    private static final String PHRASE_FILE = "data/distortions.txt";
    private static final String HISTORY_FILE = "data/history.txt";

    public static void main(String[] args) throws IOException {
        // Build the detector once, at start-up
        KeywordTrie trie = new KeywordTrie();
        int loaded = PhraseLoader.loadInto(trie, PHRASE_FILE);
        trie.buildFailureLinks();
        Classifier classifier = new Classifier();

        EntryHistory history = new EntryHistory();
        history.loadFromFile(HISTORY_FILE);

        System.out.println("=== Cognitive Distortion Detector ===");
        System.out.println("Loaded " + loaded + " trigger phrases, " + history.size() + " past entries.");
        System.out.println("This is a self-reflection tool, not a diagnostic or clinical instrument.");

        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("1) Write a new entry");
            System.out.println("2) Show my history");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String choice = in.nextLine().strip();

            if (choice.equals("1")) {
                System.out.print("Your entry: ");
                String entry = in.nextLine().strip();
                if (entry.isEmpty()) {
                    System.out.println("Empty entry, nothing saved.");
                    continue;
                }
                analyze(entry, trie, classifier);
                history.addEntry(LocalDate.now(), entry);
                history.saveToFile(HISTORY_FILE);
                System.out.println("Entry saved.");
            } else if (choice.equals("2")) {
                history.printAll();
            } else if (choice.equals("0")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Please type 1, 2 or 0.");
            }
        }
    }

    // Detect and classify the distortions in one entry, and print the result
    private static void analyze(String entry, KeywordTrie trie, Classifier classifier) {
        List<Match> matches = trie.search(entry);
        if (matches.isEmpty()) {
            System.out.println("No distortions detected.");
            return;
        }
        System.out.println("Detected phrases:");
        Map<String, Double> totals = classifier.classify(entry, matches);
        List<String> strongest = classifier.strongest(totals);
        if (strongest.isEmpty()) {
            System.out.println("Only weak signals, no clear distortion.");
        } else {
            System.out.println("Strongest pattern: " + String.join(", ", strongest));
        }
    }
}