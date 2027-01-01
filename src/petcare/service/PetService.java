package petcare.service;

import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityConstraintException;
import petcare.exception.EntityNotFoundException;
import petcare.exception.InvalidInputException;
import petcare.model.Appointment;
import petcare.model.AuditAction;
import petcare.model.InputRules;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Role;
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
    private final AuthService auth;
    private final AuditService audit;

    public PetService(
            PetManageable pets,
            AppointmentManageable appointments,
            OwnerService ownerService,
            AuthService auth,
            AuditService audit
    ) {
        this.pets = pets;
        this.appointments = appointments;
        this.ownerService = ownerService;
        this.auth = auth;
        this.audit = audit;
    }

    public List<Pet> getAllPets() {
        auth.require(Role.MANAGER, Role.VET, Role.RECEPTIONIST);
        return pets.filter(Pet::isActive);
    }

    // The logged in owner's own pets.
    public List<Pet> getOwnPets() {
        Owner owner = ownerService.getOwnProfile();

        return pets.filter(pet -> pet.isActive()
                && pet.getOwnerId().equals(owner.getOwnerId()));
    }

    // Returns null if there is no active pet with this microchip.
    public Pet findPetByMicrochip(String microchipNumber) {
        auth.require(Role.MANAGER, Role.VET, Role.RECEPTIONIST);
        Pet pet = pets.getById(microchipNumber);
        return pet != null && pet.isActive() ? pet : null;
    }

    // Inactive pets keep their microchip number, so check them too.
    public boolean isMicrochipTaken(String microchipNumber) {
        return pets.getById(microchipNumber) != null;
    }

    public void addPet(Pet pet) {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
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
        audit.record(AuditAction.ADD, pet.getMicrochipNumber());
    }

    public void updatePet(
            String microchipNumber, String name, LocalDateTime expiryDate) {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
        Pet pet = requirePet(microchipNumber);

        if (expiryDate == null) {
            throw new InvalidInputException("Expiry date is required.");
        }

        for (Appointment appointment : openAppointments(microchipNumber)) {
            if (!appointment.getAppointmentDate().isBefore(expiryDate)) {
                throw new EntityConstraintException(
                        "Expiry date cannot be before an existing "
                                + "appointment.");
            }
        }

        // setName checks the value before anything is changed.
        pet.setName(name);
        pet.setWellnessPlanExpiryDate(expiryDate);
        pets.update(pet);
        audit.record(AuditAction.UPDATE, microchipNumber);
    }

    // Soft delete: blocked while the pet has an unfinished appointment.
    public void deletePet(String microchipNumber) {
        auth.require(Role.MANAGER);
        requirePet(microchipNumber);

        if (!openAppointments(microchipNumber).isEmpty()) {
            throw new EntityConstraintException(
                    "Cannot delete a pet with appointments not yet "
                            + "discharged.");
        }
        pets.softDelete(microchipNumber);
        audit.record(AuditAction.SOFT_DELETE, microchipNumber);
    }

    public List<Pet> getInactivePets() {
        auth.require(Role.MANAGER);
        return pets.filter(pet -> !pet.isActive());
    }

    // A pet can only come back while its owner is active.
    public void restorePet(String microchipNumber) {
        auth.require(Role.MANAGER);
        InputRules.requireMicrochip(microchipNumber);
        Pet pet = pets.getById(microchipNumber);

        if (pet == null || pet.isActive()) {
            throw new EntityNotFoundException("Inactive pet not found.");
        }
        Owner owner = ownerService.findAnyOwnerById(pet.getOwnerId());

        if (owner == null || !owner.isActive()) {
            throw new EntityConstraintException(
                    "Restore the pet's owner first.");
        }
        pet.setActive(true);
        pets.update(pet);
        audit.record(AuditAction.RESTORE, microchipNumber);
    }

    private List<Appointment> openAppointments(String microchipNumber) {
        return appointments.filter(appointment ->
                appointment.getMicrochipNumber().equals(microchipNumber)
                        && !appointment.isDischarged());
    }

    // Used when the user typed the number, so the format is checked first.
    public Pet requirePet(String microchipNumber) {
        InputRules.requireMicrochip(microchipNumber);
        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new EntityNotFoundException("Pet not found.");
        }
        return pet;
    }
}
