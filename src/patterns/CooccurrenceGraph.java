package patterns;

import java.util.ArrayList;
import java.util.List;

// Weighted, undirected graph of distortions.
// Nodes = distortion categories. The weight of the edge between two categories
// is the number of entries in which both were detected.
public class CooccurrenceGraph {

    private final List<String> nodes;
    private final int[][] weight;
    private int entriesWithSeveral = 0;   // entries with two or more distortions

    public CooccurrenceGraph(List<String> categories) {
        this.nodes = new ArrayList<>(categories);
        this.weight = new int[nodes.size()][nodes.size()];
    }

    // Add one entry: every pair of its distortions gets +1 on their edge
    public void addEntry(List<String> distortions) {
        List<Integer> ids = new ArrayList<>();
        for (String d : distortions) {
            int id = nodes.indexOf(d);
            if (id >= 0 && !ids.contains(id)) {
                ids.add(id);
            }
        }
        if (ids.size() >= 2) {
            entriesWithSeveral++;
        }
        for (int a = 0; a < ids.size(); a++) {
            for (int b = a + 1; b < ids.size(); b++) {
                weight[ids.get(a)][ids.get(b)]++;
                weight[ids.get(b)][ids.get(a)]++;
            }
        }
    }

    public int size() {
        return nodes.size();
    }

    public String node(int i) {
        return nodes.get(i);
    }

    public int weight(int a, int b) {
        return weight[a][b];
    }

    public int entriesWithSeveral() {
        return entriesWithSeveral;
    }
}