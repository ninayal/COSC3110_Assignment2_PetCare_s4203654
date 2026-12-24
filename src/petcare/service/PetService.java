package petcare.service;

import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityConstraintException;
import petcare.exception.EntityNotFoundException;
import petcare.exception.InvalidInputException;
import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.repository.AppointmentManageable;
import petcare.repository.PetManageable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Business rules for pets.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class PetService {

    private final PetManageable pets;
    private final AppointmentManageable appointments;
    private final OwnerService ownerService;

    public PetService(
            PetManageable pets,
            AppointmentManageable appointments,
            OwnerService ownerService
    ) {
        this.pets = pets;
        this.appointments = appointments;
        this.ownerService = ownerService;
    }

    public List<Pet> getAllPets() {
        return pets.filter(Pet::isActive);
    }

    // Returns null if there is no active pet with this microchip.
    public Pet findPetByMicrochip(String microchipNumber) {
        Pet pet = pets.getById(microchipNumber);
        return pet != null && pet.isActive() ? pet : null;
    }

    // Inactive pets keep their microchip number, so check them too.
    public boolean isMicrochipTaken(String microchipNumber) {
        return pets.getById(microchipNumber) != null;
    }

    public void addPet(Pet pet) {
        Owner owner = ownerService.findOwnerById(pet.getOwnerId());

        if (owner == null) {
            throw new EntityNotFoundException("Owner does not exist.");
        }
        if (isMicrochipTaken(pet.getMicrochipNumber())) {
            throw new DuplicateEntityException(
                    "Microchip number already exists.");
        }
        pets.add(pet);
        owner.addPet(pet);
    }

    public void updatePet(
            String microchipNumber, String name, LocalDateTime expiryDate) {
        Pet pet = requirePet(microchipNumber);

        if (expiryDate == null) {
            throw new InvalidInputException("Expiry date is required.");
        }

        for (Appointment appointment : openAppointments(microchipNumber)) {
            if (!appointment.getAppointmentDate().isBefore(expiryDate)) {
                throw new EntityConstraintException(
                        "Expiry date cannot be before an existing appointment.");
            }
        }

        // setName checks the value before anything is changed.
        pet.setName(name);
        pet.setWellnessPlanExpiryDate(expiryDate);
        pets.update(pet);
    }

    // Soft delete: blocked while the pet has an unfinished appointment.
    public void deletePet(String microchipNumber) {
        requirePet(microchipNumber);

        if (!openAppointments(microchipNumber).isEmpty()) {
            throw new EntityConstraintException(
                    "Cannot delete a pet with appointments not yet discharged.");
        }
        pets.softDelete(microchipNumber);
    }

    private List<Appointment> openAppointments(String microchipNumber) {
        return appointments.filter(appointment ->
                appointment.getMicrochipNumber().equals(microchipNumber)
                        && !"Discharged".equals(appointment.getStatus()));
    }

    private Pet requirePet(String microchipNumber) {
        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new EntityNotFoundException("Pet not found.");
        }
        return pet;
    }
}
