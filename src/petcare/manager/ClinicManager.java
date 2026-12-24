package petcare.manager;

import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Staff;
import petcare.model.User;
import petcare.model.UserStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Manages the owners, pets and appointments in the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ClinicManager {
    private static final String DISCHARGED = "Discharged";

    private static final String ROUTINE = "Routine";
    private static final String URGENT = "Urgent";
    private static final String EMERGENCY = "Emergency";

    private static final String EXPIRED = "EXPIRED";
    private static final String EXPIRING_SOON = "EXPIRING SOON";
    private static final String ACTIVE = "ACTIVE";

    private static final int WELLNESS_ALERT_DAYS = 30;

    private final ArrayList<Staff> staffMembers;
    private final ArrayList<Owner> owners;
    private final ArrayList<Pet> pets;
    private final ArrayList<Appointment> appointments;

    /**
     * Creates the lists used to store clinic records.
     */
    public ClinicManager() {
        staffMembers = new ArrayList<>();
        owners = new ArrayList<>();
        pets = new ArrayList<>();
        appointments = new ArrayList<>();
    }

    // =====================================
    // OWNER MANAGEMENT
    // =====================================

    /**
     * Finds an owner by ID.
     *
     */
    public Owner findOwnerById(String ownerId) {
        if (ownerId == null) {
            return null;
        }

        for (Owner owner : owners) {
            if (owner.getOwnerId().equals(ownerId)) {
                return owner;
            }
        }

        return null;
    }

    /**
     * Returns all owners.
     *
     */
    public ArrayList<Owner> getAllOwners() {
        return new ArrayList<>(owners);
    }

    /**
     * Adds a new owner.
     *
     */
    public void addOwner(Owner owner) {
        if (owner == null) {
            throw new IllegalArgumentException("Owner cannot be null.");
        }

        if (findOwnerById(owner.getOwnerId()) != null) {
            throw new IllegalArgumentException("Owner ID already exists.");
        }

        if (isUsernameTaken(owner.getUsername(), null)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        owners.add(owner);
    }

    /**
     * Updates an owner's details and login details.
     *
     */
    public void updateOwner(
            String ownerId, String username, String password,
            String fullName, String email, String phoneNumber) {
        Owner owner = findOwnerById(ownerId);

        if (owner == null) {
            throw new IllegalArgumentException("Owner not found.");
        }

        // Validate new information before modifying the existing owner.
        Owner checked = new Owner(owner.getUserId(), username, password,
                fullName, email, UserStatus.ACTIVE, ownerId, phoneNumber);

        if (isUsernameTaken(checked.getUsername(), owner)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        owner.setUsername(checked.getUsername());
        owner.setPassword(checked.getPassword());
        owner.setFullName(checked.getFullName());
        owner.setEmail(checked.getEmail());
        owner.setPhoneNumber(checked.getPhoneNumber());
    }

    /**
     * Adds a staff account.
     *
     */
    public void addStaff(Staff staff) {
        staffMembers.add(staff);
    }

    /**
     * Returns every account, staff first.
     *
     */
    public ArrayList<User> getAllUsers() {
        ArrayList<User> users = new ArrayList<>(staffMembers);
        users.addAll(owners);
        return users;
    }

    /**
     * Returns the next unused user ID.
     *
     */
    public String getNextUserId() {
        int highest = 0;

        for (User user : getAllUsers()) {
            highest = Math.max(
                    highest, Integer.parseInt(user.getUserId().substring(2)));
        }

        return String.format("u-%05d", highest + 1);
    }

    private boolean isUsernameTaken(String username, User ignored) {
        for (User user : getAllUsers()) {
            if (user != ignored && user.getUsername().equals(username)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Deletes an owner if they have no pets.
     *
     */
    public void deleteOwner(String ownerId) {
        Owner owner = findOwnerById(ownerId);

        if (owner == null) {
            throw new IllegalArgumentException("Owner not found.");
        }

        for (Pet pet : pets) {
            if (pet.getOwnerId().equals(ownerId)) {
                throw new IllegalArgumentException(
                        "Cannot delete owner with registered pets."
                );
            }
        }

        owners.remove(owner);
    }

    // =====================================
    // PET MANAGEMENT
    // =====================================

    /**
     * Finds a pet by microchip number.
     *
     */
    public Pet findPetByMicrochip(String microchipNumber) {
        if (microchipNumber == null) {
            return null;
        }

        for (Pet pet : pets) {
            if (pet.getMicrochipNumber().equals(microchipNumber)) {
                return pet;
            }
        }

        return null;
    }

    /**
     * Returns all pets.
     *
     */
    public ArrayList<Pet> getAllPets() {
        return new ArrayList<>(pets);
    }

    /**
     * Adds a new pet.
     *
     */
    public void addPet(Pet pet) {
        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null.");
        }

        if (findOwnerById(pet.getOwnerId()) == null) {
            throw new IllegalArgumentException("Owner does not exist.");
        }

        if (findPetByMicrochip(pet.getMicrochipNumber()) != null) {
            throw new IllegalArgumentException(
                    "Microchip number already exists."
            );
        }

        pets.add(pet);
        findOwnerById(pet.getOwnerId()).addPet(pet);
    }

    /**
     * Updates a pet's name and wellness plan expiry date.
     *
     */
    public void updatePet(
            String microchipNumber, String name, LocalDateTime expiryDate) {
        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException("Pet not found.");
        }

        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date is required.");
        }

        validatePetAppointmentDates(microchipNumber, expiryDate);

        // setName checks the value before anything is changed.
        pet.setName(name);
        pet.setWellnessPlanExpiryDate(expiryDate);
    }

    /**
     * Checks that the new expiry date does not affect active appointments.
     * do not prevent wellness plan updates.
     *
     */
    private void validatePetAppointmentDates(
            String microchipNumber, LocalDateTime expiryDate) {
        for (Appointment appointment : appointments) {
            boolean samePet = appointment.getMicrochipNumber().equals(microchipNumber);

            boolean activeAppointment = !DISCHARGED.equals(appointment.getStatus());

            if (samePet && activeAppointment
                    && !appointment.getAppointmentDate().isBefore(expiryDate)) {
                throw new IllegalArgumentException(
                        "Expiry date cannot be before an existing appointment."
                );
            }
        }
    }

    /**
     * Deletes a pet if it has no appointment records.
     *
     */
    public void deletePet(String microchipNumber) {
        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException("Pet not found.");
        }

        for (Appointment appointment : appointments) {
            boolean samePet = appointment.getMicrochipNumber().equals(microchipNumber);

            if (samePet) {
                throw new IllegalArgumentException(
                        "Cannot delete pet while appointment records exist, including discharged appointments."
                );
            }
        }

        pets.remove(pet);
        findOwnerById(pet.getOwnerId()).removePet(pet);
    }

    // =====================================
    // APPOINTMENT MANAGEMENT
    // =====================================

    /**
     * Finds an appointment by ID.
     *
     */
    public Appointment findAppointmentById(String appointmentId) {
        if (appointmentId == null) {
            return null;
        }

        for (Appointment appointment : appointments) {
            if (appointment.getId().equals(appointmentId)) {
                return appointment;
            }
        }

        return null;
    }

    /**
     * Returns all appointments.
     *
     */
    public ArrayList<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments);
    }

    /**
     * Adds a new appointment after checking its details.
     *
     */
    public void addAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }

        if (findAppointmentById(appointment.getId()) != null) {
            throw new IllegalArgumentException("Appointment ID already exists.");
        }

        validateAppointmentRelationships(appointment);

        appointments.add(appointment);
    }

    /**
     * Restores an appointment from storage.
     * even if their related owner or pet has been deleted.
     *
     */
    public void restoreAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException(
                    "Appointment cannot be null."
            );
        }

        if (findAppointmentById(appointment.getId()) != null) {
            throw new IllegalArgumentException(
                    "Appointment ID already exists."
            );
        }

        validateAppointmentRelationships(appointment);

        appointments.add(appointment);
        recordSpending(appointment);
    }

    // Adds the fee of a discharged appointment to the owner's total.
    private void recordSpending(Appointment appointment) {
        if (DISCHARGED.equals(appointment.getStatus())) {
            findOwnerById(appointment.getOwnerId())
                    .addDischargedSpending(appointment.getFee());
        }
    }

    /**
     * Checks the relationships for a discharged appointment.
     *
     */
    private void validateHistoricalAppointment(Appointment appointment) {
        Pet pet = findPetByMicrochip(appointment.getMicrochipNumber());

        if (pet == null) {
            return;
        }

        if (!pet.getOwnerId().equals(appointment.getOwnerId())) {
            throw new IllegalArgumentException("Pet does not belong to this owner.");
        }

        if (!appointment.getAppointmentDate().isBefore(
                pet.getWellnessPlanExpiryDate())) {
            throw new IllegalArgumentException(
                    "Appointment must be before the wellness plan expiry date."
            );
        }
    }

    /**
     * Checks that the owner, pet and wellness plan match.
     *
     */
    private void validateAppointmentRelationships(Appointment appointment) {
        if (findOwnerById(appointment.getOwnerId()) == null) {
            throw new IllegalArgumentException("Owner does not exist.");
        }

        Pet pet = findPetByMicrochip(appointment.getMicrochipNumber());

        if (pet == null) {
            throw new IllegalArgumentException("Pet does not exist.");
        }

        if (!pet.getOwnerId().equals(appointment.getOwnerId())) {
            throw new IllegalArgumentException("Pet does not belong to this owner.");
        }

        if (!appointment.getAppointmentDate().isBefore(
                pet.getWellnessPlanExpiryDate())) {
            throw new IllegalArgumentException(
                    "Appointment must be before the wellness plan expiry date."
            );
        }
    }

    /**
     * Updates an appointment status.
     *
     */
    public void updateAppointmentStatus(String appointmentId, String newStatus) {
        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Invalid appointment status update.");
        }

        appointment.updateStatus(newStatus);
        recordSpending(appointment);
    }

    /**
     * Changes an appointment to a higher priority.
     *
     */
    public void upgradeAppointmentPriority(String appointmentId, String newPriority) {
        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        appointment.upgradePriority(newPriority);
    }

    /**
     * Adds a PDF document to an appointment.
     *
     */
    public void addAppointmentDocument(
            String appointmentId, String documentName) {
        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        appointment.addDocument(documentName);
    }

    /**
     * Deletes an appointment if it has not been discharged.
     *
     */
    public void deleteAppointment(String appointmentId) {
        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        if (DISCHARGED.equals(appointment.getStatus())) {
            throw new IllegalArgumentException(
                    "Discharged appointments must be kept in the system."
            );
        }

        appointments.remove(appointment);
    }

    // =====================================
    // TRIAGE QUEUE
    // =====================================

    /**
     * Returns active appointments in triage order.
     *
     */
    public ArrayList<Appointment> getTriageQueue() {
        ArrayList<Appointment> queue = new ArrayList<>();

        for (Appointment appointment : appointments) {
            if (!DISCHARGED.equals(appointment.getStatus())) {
                queue.add(appointment);
            }
        }

        queue.sort(
                Comparator.comparingInt((Appointment appointment) ->
                                getPriorityRank(appointment.getPriority()))
                        .thenComparing(Appointment::getAppointmentDate)
        );

        return queue;
    }

    /**
     * Gets the sorting order for a priority.
     *
     */
    private int getPriorityRank(String priority) {
        return switch (priority) {
            case EMERGENCY -> 1;
            case URGENT -> 2;
            case ROUTINE -> 3;

            default -> throw new IllegalArgumentException("Invalid appointment priority.");
        };
    }

    // =====================================
    // WELLNESS PLAN ALERTS
    // =====================================

    /**
     * Returns pets with wellness plans expiring soon.
     *
     */
    public ArrayList<Pet> getUpcomingWellnessPlanAlerts() {
        return getPetsExpiringWithin30Days(LocalDateTime.now());
    }

    /**
     * Returns pets with expired wellness plans.
     *
     */
    public ArrayList<Pet> getExpiredWellnessPlans() {
        return getExpiredPets(LocalDateTime.now());
    }

    /**
     * Gets the wellness plan status for a pet.
     *
     */
    public String getWellnessAlertStatus(Pet pet) {
        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null.");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiry = pet.getWellnessPlanExpiryDate();

        if (expiry.isBefore(now)) {
            return EXPIRED;
        }

        if (!expiry.isAfter(now.plusDays(WELLNESS_ALERT_DAYS))) {
            return EXPIRING_SOON;
        }

        return ACTIVE;
    }

    /**
     * Finds pets expiring within 30 days of the given date.
     *
     */
    public ArrayList<Pet> getPetsExpiringWithin30Days(
            LocalDateTime currentDateTime) {
        if (currentDateTime == null) {
            throw new IllegalArgumentException("Current date cannot be null.");
        }

        ArrayList<Pet> expiringPets = new ArrayList<>();

        LocalDateTime endDate = currentDateTime.plusDays(WELLNESS_ALERT_DAYS);

        for (Pet pet : pets) {
            LocalDateTime expiryDate = pet.getWellnessPlanExpiryDate();

            if (!expiryDate.isBefore(currentDateTime) && !expiryDate.isAfter(endDate)) {
                expiringPets.add(pet);
            }
        }

        expiringPets.sort(Comparator.comparing(Pet::getWellnessPlanExpiryDate));

        return expiringPets;
    }

    /**
     * Finds pets that expired before the given date.
     *
     */
    public ArrayList<Pet> getExpiredPets(
            LocalDateTime currentDateTime) {
        if (currentDateTime == null) {
            throw new IllegalArgumentException("Current date cannot be null.");
        }

        ArrayList<Pet> expiredPets = new ArrayList<>();

        for (Pet pet : pets) {
            if (pet.getWellnessPlanExpiryDate().isBefore(currentDateTime)) {
                expiredPets.add(pet);
            }
        }

        expiredPets.sort(Comparator.comparing(Pet::getWellnessPlanExpiryDate));

        return expiredPets;
    }
}
