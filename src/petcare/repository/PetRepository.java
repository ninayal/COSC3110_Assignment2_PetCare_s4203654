package petcare.repository;

import petcare.exception.DataAccessException;
import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityNotFoundException;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.persistence.PetFileHandler;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps pet records in memory and saves them to file.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class PetRepository implements PetManageable {

    private final PetFileHandler fileHandler;
    private final ArrayList<Pet> items;

    public PetRepository(PetFileHandler fileHandler, List<Owner> owners)
            throws IOException {
        this.fileHandler = fileHandler;
        this.items = fileHandler.loadPets(owners);
    }

    @Override
    public void add(Pet item) {
        if (getById(item.getMicrochipNumber()) != null) {
            throw new DuplicateEntityException("Pet already exists.");
        }
        items.add(item);
        save();
    }

    // The object is already changed by the service, so only save it.
    @Override
    public void update(Pet item) {
        if (!items.contains(item)) {
            throw new EntityNotFoundException("Pet not found.");
        }
        save();
    }

    @Override
    public Pet getById(String id) {
        for (Pet item : items) {
            if (item.getMicrochipNumber().equals(id)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public List<Pet> getAll() {
        return new ArrayList<>(items);
    }

    @Override
    public void softDelete(String microchipNumber) {
        Pet pet = getById(microchipNumber);

        if (pet == null) {
            throw new EntityNotFoundException("Pet not found.");
        }
        pet.setActive(false);
        save();
    }

    @Override
    public void save() {
        try {
            fileHandler.savePets(items);
        } catch (IOException e) {
            throw new DataAccessException(
                    "Could not save data: " + e.getMessage());
        }
    }
}
