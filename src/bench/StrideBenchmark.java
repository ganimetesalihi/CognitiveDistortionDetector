package bench;

import java.util.LinkedHashMap;
import java.util.Map;

import insight.StrideScheduler;

// Checks the two promises of stride scheduling over many simulated days:
// 1) each category is chosen in proportion to its tickets,
// 2) no category waits too long between turns (no starvation).
public class StrideBenchmark {
    public static void main(String[] args) {
        Map<String, Integer> tickets = new LinkedHashMap<>();
        tickets.put("Overgeneralization", 6);
        tickets.put("Catastrophizing", 3);
        tickets.put("Mind reading", 1);

        StrideScheduler s = new StrideScheduler();
        int total = 0;
        for (Map.Entry<String, Integer> e : tickets.entrySet()) {
            s.setTickets(e.getKey(), e.getValue());
            total += e.getValue();
        }

        int days = 1000;
        Map<String, Integer> turns = new LinkedHashMap<>();
        Map<String, Integer> lastDay = new LinkedHashMap<>();
        Map<String, Integer> longestWait = new LinkedHashMap<>();
        for (int day = 1; day <= days; day++) {
            String c = s.next();
            turns.merge(c, 1, Integer::sum);
            int wait = day - lastDay.getOrDefault(c, 0);
            longestWait.merge(c, wait, Math::max);
            lastDay.put(c, day);
        }

        System.out.println("Category | tickets | expected turns | actual turns | longest wait (days)");
        for (String c : tickets.keySet()) {
            double expected = days * tickets.get(c) / (double) total;
            System.out.printf("%s | %d | %.1f | %d | %d%n",
                    c, tickets.get(c), expected, turns.getOrDefault(c, 0), longestWait.getOrDefault(c, 0));
        }
    }
}