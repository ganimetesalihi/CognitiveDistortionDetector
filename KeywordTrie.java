import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class KeywordTrie {

    // One letter-position in the tree
    private static class Node {
        Map<Character, Node> children = new HashMap<>();
        Node fail = null;                            // where to jump when the next letter doesn't match
        List<String> outputs = new ArrayList<>();   // phrases that end here
    }

    private final Node root = new Node();

    // Add a keyword, letter by letter
    public void addKeyword(String keyword, String distortion) {
        Node current = root;
        for (char c : keyword.toLowerCase().toCharArray()) {
            Node next = current.children.get(c);
            if (next == null) {
                next = new Node();
                current.children.put(c, next);
            }
            current = next;
        }
        current.outputs.add("\"" + keyword.toLowerCase() + "\" -> " + distortion);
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
                child.fail = (f == null) ? root : f.children.get(c);

                // Phrases that end at the fail node also end here
                child.outputs.addAll(child.fail.outputs);
                queue.add(child);
            }
        }
    }

    // Aho-Corasick search: ONE pass over the text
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
            for (String match : current.outputs) {
                System.out.println("Found " + match);
            }
        }
        return steps;
    }

    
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
                    System.out.println("Found " + current.outputs.get(0));
                }
            }
        }
        return steps;
    }
}