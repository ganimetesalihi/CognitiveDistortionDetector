package insight;

import java.util.LinkedHashMap;
import java.util.Map;

// Stride scheduling (Waldspurger & Weihl, 1995): fair, deterministic turn-taking.
// Each category holds tickets. stride = BIG / tickets. Each turn, the category with
// the smallest pass is chosen and its pass grows by its stride. Categories with more
// tickets are chosen more often, but every category is chosen again within a bounded
// number of turns, so no category is starved.
public class StrideScheduler implements Scheduler {

    private static final long BIG = 1_000_000L;

    private final Map<String, Long> tickets = new LinkedHashMap<>();
    private final Map<String, Long> pass = new LinkedHashMap<>();
    private long globalPass = 0;   // pass value of the most recent turn ("current time")

    // Set (or change) how many tickets a category has (at least 1)
    @Override
    public void setTickets(String category, long t) {
        tickets.put(category, Math.max(1, t));
        if (!pass.containsKey(category)) {
            // A new category joins at the current time plus one stride,
            // so it neither jumps the queue nor waits for everyone else.
            pass.put(category, globalPass + stride(category));
        }
    }

    // Restore a saved pass value (used when loading the saved state)
    public void setPass(String category, long value) {
        pass.put(category, value);
    }

    public long getPass(String category) {
        return pass.get(category);
    }

    public long getGlobalPass() {
        return globalPass;
    }

    public void setGlobalPass(long value) {
        globalPass = value;
    }

    public Map<String, Long> getTickets() {
        return tickets;
    }

    // Choose the next category: smallest pass wins (ties: first in order)
    @Override
    public String next() {
        String best = null;
        for (String c : tickets.keySet()) {
            if (best == null || pass.get(c) < pass.get(best)) {
                best = c;
            }
        }
        if (best != null) {
            globalPass = pass.get(best);
            pass.put(best, pass.get(best) + stride(best));
        }
        return best;
    }

    private long stride(String category) {
        return BIG / tickets.get(category);
    }

}