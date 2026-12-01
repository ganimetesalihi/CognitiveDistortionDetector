package insight;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import storage.SafeFile;

// Picks one distortion to focus on per day, using stride scheduling.
// Tickets = 1 + how many entries had that distortion, so frequent patterns
// come up more often, but every pattern still gets a turn.
// The scheduler state is saved, so the choice stays the same during one day
// and continues fairly on the next day.
public class DailyInsight {

    private final StrideScheduler scheduler = new StrideScheduler();
    private final Map<String, String> tips;
    private LocalDate lastDate = null;
    private String lastPick = null;

    public DailyInsight(Map<String, String> tips) {
        this.tips = tips;
    }

    // Today's focus category (the same for the whole day)
    public String today(LocalDate today, List<String> categories, Map<String, Integer> counts) {
        for (String c : categories) {
            scheduler.setTickets(c, 1 + counts.getOrDefault(c, 0));
        }
        if (today.equals(lastDate) && lastPick != null) {
            return lastPick;
        }
        lastPick = scheduler.next();
        lastDate = today;
        return lastPick;
    }

    public String tipFor(String category) {
        return tips.getOrDefault(category, "Notice when this pattern shows up and ask: is this thought really true?");
    }

    public long ticketsFor(String category) {
        return scheduler.getTickets().getOrDefault(category, 0L);
    }

    // File format: "last|date|category", "global|value", then "pass|category|value"
    public void save(String fileName) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("last|" + lastDate + "|" + lastPick);
        lines.add("global|" + scheduler.getGlobalPass());
        for (String c : scheduler.getTickets().keySet()) {
            lines.add("pass|" + c + "|" + scheduler.getPass(c));
        }
        SafeFile.write(fileName, lines);
    }

    public void load(String fileName) throws IOException {
        Path path = Paths.get(fileName);
        if (!Files.exists(path)) {
            return;
        }
        for (String line : Files.readAllLines(path)) {
            String[] p = line.split("\\|");
            try {
                if (p.length == 3 && p[0].equals("last") && !p[1].equals("null")) {
                    lastDate = LocalDate.parse(p[1]);
                    lastPick = p[2];
                } else if (p.length == 2 && p[0].equals("global")) {
                    scheduler.setGlobalPass(Long.parseLong(p[1]));
                } else if (p.length == 3 && p[0].equals("pass")) {
                    scheduler.setPass(p[1], Long.parseLong(p[2]));
                }
            } catch (RuntimeException ex) {
                System.out.println("Skipping bad insight-state line: " + line);
            }
        }
    }
}