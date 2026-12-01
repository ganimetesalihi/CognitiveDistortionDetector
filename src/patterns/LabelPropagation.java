package patterns;

// Label propagation (Raghavan, Albert and Kumara, 2007) for finding communities.
// Every node starts with its own label. Each node then takes the label with the
// largest total edge weight among its neighbors, until no label changes.
// Deterministic version: nodes are visited in a fixed order, and a node keeps its
// current label if it is among the strongest; otherwise the first strongest label wins.
public class LabelPropagation {

    public static final int MAX_ITERATIONS = 100;

    private int iterations = 0;

    public int[] run(CooccurrenceGraph graph) {
        int n = graph.size();
        int[] label = new int[n];
        for (int i = 0; i < n; i++) {
            label[i] = i;
        }

        boolean changed = true;
        iterations = 0;
        while (changed && iterations < MAX_ITERATIONS) {
            changed = false;
            iterations++;
            for (int v = 0; v < n; v++) {
                // weighted vote of the neighbors
                int[] votes = new int[n];
                boolean hasNeighbor = false;
                for (int u = 0; u < n; u++) {
                    if (u != v && graph.weight(v, u) > 0) {
                        votes[label[u]] += graph.weight(v, u);
                        hasNeighbor = true;
                    }
                }
                if (!hasNeighbor) {
                    continue;   // isolated node keeps its own label
                }
                int best = 0;
                for (int l = 0; l < n; l++) {
                    best = Math.max(best, votes[l]);
                }
                int newLabel = label[v];
                if (votes[label[v]] != best) {
                    for (int l = 0; l < n; l++) {
                        if (votes[l] == best) {
                            newLabel = l;
                            break;
                        }
                    }
                }
                if (newLabel != label[v]) {
                    label[v] = newLabel;
                    changed = true;
                }
            }
        }
        return label;
    }

    public int getIterations() {
        return iterations;
    }
}