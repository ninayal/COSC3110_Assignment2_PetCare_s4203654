package petcare.repository;

import petcare.exception.DataAccessException;
import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityNotFoundException;
import petcare.model.User;
import petcare.model.UserStatus;
import petcare.persistence.UserFileHandler;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps user records in memory and saves them to file.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class UserRepository implements UserManageable {

    private final UserFileHandler fileHandler;
    private final ArrayList<User> items;

    public UserRepository(UserFileHandler fileHandler) throws IOException {
        this.fileHandler = fileHandler;
        this.items = fileHandler.loadUsers();
    }

    @Override
    public void add(User item) {
        if (getById(item.getUserId()) != null) {
            throw new DuplicateEntityException("User already exists.");
        }
        items.add(item);
        save();
    }

    // The object is already changed by the service, so only save it.
    @Override
    public void update(User item) {
        if (!items.contains(item)) {
            throw new EntityNotFoundException("User not found.");
        }
        save();
    }

    @Override
    public User getById(String id) {
        for (User item : items) {
            if (item.getUserId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public List<User> getAll() {
        return new ArrayList<>(items);
    }

    @Override
    public void softDelete(String userId) {
        User user = getById(userId);

        if (user == null) {
            throw new EntityNotFoundException("User not found.");
        }
        user.setStatus(UserStatus.INACTIVE);
        save();
    }

    @Override
    public void save() {
        try {
            fileHandler.saveUsers(items);
        } catch (IOException e) {
            throw new DataAccessException(
                    "Could not save data: " + e.getMessage());
        }
    }
}
