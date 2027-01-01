package petcare.service;

import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityConstraintException;
import petcare.exception.EntityNotFoundException;
import petcare.model.AuditAction;
import petcare.model.InputRules;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Role;
import petcare.model.User;
import petcare.model.UserStatus;
import petcare.repository.PetManageable;
import petcare.repository.UserManageable;
import java.util.ArrayList;
import java.util.List;

/**
 * Business rules for pet owners.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class OwnerService {

    private final UserManageable users;
    private final PetManageable pets;
    private final PricingService pricing;
    private final AuthService auth;
    private final AuditService audit;

    public OwnerService(
            UserManageable users,
            PetManageable pets,
            PricingService pricing,
            AuthService auth,
            AuditService audit
    ) {
        this.users = users;
        this.pets = pets;
        this.pricing = pricing;
        this.auth = auth;
        this.audit = audit;
    }

    // Returns active owners only.
    public List<Owner> getAllOwners() {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
        ArrayList<Owner> owners = new ArrayList<>();

        for (User user : users.getAll()) {
            if (user instanceof Owner owner && owner.isActive()) {
                owners.add(owner);
            }
        }
        return owners;
    }

    // Returns null if there is no active owner with this ID.
    public Owner findOwnerById(String ownerId) {
        for (Owner owner : getAllOwners()) {
            if (owner.getOwnerId().equals(ownerId)) {
                return owner;
            }
        }
        return null;
    }

    // Includes inactive owners, whose history still counts.
    Owner findAnyOwnerById(String ownerId) {
        for (User user : users.getAll()) {
            if (user instanceof Owner owner
                    && owner.getOwnerId().equals(ownerId)) {
                return owner;
            }
        }
        return null;
    }

    // Adds each pet to its owner's list after loading.
    public void linkPets() {
        for (Pet pet : pets.getAll()) {
            Owner owner = findAnyOwnerById(pet.getOwnerId());

            if (owner != null) {
                owner.addPet(pet);
            }
        }
    }

    // An owner can only ever get their own record from here.
    public Owner getOwnProfile() {
        auth.require(Role.OWNER);
        return (Owner) auth.getCurrentUser();
    }

    public LoyaltyTier getLoyaltyTier(Owner owner) {
        return pricing.getTier(owner.getTotalDischargedSpending());
    }

    public void addOwner(Owner owner) {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
        boolean ownerIdTaken = !users.filter(user ->
                        user instanceof Owner other
                                && other.getOwnerId()
                                .equals(owner.getOwnerId()))
                .isEmpty();

        if (ownerIdTaken) {
            throw new DuplicateEntityException("Owner ID already exists.");
        }
        checkUsername(owner.getUsername(), null);
        users.add(owner);
        audit.record(AuditAction.ADD, owner.getOwnerId());
    }

    public void updateOwner(
            String ownerId, String username, String password,
            String fullName, String email, String phoneNumber) {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
        Owner owner = requireOwner(ownerId);

        // Validate everything first so a bad value changes nothing.
        Owner checked = new Owner(owner.getUserId(), username, password,
                fullName, email, UserStatus.ACTIVE, ownerId, phoneNumber);
        checkUsername(checked.getUsername(), owner);

        owner.setUsername(checked.getUsername());
        owner.setPassword(checked.getPassword());
        owner.setFullName(checked.getFullName());
        owner.setEmail(checked.getEmail());
        owner.setPhoneNumber(checked.getPhoneNumber());
        users.update(owner);
        audit.record(AuditAction.UPDATE, ownerId);
    }

    // Soft delete: the owner stays on file but becomes inactive.
    public void deleteOwner(String ownerId) {
        auth.require(Role.MANAGER);
        Owner owner = requireOwner(ownerId);

        boolean hasActivePet = !pets.filter(pet ->
                        pet.getOwnerId().equals(ownerId) && pet.isActive())
                .isEmpty();

        if (hasActivePet) {
            throw new EntityConstraintException(
                    "Cannot delete an owner who has active pets.");
        }
        users.softDelete(owner.getUserId());
        audit.record(AuditAction.SOFT_DELETE, ownerId);
    }

    public List<Owner> getInactiveOwners() {
        auth.require(Role.MANAGER);
        ArrayList<Owner> owners = new ArrayList<>();

        for (User user : users.getAll()) {
            if (user instanceof Owner owner && !owner.isActive()) {
                owners.add(owner);
            }
        }
        return owners;
    }

    // Restoring an owner does not bring back their pets.
    public void restoreOwner(String ownerId) {
        auth.require(Role.MANAGER);
        InputRules.requireOwnerId(ownerId);
        Owner owner = findAnyOwnerById(ownerId);

        if (owner == null || owner.isActive()) {
            throw new EntityNotFoundException("Inactive owner not found.");
        }
        owner.setStatus(UserStatus.ACTIVE);
        users.update(owner);
        audit.record(AuditAction.RESTORE, ownerId);
    }

    public String getNextUserId() {
        int highest = 0;

        for (User user : users.getAll()) {
            highest = Math.max(
                    highest, Integer.parseInt(user.getUserId().substring(2)));
        }
        return String.format("u-%05d", highest + 1);
    }

    // Used when the user typed the ID, so the format is checked first.
    public Owner requireOwner(String ownerId) {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
        InputRules.requireOwnerId(ownerId);
        Owner owner = findOwnerById(ownerId);

        if (owner == null) {
            throw new EntityNotFoundException("Owner not found.");
        }
        return owner;
    }

    void checkUsername(String username, User ignored) {
        for (User user : users.getAll()) {
            if (user != ignored && user.getUsername().equals(username)) {
                throw new DuplicateEntityException("Username already exists.");
            }
        }
    }
}
