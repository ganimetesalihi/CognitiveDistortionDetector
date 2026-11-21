package app;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import classification.Classifier;
import detection.KeywordTrie;
import detection.Match;
import insight.DailyInsight;
import storage.Entry;
import storage.EntryHistory;
import storage.PhraseLoader;
import storage.TipLoader;

// Console menu: the part of the program the user sees.
public class Main {

    private static final String PHRASE_FILE = "data/distortions.txt";
    private static final String HISTORY_FILE = "data/history.txt";
    private static final String TIPS_FILE = "data/insights.txt";
    private static final String INSIGHT_STATE_FILE = "data/insight_state.txt";

    public static void main(String[] args) throws IOException {
        // Build the detector once, at start-up
        KeywordTrie trie = new KeywordTrie();
        int loaded = PhraseLoader.loadInto(trie, PHRASE_FILE);
        trie.buildFailureLinks();
        Classifier classifier = new Classifier();

        EntryHistory history = new EntryHistory();
        history.loadFromFile(HISTORY_FILE);

        DailyInsight insight = new DailyInsight(TipLoader.load(TIPS_FILE));
        insight.load(INSIGHT_STATE_FILE);

        System.out.println("=== Cognitive Distortion Detector ===");
        System.out.println("Loaded " + loaded + " trigger phrases, " + history.size() + " past entries.");
        System.out.println("This is a self-reflection tool, not a diagnostic or clinical instrument.");

        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("1) Write a new entry");
            System.out.println("2) Show my history");
            System.out.println("3) Today's insight");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String choice = in.nextLine().strip();

            if (choice.equals("1")) {
                System.out.print("Your entry: ");
                String text = in.nextLine().strip();
                if (text.isEmpty()) {
                    System.out.println("Empty entry, nothing saved.");
                    continue;
                }
                List<String> strongest = analyze(text, trie, classifier);
                history.addEntry(new Entry(LocalDate.now(), text, strongest));
                history.saveToFile(HISTORY_FILE);
                System.out.println("Entry saved.");
            } else if (choice.equals("2")) {
                history.printAll();
            } else if (choice.equals("3")) {
                showInsight(insight, trie, history);
                insight.save(INSIGHT_STATE_FILE);
            } else if (choice.equals("0")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Please type 1, 2, 3 or 0.");
            }
        }
    }

    // Detect and classify the distortions in one entry; returns the strongest pattern(s)
    private static List<String> analyze(String entry, KeywordTrie trie, Classifier classifier) {
        List<Match> matches = trie.search(entry);
        if (matches.isEmpty()) {
            System.out.println("No distortions detected.");
            return List.of();
        }
        System.out.println("Detected phrases:");
        Map<String, Double> totals = classifier.classify(entry, matches);
        List<String> strongest = classifier.strongest(totals);
        if (strongest.isEmpty()) {
            System.out.println("Only weak signals, no clear distortion.");
        } else {
            System.out.println("Strongest pattern: " + String.join(", ", strongest));
        }
        return strongest;
    }

    // Show today's focus pattern, chosen fairly by stride scheduling
    private static void showInsight(DailyInsight insight, KeywordTrie trie, EntryHistory history) {
        Map<String, Integer> counts = history.countDistortions();
        String focus = insight.today(LocalDate.now(), trie.categories(), counts);
        System.out.println("Today's focus: " + focus);
        System.out.println("Tip: " + insight.tipFor(focus));
        System.out.println("(Found in " + counts.getOrDefault(focus, 0) + " of your " + history.size()
                + " entries; " + insight.ticketsFor(focus) + " tickets.)");
    }
}