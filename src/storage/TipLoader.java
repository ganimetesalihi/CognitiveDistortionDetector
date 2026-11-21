package storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

// Reads one reflection tip per distortion. Each line: Category|tip
public class TipLoader {

    public static Map<String, String> load(String fileName) throws IOException {
        Map<String, String> tips = new LinkedHashMap<>();
        Path path = Paths.get(fileName);
        if (!Files.exists(path)) {
            return tips;
        }
        for (String line : Files.readAllLines(path)) {
            line = line.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\\|", 2);
            if (parts.length == 2) {
                tips.put(parts[0].strip(), parts[1].strip());
            }
        }
        return tips;
    }
}