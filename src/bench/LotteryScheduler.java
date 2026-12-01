package bench;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import insight.Scheduler;

// Lottery scheduling (Waldspurger, 1994): each turn, draw a random ticket.
// Fair on average, but by chance a category can wait a long time.
// Used only to compare with stride scheduling.
public class LotteryScheduler implements Scheduler {

    private final Map<String, Long> tickets = new LinkedHashMap<>();
    private final Random random;

    public LotteryScheduler(Random random) {
        this.random = random;
    }

    @Override
    public void setTickets(String category, long t) {
        tickets.put(category, Math.max(1, t));
    }

    @Override
    public String next() {
        long total = 0;
        for (long t : tickets.values()) {
            total += t;
        }
        long winner = (long) (random.nextDouble() * total);   // the winning ticket
        for (String category : tickets.keySet()) {
            long t = tickets.get(category);
            if (winner < t) {
                return category;
            }
            winner -= t;
        }
        return null;
    }
}