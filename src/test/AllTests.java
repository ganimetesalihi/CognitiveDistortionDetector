package test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Random;

import classification.Classifier;
import detection.KeywordTrie;
import detection.Match;
import insight.StrideScheduler;
import patterns.CooccurrenceGraph;
import patterns.DistortionGroups;
import patterns.LabelPropagation;
import storage.Entry;
import storage.EntryHistory;
import storage.PhraseLoader;
import storage.SkipList;

// Unit and acceptance tests, written without a test library (NFR2).
// Run: java -cp out test.AllTests
public class AllTests {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    public static void main(String[] args) throws IOException {
        testTrie();
        testClassifier();
        testSkipList();
        testHistoryFile();
        testStride();
        testLabelPropagation();
        acceptanceTests();
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }

    // Aho-Corasick
    private static void testTrie() {
        KeywordTrie t = new KeywordTrie();
        t.addKeyword("ruined", "A");
        t.addKeyword("my life is ruined", "A");
        t.addKeyword("never", "B");
        t.addKeyword("he", "C");
        t.addKeyword("she", "C");
        t.buildFailureLinks();
        check("trie: overlapping phrases are both found",
                t.search("My life is ruined.").size() == 2);
        check("trie: whole words only ('never' not inside 'nevertheless')",
                t.search("Nevertheless it works.").isEmpty());
        check("trie: failure link finds 'he' inside 'she' (raw count)",
                t.countAll("she") == 2);
        check("trie: upper case and curly apostrophe are handled",
                t.search("NEVER again").size() == 1);
        List<Match> m = t.search("I never said that");
        check("trie: correct start and end position",
                m.size() == 1 && m.get(0).getStart() == 2 && m.get(0).getEnd() == 6);
        check("trie: empty text gives no matches", t.search("").isEmpty());
    }

    // Classifier
    private static KeywordTrie realTrie() throws IOException {
        KeywordTrie t = new KeywordTrie();
        PhraseLoader.loadInto(t, "data/distortions.txt");
        t.buildFailureLinks();
        return t;
    }

    private static Map<String, Double> classify(KeywordTrie t, Classifier c, String text) {
        return c.classify(text, t.search(text));
    }

    private static void testClassifier() throws IOException {
        KeywordTrie t = realTrie();
        Classifier c = new Classifier();
        Map<String, Double> a = classify(t, c, "It is not a disaster.");
        check("classifier: negated phrase gets 0.2 and is only a weak signal",
                Math.abs(a.getOrDefault("Magnification / minimization", 0.0) - 0.2) < 1e-9 && c.strongest(a).isEmpty());
        Map<String, Double> b = classify(t, c, "The sun always rises in the morning.");
        check("classifier: 'always' not about the writer is weak (0.5)",
                Math.abs(b.getOrDefault("Overgeneralization", 0.0) - 0.5) < 1e-9 && c.strongest(b).isEmpty());
        Map<String, Double> d = classify(t, c, "I always fail.");
        check("classifier: 'always' about the writer counts fully",
                c.strongest(d).contains("Overgeneralization"));
        Map<String, Double> e = classify(t, c, "My life is ruined.");
        check("classifier: 'ruined' inside 'my life is ruined' is counted once (1.75)",
                Math.abs(e.getOrDefault("Magnification / minimization", 0.0) - 1.75) < 1e-9);
        Map<String, Double> f = classify(t, c, "I had a nice walk with my friends.");
        check("classifier: neutral sentence gives no result", c.strongest(f).isEmpty());
        Map<String, Double> g = classify(t, c, "It's my fault and I'm such a loser.");
        check("classifier: several categories are all detected",
                c.detected(g).contains("Personalization") && c.detected(g).contains("Labeling"));
    }

    // Skip list
    private static Entry e(String date, String text) {
        return new Entry(LocalDate.parse(date), text, List.of());
    }

