package petcare.repository;

import petcare.model.Owner;
import petcare.model.Pet;
import petcare.persistence.PetFileHandler;

import java.io.IOException;
import java.util.List;

/**
 * Stores dogs, cats and exotic pets together.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class PetRepository extends InMemoryRepository<Pet>
        implements PetManageable {

    private final PetFileHandler fileHandler;

    public PetRepository(PetFileHandler fileHandler, List<Owner> owners)
            throws IOException {
        super(fileHandler.loadPets(owners), "Pet");
        this.fileHandler = fileHandler;
    }

    @Override
    protected String idOf(Pet item) {
        return item.getMicrochipNumber();
    }

    @Override
    protected void write(List<Pet> records) throws IOException {
        fileHandler.savePets(records);
    }

    @Override
    public void softDelete(String microchipNumber) {
        require(microchipNumber).setActive(false);
        save();
    }
}
