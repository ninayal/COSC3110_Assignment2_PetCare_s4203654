package petcare.repository;

import java.util.List;
import petcare.model.User;

/**
 * Storage contract for all users, including owners and staff.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public interface UserManageable extends CrudRepository<User> {

    void softDelete(String userId);

    /** Returns the accounts of one class, for example every Owner. */
    default <T extends User> List<T> getByType(Class<T> type) {
        return getAll().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }
}
