package patterns;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Finds groups of distortions that tend to appear together (FR7):
// builds the co-occurrence graph, runs label propagation, and collects
// every group with at least two members.
public class DistortionGroups {

    // Fewer entries with two or more distortions than this: not enough data
    public static final int MIN_ENTRIES = 5;

    public static class Group {
        public final List<String> members;
        public final int support;   // entries containing at least two members

        Group(List<String> members, int support) {
            this.members = members;
            this.support = support;
        }
    }

    private final CooccurrenceGraph graph;
    private final List<List<String>> entries;

    public DistortionGroups(List<String> categories, List<List<String>> entryDistortions) {
        this.graph = new CooccurrenceGraph(categories);
        this.entries = entryDistortions;
        for (List<String> d : entryDistortions) {
            graph.addEntry(d);
        }
    }

    public boolean enoughData() {
        return graph.entriesWithSeveral() >= MIN_ENTRIES;
    }

    public int entriesWithSeveral() {
        return graph.entriesWithSeveral();
    }

    public List<Group> find() {
        int[] label = new LabelPropagation().run(graph);
        Map<Integer, List<String>> byLabel = new LinkedHashMap<>();
        for (int i = 0; i < graph.size(); i++) {
            if (!byLabel.containsKey(label[i])) {
                byLabel.put(label[i], new ArrayList<>());
            }
            byLabel.get(label[i]).add(graph.node(i));
        }
        List<Group> groups = new ArrayList<>();
        for (List<String> members : byLabel.values()) {
            if (members.size() >= 2) {
                groups.add(new Group(members, support(members)));
            }
        }
        return groups;
    }

    // Number of entries that contain at least two distortions of the group
    private int support(List<String> members) {
        int count = 0;
        for (List<String> d : entries) {
            int inGroup = 0;
            for (String m : members) {
                if (d.contains(m)) {
                    inGroup++;
                }
            }
            if (inGroup >= 2) {
                count++;
            }
        }
        return count;
    }
}
