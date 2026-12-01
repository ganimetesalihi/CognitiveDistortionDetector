package bench;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import insight.Scheduler;
import insight.StrideScheduler;

// Compares stride scheduling with lottery scheduling over 1,000 simulated days:
// 1) is each category chosen in proportion to its tickets?
// 2) what is the longest wait between two turns (starvation)?
public class StrideBenchmark {

    public static void main(String[] args) {
        Map<String, Integer> tickets = new LinkedHashMap<>();
        tickets.put("Overgeneralization", 6);
        tickets.put("Magnification / minimization", 3);
        tickets.put("Jumping to conclusions", 1);

        simulate("Stride scheduling", new StrideScheduler(), tickets, 1000);
        System.out.println();
        simulate("Lottery scheduling (random)", new LotteryScheduler(new Random(42)), tickets, 1000);
    }

    private static void simulate(String name, Scheduler scheduler, Map<String, Integer> tickets, int days) {
        int total = 0;
        for (String c : tickets.keySet()) {
            scheduler.setTickets(c, tickets.get(c));
            total += tickets.get(c);
        }
        Map<String, Integer> turns = new LinkedHashMap<>();
        Map<String, Integer> lastDay = new LinkedHashMap<>();
        Map<String, Integer> longestWait = new LinkedHashMap<>();
        for (String c : tickets.keySet()) {
            turns.put(c, 0);
            lastDay.put(c, 0);
            longestWait.put(c, 0);
        }
        for (int day = 1; day <= days; day++) {
            String c = scheduler.next();
            turns.put(c, turns.get(c) + 1);
            int wait = day - lastDay.get(c);
            if (wait > longestWait.get(c)) {
                longestWait.put(c, wait);
            }
            lastDay.put(c, day);
        }
        System.out.println(name + ", " + days + " days");
        System.out.println("Category | tickets | expected turns | actual turns | longest wait (days)");
        for (String c : tickets.keySet()) {
            double expected = days * tickets.get(c) / (double) total;
            System.out.printf("%s | %d | %.1f | %d | %d%n",
                    c, tickets.get(c), expected, turns.get(c), longestWait.get(c));
        }
    }
}