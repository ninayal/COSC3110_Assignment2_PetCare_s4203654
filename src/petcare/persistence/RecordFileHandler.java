package petcare.persistence;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The loading and saving steps shared by files with one record per line.
 * A bad or repeated line is reported, skipped and kept in the file.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
abstract class RecordFileHandler<T> {

    private final TextDataFile file;
    private final String recordName;

    RecordFileHandler(
            String fileName, String recordName, Consumer<String> warnings) {
        this.file = new TextDataFile(fileName, warnings);
        this.recordName = recordName;
    }

    // Turns one line into a record, or throws if the line is not valid.
    abstract T parse(String line);

    abstract String toLine(T record);

    // The value that no two records may share.
    abstract String keyOf(T record);

    abstract String duplicateMessage();

    ArrayList<T> loadRecords() throws IOException {
        ArrayList<T> records = new ArrayList<>();
        Set<String> keys = new HashSet<>();
        int lineNumber = 0;

        for (String line : file.readLines()) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }
            try {
                T record = parse(line);

                if (!keys.add(keyOf(record))) {
                    throw new IllegalArgumentException(duplicateMessage());
                }
                records.add(record);
            } catch (RuntimeException e) {
                file.reject(line, "Invalid " + recordName + " at line "
                        + lineNumber + ": " + e.getMessage());
            }
        }
        return records;
    }

    void saveRecords(List<T> records) throws IOException {
        file.writeLines(records.stream().map(this::toLine).toList());
    }
}
