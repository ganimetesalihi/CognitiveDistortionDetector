package storage;
import detection.KeywordTrie;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

// Reads trigger phrases from a text file into the trie.
// Each line: Category|phrase   (lines starting with # are comments)
public class PhraseLoader {

    public static int loadInto(KeywordTrie trie, String fileName) throws IOException {
        int count = 0;
        int lineNumber = 0;
        for (String line : Files.readAllLines(Paths.get(fileName))) {
            lineNumber++;
            line = line.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\\|", 2);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                System.out.println("Skipping bad line " + lineNumber + ": " + line);
                continue;
            }
            trie.addKeyword(parts[1].strip(), parts[0].strip());
            count++;
        }
        return count;
    }
}