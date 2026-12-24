package petcare.repository;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Operations shared by every entity repository.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public interface CrudRepository<T> {

    void add(T item);

    void update(T item);

    /** Returns the record with this ID, or null if there is none. */
    T getById(String id);

    /** Writes every record to file. */
    void save();

    List<T> getAll();

    /** Returns the records that match the condition. */
    default List<T> filter(Predicate<T> condition) {
        return getAll().stream().filter(condition).toList();
    }

    /** Returns every record in the given order. */
    default List<T> getAllSorted(Comparator<T> order) {
        return getAll().stream().sorted(order).toList();
    }
}
