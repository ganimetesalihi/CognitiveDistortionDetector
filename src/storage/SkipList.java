package storage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Skip list (Pugh, 1990): a sorted linked list of dates with random "express lanes".
// Level 0 contains every date in order. Each node also appears on higher levels
// with probability 1/2 per level (a coin flip), up to MAX_LEVEL levels.
// Search, insert: O(log n) expected. Range query: O(log n + r).
// Each node holds one date and all entries written on that date.
public class SkipList {

    public static final int MAX_LEVEL = 16;

    private static class Node {
        final LocalDate date;
        final List<Entry> entries = new ArrayList<>();
        final Node[] next;

        Node(LocalDate date, int levels) {
            this.date = date;
            this.next = new Node[levels];
        }
    }

    private final Node head = new Node(null, MAX_LEVEL);   // start of every level
    private final Random random;
    private int levels = 1;      // number of levels currently in use
    private int dateCount = 0;   // number of different dates
    private int entryCount = 0;  // number of entries

    public SkipList() {
        this(new Random());
    }

    // A fixed Random makes the structure repeatable (used in tests)
    public SkipList(Random random) {
        this.random = random;
    }

    // Coin flips: level 1 always, each further level with probability 1/2
    private int randomLevel() {
        int level = 1;
        while (level < MAX_LEVEL && random.nextBoolean()) {
            level++;
        }
        return level;
    }

    public void add(Entry entry) {
        LocalDate date = entry.getDate();
        Node[] update = new Node[MAX_LEVEL];   // last node before the new one, on each level
        Node x = head;
        for (int i = levels - 1; i >= 0; i--) {
            while (x.next[i] != null && x.next[i].date.isBefore(date)) {
                x = x.next[i];   // move right
            }
            update[i] = x;       // then drop down one level
        }

        Node found = x.next[0];
        if (found != null && found.date.equals(date)) {
            found.entries.add(entry);   // date already exists: just add the entry
            entryCount++;
            return;
        }

        int level = randomLevel();
        if (level > levels) {
            for (int i = levels; i < level; i++) {
                update[i] = head;
            }
            levels = level;
        }
        Node node = new Node(date, level);
        node.entries.add(entry);
        for (int i = 0; i < level; i++) {   // link the new node into every level it reaches
            node.next[i] = update[i].next[i];
            update[i].next[i] = node;
        }
        dateCount++;
        entryCount++;
    }

    // First node whose date is on or after the given date
    private Node ceiling(LocalDate date) {
        Node x = head;
        for (int i = levels - 1; i >= 0; i--) {
            while (x.next[i] != null && x.next[i].date.isBefore(date)) {
                x = x.next[i];
            }
        }
        return x.next[0];
    }

    // All entries of one date
    public List<Entry> get(LocalDate date) {
        Node node = ceiling(date);
        if (node != null && node.date.equals(date)) {
            return Collections.unmodifiableList(node.entries);
        }
        return List.of();
    }

    // All entries from 'from' to 'to' (both included), in date order
    public List<Entry> range(LocalDate from, LocalDate to) {
        List<Entry> result = new ArrayList<>();
        for (Node n = ceiling(from); n != null && !n.date.isAfter(to); n = n.next[0]) {
            result.addAll(n.entries);
        }
        return result;
    }

    // All entries in date order (walk along level 0)
    public List<Entry> all() {
        List<Entry> result = new ArrayList<>();
        for (Node n = head.next[0]; n != null; n = n.next[0]) {
            result.addAll(n.entries);
        }
        return result;
    }

    public int size() {
        return entryCount;
    }

    public int dateCount() {
        return dateCount;
    }

    public int levelsInUse() {
        return levels;
    }
}