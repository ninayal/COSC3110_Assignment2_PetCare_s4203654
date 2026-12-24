package petcare.persistence;

import petcare.model.ClinicManager;
import petcare.model.Owner;
import petcare.model.Receptionist;
import petcare.model.Staff;
import petcare.model.User;
import petcare.model.UserStatus;
import petcare.model.Veterinarian;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads and writes user accounts and owner details.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class UserFileHandler {

    private static final Path USERS_PATH = Path.of("data", "users.txt");
    private static final Path OWNERS_PATH = Path.of("data", "owners.txt");

    // Loads every account. Bad lines are reported and skipped.
    public ArrayList<User> loadUsers() throws IOException {
        Map<String, String[]> ownerDetails = loadOwnerDetails();
        ArrayList<User> users = new ArrayList<>();
        Set<String> userIds = new HashSet<>();
        Set<String> usernames = new HashSet<>();
        Set<String> otherIds = new HashSet<>();
        int lineNumber = 0;

        for (String line : readLines(USERS_PATH)) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            try {
                User user = createUser(line.split("\\|", -1), ownerDetails);
                String otherId = user instanceof Owner owner
                        ? owner.getOwnerId()
                        : ((Staff) user).getStaffId();

                if (userIds.contains(user.getUserId())
                        || usernames.contains(user.getUsername())
                        || otherIds.contains(otherId)) {
                    System.out.println(
                            "Duplicate user at users.txt line " + lineNumber);
                    continue;
                }

                userIds.add(user.getUserId());
                usernames.add(user.getUsername());
                otherIds.add(otherId);
                users.add(user);

            } catch (RuntimeException e) {
                System.out.println("Invalid user at users.txt line "
                        + lineNumber + ": " + e.getMessage());
            }
        }

        return users;
    }

    // Factory method: the type tag decides which subclass is created.
    private User createUser(
            String[] data, Map<String, String[]> ownerDetails) {
        if (data.length < 7) {
            throw new IllegalArgumentException("Missing fields.");
        }

        String type = data[0];
        String userId = data[1];
        String username = data[2];
        String password = data[3];
        String fullName = data[4];
        String email = data[5];
        UserStatus status = UserStatus.valueOf(data[6]);

        if ("OWNER".equals(type)) {
            String[] details = ownerDetails.get(userId);

            if (details == null) {
                throw new IllegalArgumentException(
                        "No owner details in owners.txt.");
            }

            return new Owner(userId, username, password, fullName, email,
                    status, details[1], details[2]);
        }

        if (data.length != 9) {
            throw new IllegalArgumentException(
                    "Staff lines need a staff ID and shift schedule.");
        }

        return switch (type) {
            case "MANAGER" -> new ClinicManager(userId, username, password,
                    fullName, email, status, data[7], data[8]);
            case "VET" -> new Veterinarian(userId, username, password,
                    fullName, email, status, data[7], data[8]);
            case "RECEPTIONIST" -> new Receptionist(userId, username, password,
                    fullName, email, status, data[7], data[8]);
            default -> throw new IllegalArgumentException(
                    "Unknown user type: " + type);
        };
    }

    // Reads owners.txt: userId|ownerId|phoneNumber
    private Map<String, String[]> loadOwnerDetails() throws IOException {
        Map<String, String[]> details = new HashMap<>();
        int lineNumber = 0;

        for (String line : readLines(OWNERS_PATH)) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] data = line.split("\\|", -1);

            if (data.length != 3) {
                System.out.println(
                        "Invalid owner data at line " + lineNumber);
                continue;
            }

            details.put(data[0], data);
        }

        return details;
    }

    private List<String> readLines(Path path) throws IOException {
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }

        return Files.readAllLines(path, StandardCharsets.UTF_8);
    }

    // Saves all accounts, and the extra owner details, to the two files.
    public void saveUsers(List<User> users) throws IOException {
        ArrayList<String> userLines = new ArrayList<>();
        ArrayList<String> ownerLines = new ArrayList<>();

        for (User user : users) {
            String line = String.join("|",
                    user.getRole().name(),
                    user.getUserId(),
                    user.getUsername(),
                    user.getPassword(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getStatus().name());

            if (user instanceof Staff staff) {
                line += "|" + staff.getStaffId()
                        + "|" + staff.getShiftSchedule();
            } else if (user instanceof Owner owner) {
                ownerLines.add(String.join("|",
                        owner.getUserId(),
                        owner.getOwnerId(),
                        owner.getPhoneNumber()));
            }

            userLines.add(line);
        }

        Files.createDirectories(USERS_PATH.getParent());
        Files.write(USERS_PATH, userLines, StandardCharsets.UTF_8);
        Files.write(OWNERS_PATH, ownerLines, StandardCharsets.UTF_8);
    }
}
