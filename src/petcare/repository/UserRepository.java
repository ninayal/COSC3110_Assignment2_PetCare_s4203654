package petcare.repository;

import petcare.model.User;
import petcare.model.UserStatus;
import petcare.persistence.UserFileHandler;

import java.io.IOException;
import java.util.List;

/**
 * Stores every account, both owners and staff.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class UserRepository extends InMemoryRepository<User>
        implements UserManageable {

    private final UserFileHandler fileHandler;

    public UserRepository(UserFileHandler fileHandler) throws IOException {
        super(fileHandler.loadUsers(), "User");
        this.fileHandler = fileHandler;
    }

    @Override
    protected String idOf(User item) {
        return item.getUserId();
    }

    @Override
    protected void write(List<User> records) throws IOException {
        fileHandler.saveUsers(records);
    }

    @Override
    public void softDelete(String userId) {
        require(userId).setStatus(UserStatus.INACTIVE);
        save();
    }
}
