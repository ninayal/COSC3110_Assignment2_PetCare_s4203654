package petcare.persistence;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * One text data file. Lines that could not be loaded are remembered and
 * written back on save, so a typing mistake never deletes a record.
 * Problems are passed on as warnings for the screen to show.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
final class TextDataFile {

    private final Path path;
    private final Consumer<String> warnings;
    private final List<byte[]> rejectedLines = new ArrayList<>();

    TextDataFile(String fileName, Consumer<String> warnings) {
        this.path = Path.of("data", fileName);
        this.warnings = warnings;
    }

    // A missing file is treated as an empty one. A line that is not valid
    // UTF-8 comes back empty, so the line numbers stay the same.
    List<String> readLines() throws IOException {
        rejectedLines.clear();
        List<String> lines = new ArrayList<>();

        if (!Files.exists(path)) {
            return lines;
        }

        // ISO-8859-1 keeps every byte, so a bad line is written back as is.
        for (String raw : Files.readAllLines(
                path, StandardCharsets.ISO_8859_1)) {
            byte[] bytes = raw.getBytes(StandardCharsets.ISO_8859_1);

            try {
                lines.add(StandardCharsets.UTF_8.newDecoder()
                        .decode(ByteBuffer.wrap(bytes)).toString());
            } catch (CharacterCodingException e) {
                warn("Line " + (lines.size() + 1) + " of "
                        + path.getFileName() + " is not valid UTF-8.");
                rejectedLines.add(bytes);
                lines.add("");
            }
        }
        return lines;
    }

    // Reports a line that cannot be used and keeps it for the next save.
    void reject(String line, String problem) {
        warn(problem);
        keep(line);
    }

    void keep(String line) {
        rejectedLines.add(line.getBytes(StandardCharsets.UTF_8));
    }

    void warn(String problem) {
        warnings.accept(problem);
    }

    // Valid records come first, followed by the lines that were skipped.
    void writeLines(List<String> records) throws IOException {
        ByteArrayOutputStream content = new ByteArrayOutputStream();

        for (String record : records) {
            addLine(content, record.getBytes(StandardCharsets.UTF_8));
        }
        for (byte[] line : rejectedLines) {
            addLine(content, line);
        }

        Files.createDirectories(path.getParent());
        Files.write(path, content.toByteArray());
    }

    // Only adds to the end, so old lines are never rewritten.
    void appendLine(String line) throws IOException {
        Files.createDirectories(path.getParent());
        Files.write(path, List.of(line), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private void addLine(ByteArrayOutputStream content, byte[] line) {
        content.writeBytes(line);
        content.writeBytes(
                System.lineSeparator().getBytes(StandardCharsets.UTF_8));
    }
}
