package petcare.persistence;
import petcare.model.Owner;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
/**
 * Handles reading and writing owner records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class OwnerFileHandler {
    private static final Path FILE_PATH = Path.of("data", "owners.txt");

    // Load owners from the file
    public ArrayList<Owner> loadOwners() throws IOException {
        ArrayList<Owner> owners = new ArrayList<>();

        if (!Files.exists(FILE_PATH)) {
            Files.createDirectories(FILE_PATH.getParent());
            Files.createFile(FILE_PATH);
            return owners;
        }

        List<String> lines = Files.readAllLines(FILE_PATH, StandardCharsets.UTF_8);
        int lineNumber = 0;

        for (String line : lines) {
            lineNumber++;
            if (line.isBlank()) {
                continue;
            }

            String[] data = line.split("\\|", -1);

            if (data.length != 3) {
                System.out.println("Invalid owner data at line " + lineNumber);
                continue;
            }

            try {
                Owner owner = new Owner(
                        data[0].trim(),
                        data[1].trim(),
                        data[2].trim()
                );

                boolean duplicate = false;
                for (Owner existing : owners) {
                    if (existing.getId().equals(owner.getId())) {
                        duplicate = true;
                        break;
                    }
                }

                if (!duplicate) {
                    owners.add(owner);
                } else {
                    System.out.println("Duplicate owner ID at line " + lineNumber);
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid owner at line " + lineNumber + ": " + e.getMessage());
            }
        }

        return owners;
    }

    // Save owners to the file
    public void saveOwners(List<Owner> owners) throws IOException {
        if (owners == null) {
            throw new IllegalArgumentException("Owner list cannot be null.");
        }

        ArrayList<String> lines = new ArrayList<>();

        for (Owner owner : owners) {
            if (owner == null) {
                throw new IllegalArgumentException("Owner cannot be null.");
            }

            String line = owner.getId() + "|"
                    + owner.getFullName() + "|"
                    + owner.getPhoneNumber();

            lines.add(line);
        }

        Files.createDirectories(FILE_PATH.getParent());

        Files.write(
                FILE_PATH,
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }
}
