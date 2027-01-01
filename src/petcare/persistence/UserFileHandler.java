package petcare.persistence;

import petcare.model.ClinicManager;
import petcare.model.Owner;
import petcare.model.Receptionist;
import petcare.model.Staff;
import petcare.model.User;
import petcare.model.UserStatus;
import petcare.model.Veterinarian;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Reads and writes user accounts and owner details.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class UserFileHandler {

    private final TextDataFile usersFile;
    private final TextDataFile ownersFile;

    public UserFileHandler(Consumer<String> warnings) {
        this.usersFile = new TextDataFile("users.txt", warnings);
        this.ownersFile = new TextDataFile("owners.txt", warnings);
    }

    // Loads every account. Bad lines are reported and skipped.
    public ArrayList<User> loadUsers() throws IOException {
        Map<String, String[]> ownerDetails = loadOwnerDetails();
        Set<String> linkedIds = new HashSet<>();
        Set<String> takenKeys = new HashSet<>();
        ArrayList<User> users = new ArrayList<>();
        int lineNumber = 0;

        for (String line : usersFile.readLines()) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            User user = parseUser(line, lineNumber, ownerDetails, takenKeys);

            if (user != null) {
                users.add(user);

                if (user instanceof Owner) {
                    linkedIds.add(user.getUserId());
                }
            }
        }

        keepUnusedOwnerLines(ownerDetails, linkedIds);
        return users;
    }

    // Returns null for a line that was reported and skipped.
    private User parseUser(
            String line, int lineNumber,
            Map<String, String[]> ownerDetails, Set<String> takenKeys) {
        try {
            User user = createUser(line.split("\\|", -1), ownerDetails);

            if (claimKeys(user, takenKeys)) {
                return user;
            }
            usersFile.reject(line,
                    "Duplicate user at users.txt line " + lineNumber);
        } catch (RuntimeException e) {
            usersFile.reject(line, "Invalid user at users.txt line "
                    + lineNumber + ": " + e.getMessage());
        }
        return null;
    }

    // User ID, username and staff or owner ID must each be unique.
    private boolean claimKeys(User user, Set<String> takenKeys) {
        String otherId = user instanceof Owner owner
                ? owner.getOwnerId()
                : ((Staff) user).getStaffId();
        List<String> keys = List.of("user:" + user.getUserId(),
                "name:" + user.getUsername(), "role:" + otherId);

        if (keys.stream().anyMatch(takenKeys::contains)) {
            return false;
        }
        takenKeys.addAll(keys);
        return true;
    }

    // Factory method: the type tag decides which subclass is created.
    private User createUser(
            String[] data, Map<String, String[]> ownerDetails) {
        if (data.length < 7) {
            throw new IllegalArgumentException("Missing fields.");
        }

        String type = data[0];
        UserStatus status = UserStatus.valueOf(data[6]);

        return "OWNER".equals(type)
                ? createOwner(data, status, ownerDetails.get(data[1]))
                : createStaff(type, data, status);
    }

    private Owner createOwner(
            String[] data, UserStatus status, String[] details) {
        if (details == null) {
            throw new IllegalArgumentException(
                    "No owner details in owners.txt.");
        }
        return new Owner(data[1], data[2], data[3], data[4], data[5],
                status, details[1], details[2]);
    }

    private Staff createStaff(
            String type, String[] data, UserStatus status) {
        if (data.length != 9) {
            throw new IllegalArgumentException(
                    "Staff lines need a staff ID and shift schedule.");
        }

        return switch (type) {
            case "MANAGER" -> new ClinicManager(data[1], data[2], data[3],
                    data[4], data[5], status, data[7], data[8]);
            case "VET" -> new Veterinarian(data[1], data[2], data[3],
                    data[4], data[5], status, data[7], data[8]);
            case "RECEPTIONIST" -> new Receptionist(data[1], data[2], data[3],
                    data[4], data[5], status, data[7], data[8]);
            default -> throw new IllegalArgumentException(
                    "Unknown user type: " + type);
        };
    }

    // Reads owners.txt: userId|ownerId|phoneNumber
    private Map<String, String[]> loadOwnerDetails() throws IOException {
        Map<String, String[]> details = new LinkedHashMap<>();
        int lineNumber = 0;

        for (String line : ownersFile.readLines()) {
            lineNumber++;

            if (line.isBlank()) {
                continue;
            }

            String[] data = line.split("\\|", -1);

            if (data.length != 3 || details.containsKey(data[0])) {
                ownersFile.reject(line,
                        "Invalid owner data at line " + lineNumber);
                continue;
            }

            details.put(data[0], data);
        }

        return details;
    }

    // Owner details whose account was skipped must not be lost either.
    private void keepUnusedOwnerLines(
            Map<String, String[]> ownerDetails, Set<String> linkedIds) {
        ownerDetails.forEach((userId, data) -> {
            if (!linkedIds.contains(userId)) {
                ownersFile.keep(String.join("|", data));
            }
        });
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

        usersFile.writeLines(userLines);
        ownersFile.writeLines(ownerLines);
    }
}
