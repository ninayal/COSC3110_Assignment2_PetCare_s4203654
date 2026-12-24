package petcare.repository;

import petcare.model.Pet;

/**
 * Storage contract for all types of pet.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public interface PetManageable extends CrudRepository<Pet> {

    void softDelete(String microchipNumber);
}
