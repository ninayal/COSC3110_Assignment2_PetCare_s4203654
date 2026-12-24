package petcare.repository;

import petcare.model.User;

/**
 * Storage contract for all users, including owners and staff.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public interface UserManageable extends CrudRepository<User> {

    void softDelete(String userId);
}
