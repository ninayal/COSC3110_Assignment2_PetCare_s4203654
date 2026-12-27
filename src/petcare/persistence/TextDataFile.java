package petcare.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * One text data file. Lines that could not be loaded are remembered and
 * written back on save, so a typing mistake never deletes a record.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class TextDataFile {

    private final Path path;
    private final List<String> rejectedLines = new ArrayList<>();

    TextDataFile(String fileName) {
        this.path = Path.of("data", fileName);
    }

    // A missing file is treated as an empty one.
    List<String> readLines() throws IOException {
        rejectedLines.clear();

        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        return Files.readAllLines(path, StandardCharsets.UTF_8);
    }

    // Reports a line that cannot be used and keeps it for the next save.
    void reject(String line, String problem) {
        System.out.println(problem);
        keep(line);
    }

    void keep(String line) {
        rejectedLines.add(line);
    }

    // Valid records come first, followed by the lines that were skipped.
    void writeLines(List<String> records) throws IOException {
        List<String> lines = new ArrayList<>(records);
        lines.addAll(rejectedLines);

        Files.createDirectories(path.getParent());
        Files.write(path, lines, StandardCharsets.UTF_8);
    }
}
