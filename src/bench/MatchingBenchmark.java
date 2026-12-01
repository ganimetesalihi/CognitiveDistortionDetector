package bench;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import classification.Classifier;
import detection.KeywordTrie;
import detection.Match;
import storage.PhraseLoader;

// Compares the time of naive search, KMP per phrase and Aho-Corasick on a 1,000-word text
// while the number of phrases grows (10, 100, 1,000), and checks NFR1
// (analyzing an entry of up to 1,000 words takes less than one second).
public class MatchingBenchmark {

    private static final int RUNS = 20;   // each time is the average of 20 runs

    private static final String[] WORDS = {
        "i", "the", "a", "and", "to", "my", "was", "it", "day", "work", "today", "friend", "class",
        "exam", "felt", "think", "about", "never", "always", "really", "good", "bad", "time", "home",
        "again", "they", "she", "he", "said", "nothing", "everything", "ruined", "should", "fault",
        "people", "know", "maybe", "tired", "happy", "sad", "worst", "perfect", "life", "night"
    };

    public static void main(String[] args) throws IOException {
        // A 1,000-word text made of common words; the fixed seed gives the same text every run
        Random random = new Random(42);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append(WORDS[random.nextInt(WORDS.length)]);
            if (i % 12 == 11) {
                sb.append(". ");
            } else {
                sb.append(" ");
            }
        }
        String text = sb.toString();

        // The real trigger phrases from the taxonomy file
        List<String> taxonomy = new ArrayList<>();
        for (String line : Files.readAllLines(Paths.get("data/distortions.txt"))) {
            if (!line.startsWith("#") && line.contains("|")) {
                taxonomy.add(line.split("\\|", 2)[1].strip());
            }
        }

        System.out.println("Text: 1,000 words, " + text.length() + " characters");
        System.out.println("Phrases | Naive (ms) | KMP per phrase (ms) | Aho-Corasick (ms) | Matches (all three)");
        int[] sizes = {10, 100, 1000};
        for (int k : sizes) {
            List<String> phrases = new ArrayList<>();
            for (int i = 0; i < k; i++) {
                if (i < taxonomy.size()) {
                    phrases.add(taxonomy.get(i));
                } else {   // more realistic two-word phrases
                    phrases.add(WORDS[random.nextInt(WORDS.length)] + " " + WORDS[random.nextInt(WORDS.length)]);
                }
            }
            KeywordTrie trie = new KeywordTrie();
            for (String p : phrases) {
                trie.addKeyword(p, "Test");
            }
            trie.buildFailureLinks();

            // warm-up runs (Java gets faster after the first runs)
            for (int i = 0; i < 5; i++) {
                BaselineMatchers.naiveCount(text, phrases);
                BaselineMatchers.kmpCount(text, phrases);
                trie.countAll(text);
            }

            long start = System.nanoTime();
            int naiveMatches = 0;
            for (int i = 0; i < RUNS; i++) {
                naiveMatches = BaselineMatchers.naiveCount(text, phrases);
            }
            double naiveMs = (System.nanoTime() - start) / 1e6 / RUNS;

            start = System.nanoTime();
            int kmpMatches = 0;
            for (int i = 0; i < RUNS; i++) {
                kmpMatches = BaselineMatchers.kmpCount(text, phrases);
            }
            double kmpMs = (System.nanoTime() - start) / 1e6 / RUNS;

            start = System.nanoTime();
            int acMatches = 0;
            for (int i = 0; i < RUNS; i++) {
                acMatches = trie.countAll(text);
            }
            double acMs = (System.nanoTime() - start) / 1e6 / RUNS;

            String matches = String.valueOf(acMatches);
            if (naiveMatches != acMatches || kmpMatches != acMatches) {
                matches = "DIFFERENT!";
            }
            System.out.printf("%d | %.3f | %.3f | %.3f | %s%n", k, naiveMs, kmpMs, acMs, matches);
        }

        // NFR1: full analysis (search + classification) of a 1,000-word entry
        KeywordTrie trie = new KeywordTrie();
        PhraseLoader.loadInto(trie, "data/distortions.txt");
        trie.buildFailureLinks();
        Classifier classifier = new Classifier();
        for (int i = 0; i < 5; i++) {
            classifier.classify(text, trie.search(text));
        }
        long start = System.nanoTime();
        for (int i = 0; i < RUNS; i++) {
            List<Match> found = trie.search(text);
            Map<String, Double> totals = classifier.classify(text, found);
            classifier.strongest(totals);
        }
        double fullMs = (System.nanoTime() - start) / 1e6 / RUNS;
        System.out.printf("NFR1: analyzing a 1,000-word entry took %.3f ms (limit: 1,000 ms)%n", fullMs);
    }
}