package detection;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class KeywordTrie {

    // One letter-position in the tree
    private static class Node {
        Map<Character, Node> children = new HashMap<>();
        Node fail = null; // where to jump when the next letter doesn't match
        List<Integer> outputs = new ArrayList<>(); // ids of the phrases that end here
    }

    private final Node root = new Node();
    private final List<String> phrases = new ArrayList<>(); // phrase text, by id
    private final List<String> distortions = new ArrayList<>(); // distortion category, by id

    // Add a keyword, letter by letter
    public void addKeyword(String keyword, String distortion) {
        String lower = keyword.toLowerCase();
        int id = phrases.size();
        phrases.add(lower);
        distortions.add(distortion);

        Node current = root;
        for (char c : lower.toCharArray()) {
            Node next = current.children.get(c);
            if (next == null) {
                next = new Node();
                current.children.put(c, next);
            }
            current = next;
        }
        current.outputs.add(id);
    }

    public int size() {
        return phrases.size();
    }

    // All distortion categories, in the order they first appear in the phrase file
    public List<String> categories() {
        return new ArrayList<>(new LinkedHashSet<>(distortions));
    }

    // Build failure links level by level (breadth-first)
    public void buildFailureLinks() {
        Queue<Node> queue = new ArrayDeque<>();
        for (Node child : root.children.values()) {
            child.fail = root;
            queue.add(child);
        }
        while (!queue.isEmpty()) {
            Node current = queue.poll();
            for (Map.Entry<Character, Node> e : current.children.entrySet()) {
                char c = e.getKey();
                Node child = e.getValue();

                // Follow failure links until we find a node that can continue with c
                Node f = current.fail;
                while (f != null && !f.children.containsKey(c)) {
                    f = f.fail;
                }
                if (f == null) {
                    child.fail = root;
                } else {
                    child.fail = f.children.get(c);
                }

                // Phrases that end at the fail node also end here
                child.outputs.addAll(child.fail.outputs);
                queue.add(child);
            }
        }
    }

    // Aho-Corasick search that returns whole-word matches only
    public List<Match> search(String text) {
        // lower case and straight apostrophes; both keep the length, so positions stay
        // correct
        String lower = text.toLowerCase().replace('\u2019', '\'');
        List<Match> matches = new ArrayList<>();
        Node current = root;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            while (current != root && !current.children.containsKey(c)) {
                current = current.fail;
            }
            current = current.children.getOrDefault(c, root);
            for (int id : current.outputs) {
                int start = i - phrases.get(id).length() + 1;
                if (isBoundary(lower, start - 1) && isBoundary(lower, i + 1)) {
                    matches.add(new Match(phrases.get(id), distortions.get(id), start, i));
                }
            }
        }
        return matches;
    }

    // True if position is outside the text or not a letter/digit
    private boolean isBoundary(String text, int position) {
        return position < 0 || position >= text.length()
                || !Character.isLetterOrDigit(text.charAt(position));
    }

    // Counts all matches (without the whole-word check), used to compare algorithms
    public int countAll(String text) {
        String lower = text.toLowerCase();
        Node current = root;
        int count = 0;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            while (current != root && !current.children.containsKey(c)) {
                current = current.fail;
            }
            current = current.children.getOrDefault(c, root);
            count += current.outputs.size();
        }
        return count;
    }

    // Aho-Corasick search with a step counter (used by the benchmark)
    public int findAll(String text) {
        String lower = text.toLowerCase();
        Node current = root;
        int steps = 0;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            while (current != root && !current.children.containsKey(c)) {
                current = current.fail;
                steps++;
            }
            current = current.children.getOrDefault(c, root);
            steps++;
            for (int id : current.outputs) {
                System.out.println("Found \"" + phrases.get(id) + "\" -> " + distortions.get(id));
            }
        }
        return steps;
    }

    // Old version: restart from every position (kept as a baseline)
    public int findAllNaive(String text) {
        String lower = text.toLowerCase();
        int steps = 0;
        for (int start = 0; start < lower.length(); start++) {
            Node current = root;
            for (int i = start; i < lower.length(); i++) {
                steps++;
                current = current.children.get(lower.charAt(i));
                if (current == null) {
                    break;
                }
                if (!current.outputs.isEmpty()) {
                    int id = current.outputs.get(0);
                    System.out.println("Found \"" + phrases.get(id) + "\" -> " + distortions.get(id));
                }
            }
        }
        return steps;
    }
}