package petcare.manager;

import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Manages owners, pets and appointments registered with the clinic.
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

    private final ArrayList<Owner> owners;
    private final ArrayList<Pet> pets;
    private final ArrayList<Appointment> appointments;

    /**
     * Creates an empty clinic manager.
     */
    public ClinicManager() {
        owners = new ArrayList<>();
        pets = new ArrayList<>();
        appointments = new ArrayList<>();
    }

    // =====================================
    // OWNER MANAGEMENT
    // =====================================

    /**
     * Finds an owner using their ID.
     *
     * @param ownerId owner identifier
     * @return matching owner, or null if not found
     */
    public Owner findOwnerById(String ownerId) {

        if (ownerId == null) {
            return null;
        }

        for (Owner owner : owners) {
            if (owner.getId().equals(ownerId)) {
                return owner;
            }
        }

        return null;
    }

    /**
     * Returns a copy of all registered owners.
     *
     * @return owner collection copy
     */
    public ArrayList<Owner> getAllOwners() {
        return new ArrayList<>(owners);
    }

    /**
     * Registers a new owner.
     *
     * @param owner owner to register
     */
    public void addOwner(Owner owner) {

        if (owner == null) {
            throw new IllegalArgumentException("Owner cannot be null.");
        }

        if (findOwnerById(owner.getId()) != null) {
            throw new IllegalArgumentException("Owner ID already exists.");
        }

        owners.add(owner);
    }

    /**
     * Updates an owner's name and phone number.
     *
     * @param ownerId     owner identifier
     * @param fullName    new full name
     * @param phoneNumber new phone number
     */
    public void updateOwner(String ownerId, String fullName, String phoneNumber) {

        Owner owner = findOwnerById(ownerId);

        if (owner == null) {
            throw new IllegalArgumentException("Owner not found.");
        }

        // Validate new information before modifying the existing owner.
        Owner validatedOwner = new Owner(ownerId, fullName, phoneNumber);

        owner.setFullName(validatedOwner.getFullName());
        owner.setPhoneNumber(validatedOwner.getPhoneNumber());
    }

    /**
     * Deletes an owner who has no registered pets.
     *
     * @param ownerId owner identifier
     */
    public void deleteOwner(String ownerId) {

        Owner owner = findOwnerById(ownerId);

        if (owner == null) {
            throw new IllegalArgumentException("Owner not found.");
        }

        for (Pet pet : pets) {
            if (pet.getOwnerId().equals(ownerId)) {
                throw new IllegalArgumentException("Cannot delete owner with registered pets.");
            }
        }

        owners.remove(owner);
    }

    // =====================================
    // PET MANAGEMENT
    // =====================================

    /**
     * Finds a pet using its microchip number.
     *
     * @param microchipNumber pet microchip number
     * @return matching pet, or null if not found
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
     * Returns a copy of all registered pets.
     *
     * @return pet collection copy
     */
    public ArrayList<Pet> getAllPets() {
        return new ArrayList<>(pets);
    }

    /**
     * Registers a new pet.
     *
     * @param pet pet to register
     */
    public void addPet(Pet pet) {

        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null.");
        }

        if (findOwnerById(pet.getOwnerId()) == null) {
            throw new IllegalArgumentException("Owner does not exist.");
        }

        if (findPetByMicrochip(pet.getMicrochipNumber()) != null) {
            throw new IllegalArgumentException("Microchip number already exists.");
        }

        pets.add(pet);
    }

    /**
     * Updates a pet's information.
     *
     * @param microchipNumber pet identifier
     * @param name            new pet name
     * @param species         new species
     * @param expiryDate      new wellness expiry date
     */
    public void updatePet(String microchipNumber, String name, String species, LocalDateTime expiryDate) {

        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException("Pet not found.");
        }

        // Validate all new pet information first.
        Pet validatedPet = new Pet(pet.getMicrochipNumber(), name, species, pet.getOwnerId(), expiryDate);

        validatePetAppointmentDates(microchipNumber, expiryDate);

        pet.setName(validatedPet.getName());
        pet.setSpecies(validatedPet.getSpecies());
        pet.setWellnessPlanExpiryDate(validatedPet.getWellnessPlanExpiryDate());
    }

    /**
     * Ensures that a new expiry date does not invalidate
     * existing active appointments.
     * <p>
     * Discharged appointments are historical records and
     * do not prevent wellness plan updates.
     *
     * @param microchipNumber pet identifier
     * @param expiryDate      proposed expiry date
     */
    private void validatePetAppointmentDates(String microchipNumber, LocalDateTime expiryDate) {

        for (Appointment appointment : appointments) {

            boolean samePet = appointment.getMicrochipNumber().equals(microchipNumber);

            boolean activeAppointment = !DISCHARGED.equals(appointment.getStatus());

            if (samePet && activeAppointment && !appointment.getAppointmentDate().isBefore(expiryDate)) {

                throw new IllegalArgumentException("Expiry date cannot be before an existing appointment.");
            }
        }
    }

    /**
     * Deletes a pet if it has no active appointments.
     *
     * @param microchipNumber pet identifier
     */
    public void deletePet(String microchipNumber) {

        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException("Pet not found.");
        }

        for (Appointment appointment : appointments) {

            boolean samePet = appointment.getMicrochipNumber().equals(microchipNumber);

            boolean activeAppointment = !DISCHARGED.equals(appointment.getStatus());

            if (samePet && activeAppointment) {
                throw new IllegalArgumentException("Cannot delete pet with active appointments.");
            }
        }

        pets.remove(pet);
    }

    // =====================================
    // APPOINTMENT MANAGEMENT
    // =====================================

    /**
     * Finds an appointment using its ID.
     *
     * @param appointmentId appointment identifier
     * @return matching appointment, or null if not found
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
     * Returns a copy of all appointments.
     *
     * @return appointment collection copy
     */
    public ArrayList<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments);
    }

    /**
     * Adds a new appointment after validating its relationships.
     *
     * @param appointment appointment to register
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
     * Restores an appointment loaded from persistent storage.
     * <p>
     * Active appointments must reference existing owners and pets.
     * Discharged appointments are retained as historical records,
     * even if their related owner or pet has been deleted.
     *
     * @param appointment appointment to restore
     */
    public void restoreAppointment(Appointment appointment) {

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }

        if (findAppointmentById(appointment.getId()) != null) {
            throw new IllegalArgumentException("Appointment ID already exists.");
        }

        if (DISCHARGED.equals(appointment.getStatus())) {

            validateHistoricalAppointment(appointment);

        } else {

            validateAppointmentRelationships(appointment);
        }

        appointments.add(appointment);
    }

    /**
     * Validates relationships for historical appointments.
     * <p>
     * If the pet still exists, its owner relationship must remain
     * consistent. Missing pets are permitted for historical records.
     *
     * @param appointment historical appointment
     */
    private void validateHistoricalAppointment(Appointment appointment) {

        Pet pet = findPetByMicrochip(appointment.getMicrochipNumber());

        if (pet == null) {
            return;
        }

        if (!pet.getOwnerId().equals(appointment.getOwnerId())) {
            throw new IllegalArgumentException("Pet does not belong to this owner.");
        }

        if (!appointment.getAppointmentDate().isBefore(pet.getWellnessPlanExpiryDate())) {

            throw new IllegalArgumentException("Appointment must be before the wellness plan expiry date.");
        }
    }

    /**
     * Validates the owner, pet and wellness plan relationship.
     *
     * @param appointment appointment to validate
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

        if (!appointment.getAppointmentDate().isBefore(pet.getWellnessPlanExpiryDate())) {

            throw new IllegalArgumentException("Appointment must be before the wellness plan expiry date.");
        }
    }

    /**
     * Updates an appointment's status.
     *
     * @param appointmentId appointment identifier
     * @param newStatus     requested status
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
    }

    /**
     * Upgrades an appointment's priority.
     *
     * @param appointmentId appointment identifier
     * @param newPriority   requested priority
     */
    public void upgradeAppointmentPriority(String appointmentId, String newPriority) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        appointment.upgradePriority(newPriority);
    }

    /**
     * Attaches a PDF document to an appointment.
     *
     * @param appointmentId appointment identifier
     * @param documentName  PDF document name
     */
    public void addAppointmentDocument(String appointmentId, String documentName) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        appointment.addDocument(documentName);
    }

    /**
     * Deletes an appointment unless it has been discharged.
     *
     * @param appointmentId appointment identifier
     */
    public void deleteAppointment(String appointmentId) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        if (DISCHARGED.equals(appointment.getStatus())) {
            throw new IllegalArgumentException("Discharged appointments must be kept in the system.");
        }

        appointments.remove(appointment);
    }

    // =====================================
    // TRIAGE QUEUE
    // =====================================

    /**
     * Returns active appointments ordered by priority and date.
     * <p>
     * Priority order:
     * Emergency -> Urgent -> Routine.
     *
     * @return sorted triage queue
     */
    public ArrayList<Appointment> getTriageQueue() {

        ArrayList<Appointment> queue = new ArrayList<>();

        for (Appointment appointment : appointments) {

            if (!DISCHARGED.equals(appointment.getStatus())) {
                queue.add(appointment);
            }
        }

        queue.sort(Comparator.comparingInt((Appointment appointment) -> getPriorityRank(appointment.getPriority())).thenComparing(Appointment::getAppointmentDate));

        return queue;
    }

    /**
     * Returns the sorting rank of an appointment priority.
     *
     * @param priority appointment priority
     * @return priority rank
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
     * Returns pets whose wellness plans expire within 30 days.
     *
     * @return upcoming wellness plan alerts
     */
    public ArrayList<Pet> getUpcomingWellnessPlanAlerts() {

        return getPetsExpiringWithin30Days(LocalDateTime.now());
    }

    /**
     * Returns pets whose wellness plans have expired.
     *
     * @return expired wellness plans
     */
    public ArrayList<Pet> getExpiredWellnessPlans() {

        return getExpiredPets(LocalDateTime.now());
    }

    /**
     * Determines the wellness alert status of a pet.
     *
     * @param pet pet to evaluate
     * @return EXPIRED, EXPIRING SOON or ACTIVE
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
     * Finds pets whose wellness plans expire within 30 days
     * from a specified date.
     *
     * @param currentDateTime reference date and time
     * @return pets with upcoming expiry dates
     */
    public ArrayList<Pet> getPetsExpiringWithin30Days(LocalDateTime currentDateTime) {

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
     * Finds pets whose wellness plans expired before a specified date.
     *
     * @param currentDateTime reference date and time
     * @return pets with expired wellness plans
     */
    public ArrayList<Pet> getExpiredPets(LocalDateTime currentDateTime) {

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