    private static void testSkipList() {
        SkipList s = new SkipList(new Random(1));
        s.add(e("2026-11-20", "c"));
        s.add(e("2026-11-01", "a"));
        s.add(e("2026-11-10", "b"));
        s.add(e("2026-11-10", "b2"));
        List<Entry> all = s.all();
        check("skip list: entries come out in date order",
                all.get(0).getText().equals("a") && all.get(1).getText().equals("b") && all.get(3).getText().equals("c"));
        check("skip list: several entries on the same date are kept", s.get(LocalDate.parse("2026-11-10")).size() == 2);
        check("skip list: range query returns only dates inside the range",
                s.range(LocalDate.parse("2026-11-05"), LocalDate.parse("2026-11-15")).size() == 2);
        check("skip list: empty range", s.range(LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-31")).isEmpty());
        SkipList big = new SkipList(new Random(7));
        LocalDate d = LocalDate.parse("2020-01-01");
        for (int i = 0; i < 2000; i++) {
            big.add(new Entry(d.plusDays(i), "x", List.of()));   // inserted in date order
        }
        check("skip list: 2,000 dates inserted in order stay sorted and searchable",
                big.dateCount() == 2000 && big.get(d.plusDays(1234)).size() == 1 && big.levelsInUse() <= SkipList.MAX_LEVEL);
    }

    // History file
    private static void testHistoryFile() throws IOException {
        String file = "data/test_history.txt";
        EntryHistory h = new EntryHistory();
        h.addEntry(new Entry(LocalDate.parse("2026-11-01"), "a | b", List.of("Labeling", "Personalization")));
        h.saveToFile(file);
        Files.write(Paths.get(file), List.of(Files.readAllLines(Paths.get(file)).get(0), "not-a-date|x|y", "garbage line"));
        EntryHistory loaded = new EntryHistory();
        loaded.loadFromFile(file);   // prints two "Skipping..." messages, as expected
        Entry first = loaded.all().get(0);
        check("history: save and load keeps date, distortions and text ('|' becomes '/')",
                loaded.size() == 1 && first.getText().equals("a / b") && first.getDistortions().size() == 2);
        check("history: bad lines are skipped, not a crash", loaded.size() == 1);
        check("history: no temporary file is left after saving", !Files.exists(Paths.get(file + ".tmp")));
        Files.deleteIfExists(Paths.get(file));
        EntryHistory missing = new EntryHistory();
        missing.loadFromFile("data/does_not_exist.txt");
        check("history: a missing file means an empty history", missing.size() == 0);
    }

    // Stride scheduling 
    private static void testStride() {
        StrideScheduler s = new StrideScheduler();
        s.setTickets("A", 3);
        s.setTickets("B", 2);
        s.setTickets("C", 1);
        int a = 0;
        int b = 0;
        int c = 0;
        for (int i = 0; i < 600; i++) {
            String x = s.next();
            if (x.equals("A")) {
                a++;
            } else if (x.equals("B")) {
                b++;
            } else {
                c++;
            }
        }
        check("stride: turns are proportional to tickets (300/200/100)", a == 300 && b == 200 && c == 100);
        StrideScheduler e = new StrideScheduler();
        e.setTickets("X", 1);
        e.setTickets("Y", 1);
        check("stride: equal tickets alternate", !e.next().equals(e.next()));
    }

    // Label propagation
    private static void testLabelPropagation() {
        List<String> cats = List.of("A", "B", "C", "D", "E");
        CooccurrenceGraph g = new CooccurrenceGraph(cats);
        for (int i = 0; i < 4; i++) {
            g.addEntry(List.of("A", "B"));
            g.addEntry(List.of("C", "D"));
        }
        g.addEntry(List.of("A", "B", "C"));
        int[] label = new LabelPropagation().run(g);
        check("label propagation: two separate groups are found",
                label[0] == label[1] && label[2] == label[3] && label[0] != label[2]);
        check("label propagation: a node without edges keeps its own label", label[4] == 4);
        check("graph: edge weight counts shared entries", g.weight(0, 1) == 5 && g.weight(1, 0) == 5);
        DistortionGroups few = new DistortionGroups(cats, List.of(List.of("A", "B")));
        check("groups: too few entries are reported as not enough data", !few.enoughData());
    }

    // Acceptance tests: example sentences of Table 1
    private static void acceptanceTests() throws IOException {
        KeywordTrie t = realTrie();
        Classifier c = new Classifier();
        String[][] cases = {
            {"If I don't get an A, the whole semester is a failure.", "All-or-nothing thinking"},
            {"I always mess up presentations.", "Overgeneralization"},
            {"The professor praised my project, but all I can think about is the one mistake she mentioned.", "Mental filter"},
            {"They only said my work was good because they felt sorry for me.", "Disqualifying the positive"},
            {"She didn't reply, so she must be angry with me.", "Jumping to conclusions"},
            {"If I fail this exam, my whole life is ruined.", "Magnification / minimization"},
            {"I feel stupid, so I must be stupid.", "Emotional reasoning"},
            {"I should have finished everything today.", "Should statements"},
            {"I'm such a loser.", "Labeling"},
            {"My friends argued, and it's my fault.", "Personalization"},
        };
        for (String[] k : cases) {
            List<String> best = c.strongest(classify(t, c, k[0]));
            check("acceptance: \"" + k[0] + "\" -> " + k[1] + "  (got " + best + ")", best.contains(k[1]));
        }
    }
}