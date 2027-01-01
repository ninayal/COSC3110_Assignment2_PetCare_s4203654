package petcare.repository;

import petcare.exception.DataAccessException;
import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityNotFoundException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps records in memory and saves them after every change.
 * Each subclass only says how its records are named, found and written.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public abstract class InMemoryRepository<T> implements CrudRepository<T> {

    private final List<T> items;
    private final String recordName;

    protected InMemoryRepository(List<T> loaded, String recordName) {
        this.items = loaded;
        this.recordName = recordName;
    }

    /** Returns the ID that makes a record unique. */
    protected abstract String idOf(T item);

    /** Writes the records with the file handler of this type. */
    protected abstract void write(List<T> records) throws IOException;

    @Override
    public void add(T item) {
        if (getById(idOf(item)) != null) {
            throw new DuplicateEntityException(recordName + " already exists.");
        }
        items.add(item);
        save();
    }

    // The object is already changed by the service, so only save it.
    @Override
    public void update(T item) {
        if (!items.contains(item)) {
            throw notFound();
        }
        save();
    }

    @Override
    public T getById(String id) {
        for (T item : items) {
            if (idOf(item).equals(id)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public List<T> getAll() {
        return new ArrayList<>(items);
    }

    @Override
    public void save() {
        try {
            write(items);
        } catch (IOException e) {
            throw new DataAccessException(
                    "Could not save data: " + e.getMessage());
        }
    }

    // Used before a change that needs an existing record.
    protected T require(String id) {
        T item = getById(id);

        if (item == null) {
            throw notFound();
        }
        return item;
    }

    private EntityNotFoundException notFound() {
        return new EntityNotFoundException(recordName + " not found.");
    }
}
