package petcare.manager;

import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Appointment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Manages owners, pets and appointments registered with the clinic.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ClinicManager {

    // Business rule constants
    private static final int WELLNESS_ALERT_DAYS = 30;

    // Priority ranking constants
    private static final int EMERGENCY_RANK = 1;
    private static final int URGENT_RANK = 2;
    private static final int ROUTINE_RANK = 3;

    // Store all clinic records
    private final ArrayList<Owner> owners;
    private final ArrayList<Pet> pets;
    private final ArrayList<Appointment> appointments;

    // Constructor
    public ClinicManager() {
        owners = new ArrayList<>();
        pets = new ArrayList<>();
        appointments = new ArrayList<>();
    }

    // ==============================
    // OWNER MANAGEMENT
    // ==============================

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

    public ArrayList<Owner> getAllOwners() {
        return new ArrayList<>(owners);
    }

    public void addOwner(Owner owner) {

        if (owner == null) {
            throw new IllegalArgumentException("Owner cannot be null.");
        }

        if (findOwnerById(owner.getId()) != null) {
            throw new IllegalArgumentException("Owner ID already exists.");
        }

        owners.add(owner);
    }

    public void updateOwner(String ownerId, String fullName, String phoneNumber) {

        Owner owner = findOwnerById(ownerId);

        if (owner == null) {
            throw new IllegalArgumentException("Owner not found.");
        }

        Owner validatedOwner = new Owner(ownerId, fullName, phoneNumber);

        owner.setFullName(validatedOwner.getFullName());
        owner.setPhoneNumber(validatedOwner.getPhoneNumber());
    }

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

    // ==============================
    // PET MANAGEMENT
    // ==============================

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

    public ArrayList<Pet> getAllPets() {
        return new ArrayList<>(pets);
    }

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

    public void updatePet(String microchipNumber, String name, String species, LocalDateTime expiryDate) {

        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException("Pet not found.");
        }

        Pet validatedPet = new Pet(pet.getMicrochipNumber(), name, species, pet.getOwnerId(), expiryDate);

        for (Appointment appointment : appointments) {

            if (appointment.getMicrochipNumber().equals(microchipNumber) && !appointment.getAppointmentDate().isBefore(expiryDate)) {

                throw new IllegalArgumentException("Expiry date cannot be before an existing appointment.");
            }
        }

        pet.setName(validatedPet.getName());
        pet.setSpecies(validatedPet.getSpecies());
        pet.setWellnessPlanExpiryDate(validatedPet.getWellnessPlanExpiryDate());
    }

    public void deletePet(String microchipNumber) {

        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException("Pet not found.");
        }

        for (Appointment appointment : appointments) {

            if (appointment.getMicrochipNumber().equals(microchipNumber) && !Appointment.DISCHARGED.equals(appointment.getStatus())) {

                throw new IllegalArgumentException("Cannot delete pet with active appointments.");
            }
        }

        pets.remove(pet);
    }

    // ==============================
    // APPOINTMENT MANAGEMENT
    // ==============================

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

    public ArrayList<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments);
    }

    public void addAppointment(Appointment appointment) {

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }

        if (findAppointmentById(appointment.getId()) != null) {
            throw new IllegalArgumentException("Appointment ID already exists.");
        }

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

        appointments.add(appointment);
    }

    public void updateAppointmentStatus(String appointmentId, String newStatus) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        if (newStatus == null) {
            throw new IllegalArgumentException("Invalid appointment status update.");
        }

        appointment.updateStatus(newStatus);
    }

    public void upgradeAppointmentPriority(String appointmentId, String newPriority) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        appointment.upgradePriority(newPriority);
    }

    public void addAppointmentDocument(String appointmentId, String documentName) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        appointment.addDocument(documentName);
    }

    public void deleteAppointment(String appointmentId) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        if (Appointment.DISCHARGED.equals(appointment.getStatus())) {
            throw new IllegalArgumentException("Discharged appointments must be kept in the system.");
        }

        appointments.remove(appointment);
    }

    // ==============================
    // TRIAGE QUEUE
    // ==============================

    public ArrayList<Appointment> getTriageQueue() {

        ArrayList<Appointment> queue = new ArrayList<>();

        for (Appointment appointment : appointments) {

            if (!Appointment.DISCHARGED.equals(appointment.getStatus())) {
                queue.add(appointment);
            }
        }

        queue.sort(Comparator.comparingInt((Appointment appointment) -> getPriorityRank(appointment.getPriority())).thenComparing(Appointment::getAppointmentDate));

        return queue;
    }

    private int getPriorityRank(String priority) {

        switch (priority) {
            case Appointment.EMERGENCY:
                return EMERGENCY_RANK;

            case Appointment.URGENT:
                return URGENT_RANK;

            case Appointment.ROUTINE:
                return ROUTINE_RANK;

            default:
                throw new IllegalArgumentException("Invalid appointment priority.");
        }
    }

    // ==============================
    // WELLNESS PLAN ALERTS
    // ==============================

    // Public methods used by the dashboard
    public ArrayList<Pet> getUpcomingWellnessPlanAlerts() {
        return getPetsExpiringWithin30Days(LocalDateTime.now());
    }

    public ArrayList<Pet> getExpiredWellnessPlans() {
        return getExpiredPets(LocalDateTime.now());
    }

    // Return the current wellness alert status of a pet
    public String getWellnessAlertStatus(Pet pet) {

        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null.");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiry = pet.getWellnessPlanExpiryDate();

        if (expiry.isBefore(now)) {
            return "EXPIRED";
        }

        if (!expiry.isAfter(now.plusDays(WELLNESS_ALERT_DAYS))) {
            return "EXPIRING SOON";
        }

        return "ACTIVE";
    }

    // Return pets whose plans expire within the next 30 days
    public ArrayList<Pet> getPetsExpiringWithin30Days() {
        return getPetsExpiringWithin30Days(LocalDateTime.now());
    }

    // Main implementation with a reference date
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

    // Return pets whose wellness plans have expired
    public ArrayList<Pet> getExpiredPets() {
        return getExpiredPets(LocalDateTime.now());
    }

    // Main implementation with a reference date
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
