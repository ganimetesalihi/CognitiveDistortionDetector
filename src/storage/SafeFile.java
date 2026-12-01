package storage;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

// Saves a file "all or nothing", like a small transaction:
// write everything to a temporary file first, then replace the real file in one step.
// If the program crashes while writing, the old file is still complete.
public class SafeFile {

    public static void write(String fileName, List<String> lines) throws IOException {
        Path target = Paths.get(fileName);
        Path temp = Paths.get(fileName + ".tmp");
        Files.write(temp, lines);
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}