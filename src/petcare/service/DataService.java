package petcare.service;

import petcare.repository.CrudRepository;
import java.util.List;

/**
 * Saves all the records, for example when the program closes.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class DataService {

    private final List<CrudRepository<?>> repositories;

    public DataService(List<CrudRepository<?>> repositories) {
        this.repositories = repositories;
    }

    public void saveAll() {
        repositories.forEach(CrudRepository::save);
    }
}
