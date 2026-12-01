package app;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import classification.Classifier;
import detection.KeywordTrie;
import detection.Match;
import insight.DailyInsight;
import patterns.DistortionGroups;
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
        // Build the detector once, at start-up (FR2)
        KeywordTrie trie = new KeywordTrie();
        int loaded;
        try {
            loaded = PhraseLoader.loadInto(trie, PHRASE_FILE);
        } catch (NoSuchFileException e) {
            System.out.println("The phrase file " + PHRASE_FILE + " was not found.");
            System.out.println("Entries cannot be analyzed without it, so the application stops.");
            return;
        }
        trie.buildFailureLinks();
        Classifier classifier = new Classifier();
        Map<String, String> tips = TipLoader.load(TIPS_FILE);

        EntryHistory history = new EntryHistory();
        history.loadFromFile(HISTORY_FILE);   // FR8

        DailyInsight insight = new DailyInsight(tips);
        insight.load(INSIGHT_STATE_FILE);

        System.out.println("=== Cognitive Distortion Detector ===");
        System.out.println("Loaded " + loaded + " trigger phrases, " + history.size() + " past entries.");
        System.out.println("This is a self-reflection tool, not a diagnostic or clinical instrument.");

        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("1) Write a new entry");
            System.out.println("2) Show all entries");
            System.out.println("3) Show entries between two dates");
            System.out.println("4) Today's insight");
            System.out.println("5) Groups of distortions");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            if (!in.hasNextLine()) {
                break;
            }
            String choice = in.nextLine().strip();

            if (choice.equals("1")) {
                System.out.print("Your entry: ");
                String text = in.nextLine().strip();
                if (text.isEmpty()) {
                    System.out.println("Empty entry, nothing saved.");
                    continue;
                }
                List<String> found = analyze(text, trie, classifier, tips);
                history.addEntry(new Entry(LocalDate.now(), text, found));
                history.saveToFile(HISTORY_FILE);
                System.out.println("Entry saved.");
            } else if (choice.equals("2")) {
                history.printAll();
            } else if (choice.equals("3")) {
                showRange(in, history);
            } else if (choice.equals("4")) {
                showInsight(insight, trie, history);
                insight.save(INSIGHT_STATE_FILE);
            } else if (choice.equals("5")) {
                showGroups(trie, history);
            } else if (choice.equals("0")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Please type 1, 2, 3, 4, 5 or 0.");
            }
        }
    }

    // FR3 + FR4: detect and classify the distortions in one entry.
    // Returns every category whose total reaches the minimum score.
    private static List<String> analyze(String entry, KeywordTrie trie, Classifier classifier,
                                        Map<String, String> tips) {
        List<Match> matches = trie.search(entry);
        if (matches.isEmpty()) {
            System.out.println("No distortions detected.");
            return List.of();
        }
        System.out.println("Detected phrases:");
        Map<String, Double> totals = classifier.classify(entry, matches, true);
        List<String> strongest = classifier.strongest(totals);
        if (strongest.isEmpty()) {
            System.out.println("Only weak signals, no clear distortion.");
        } else {
            System.out.println("Most likely distortion: " + String.join(", ", strongest));
            for (String s : strongest) {
                System.out.println("Tip (" + s + "): " + tips.getOrDefault(s, "Ask yourself: is this thought really true?"));
            }
        }
        return classifier.detected(totals);
    }

    // FR5: entries of one date or of a date range
    private static void showRange(Scanner in, EntryHistory history) {
        LocalDate from = askDate(in, "From date (YYYY-MM-DD): ", null);
        if (from == null) {
            return;
        }
        LocalDate to = askDate(in, "To date (YYYY-MM-DD, empty = same day): ", from);
        if (to == null) {
            return;
        }
        if (to.isBefore(from)) {
            System.out.println("The start date is after the end date.");
            return;
        }
        List<Entry> found = history.between(from, to);
        if (found.isEmpty()) {
            System.out.println("There are no entries in this period.");
        } else {
            EntryHistory.print(found);
        }
    }

    // Asks until a valid date is typed; empty input returns 'empty' (null = cancel)
    private static LocalDate askDate(Scanner in, String prompt, LocalDate empty) {
        while (true) {
            System.out.print(prompt);
            if (!in.hasNextLine()) {
                return null;
            }
            String s = in.nextLine().strip();
            if (s.isEmpty()) {
                return empty;
            }
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                System.out.println("That is not a valid date. Please use the format YYYY-MM-DD, e.g. 2026-11-30.");
            }
        }
    }

    // FR6: today's focus pattern, chosen fairly by stride scheduling
    private static void showInsight(DailyInsight insight, KeywordTrie trie, EntryHistory history) {
        Map<String, Integer> counts = history.countDistortions();
        String focus = insight.today(LocalDate.now(), trie.categories(), counts);
        System.out.println("Today's focus: " + focus);
        System.out.println("Tip: " + insight.tipFor(focus));
        System.out.println("(Found in " + counts.getOrDefault(focus, 0) + " of your " + history.size()
                + " entries; " + insight.ticketsFor(focus) + " tickets.)");
    }

    // FR7: groups of distortions found with label propagation
    private static void showGroups(KeywordTrie trie, EntryHistory history) {
        List<List<String>> perEntry = new ArrayList<>();
        for (Entry e : history.all()) {
            perEntry.add(e.getDistortions());
        }
        DistortionGroups groups = new DistortionGroups(trie.categories(), perEntry);
        if (!groups.enoughData()) {
            System.out.println("Not enough data yet: groups need at least " + DistortionGroups.MIN_ENTRIES
                    + " entries with two or more distortions (you have " + groups.entriesWithSeveral() + ").");
            return;
        }
        List<DistortionGroups.Group> found = groups.find();
        if (found.isEmpty()) {
            System.out.println("No groups found: your distortions do not tend to appear together.");
            return;
        }
        int i = 1;
        for (DistortionGroups.Group g : found) {
            System.out.println("Group " + i + ": " + String.join(", ", g.members)
                    + " (appear together in " + g.support + " entries)");
            i++;
        }
    }
}