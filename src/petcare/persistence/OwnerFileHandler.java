package petcare.persistence;

/**
 * Handles reading and writing owner records.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */

import petcare.model.Owner;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OwnerFileHandler {

    private static final Path FILE_PATH = Path.of("data", "owners.txt");

    /**
     * Loads owner records from the local text file.
     *
     * @return successfully loaded owners
     * @throws IOException if the file cannot be read or created
     */
    public ArrayList<Owner> loadOwners() throws IOException {

        ArrayList<Owner> owners = new ArrayList<>();
        Set<String> registeredIds = new HashSet<>();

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
                String id = data[0].trim();
                String fullName = data[1].trim();
                String phoneNumber = data[2].trim();

                // Prevent duplicate owner IDs
                if (registeredIds.contains(id)) {
                    System.out.println("Duplicate owner ID at line " + lineNumber);
                    continue;
                }

                // Constructor performs owner validation
                Owner owner = new Owner(id, fullName, phoneNumber);

                owners.add(owner);
                registeredIds.add(id);

            } catch (IllegalArgumentException e) {

                System.out.println("Invalid owner at line " + lineNumber + ": " + e.getMessage());
            }
        }

        return owners;
    }

    /**
     * Saves all owner records to the local text file.
     *
     * @param owners owners to save
     * @throws IOException if the file cannot be written
     */
    public void saveOwners(List<Owner> owners) throws IOException {

        if (owners == null) {
            throw new IllegalArgumentException("Owner list cannot be null.");
        }

        ArrayList<String> lines = new ArrayList<>();
        Set<String> registeredIds = new HashSet<>();

        for (Owner owner : owners) {

            if (owner == null) {
                throw new IllegalArgumentException("Owner cannot be null.");
            }

            // Prevent duplicate owner IDs
            if (!registeredIds.add(owner.getId())) {
                throw new IllegalArgumentException("Duplicate owner ID: " + owner.getId());
            }

            String line = owner.getId() + "|" + owner.getFullName() + "|" + owner.getPhoneNumber();

            lines.add(line);
        }

        Files.createDirectories(FILE_PATH.getParent());

        Files.write(FILE_PATH, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }
}
