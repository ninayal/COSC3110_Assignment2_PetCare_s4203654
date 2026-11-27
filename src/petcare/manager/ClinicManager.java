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
    // APPOINTMENT DOCUMENTS
    // ==============================

    public void addAppointmentDocument(String appointmentId, String documentName) {
        Appointment appointment = findAppointmentById(appointmentId);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }
        appointment.addDocument(documentName);
    }

// ==============================
// WELLNESS PLAN ALERTS
// ==============================

    // Return pets whose plans expire within the next 30 days
    public ArrayList<Pet> getUpcomingWellnessPlanAlerts() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime limit = now.plusDays(30);
        ArrayList<Pet> alerts = new ArrayList<>();
        for (Pet pet : pets) {
            LocalDateTime expiry = pet.getWellnessPlanExpiryDate();
            if (!expiry.isBefore(now) && !expiry.isAfter(limit)) {
                alerts.add(pet);
            }
        }
        alerts.sort(Comparator.comparing(Pet::getWellnessPlanExpiryDate));
        return alerts;
    }

    // Return pets whose wellness plans have expired
    public ArrayList<Pet> getExpiredWellnessPlans() {
        LocalDateTime now = LocalDateTime.now();
        ArrayList<Pet> expired = new ArrayList<>();
        for (Pet pet : pets) {
            if (pet.getWellnessPlanExpiryDate().isBefore(now)) {
                expired.add(pet);
            }
        }
        expired.sort(Comparator.comparing(Pet::getWellnessPlanExpiryDate));
        return expired;
    }

    // Return the current wellness alert status of a pet
    public String getWellnessAlertStatus(Pet pet) {
        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (pet.getWellnessPlanExpiryDate().isBefore(now)) {
            return "EXPIRED";
        }
        if (!pet.getWellnessPlanExpiryDate().isAfter(now.plusDays(30))) {
            return "EXPIRING SOON";
        }
        return "ACTIVE";
    }

    // ==============================
    // OWNER MANAGEMENT
    // ==============================

    // Find an owner by ID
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

    // Return all owners
    public ArrayList<Owner> getAllOwners() {
        return new ArrayList<>(owners);
    }

    // Add a new owner
    public void addOwner(Owner owner) {

        if (owner == null) {
            throw new IllegalArgumentException("Owner cannot be null.");
        }

        if (findOwnerById(owner.getId()) != null) {
            throw new IllegalArgumentException("Owner ID already exists.");
        }

        owners.add(owner);
    }

    // Update owner information
    public void updateOwner(
            String ownerId,
            String fullName,
            String phoneNumber) {

        Owner owner = findOwnerById(ownerId);

        if (owner == null) {
            throw new IllegalArgumentException("Owner not found.");
        }

        // Validate new information before updating
        Owner validatedOwner = new Owner(
                ownerId,
                fullName,
                phoneNumber
        );

        owner.setFullName(validatedOwner.getFullName());
        owner.setPhoneNumber(validatedOwner.getPhoneNumber());
    }

    // Delete an owner if they have no registered pets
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

    // ==============================
    // PET MANAGEMENT
    // ==============================

    // Find a pet by microchip number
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

    // Return all pets
    public ArrayList<Pet> getAllPets() {
        return new ArrayList<>(pets);
    }

    // Add a new pet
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
    }

    // Update pet information
    public void updatePet(
            String microchipNumber,
            String name,
            String species,
            LocalDateTime expiryDate) {

        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException("Pet not found.");
        }

        // Validate new information
        Pet validatedPet = new Pet(
                pet.getMicrochipNumber(),
                name,
                species,
                pet.getOwnerId(),
                expiryDate
        );

        // Check existing appointments before updating expiry date
        for (Appointment appointment : appointments) {

            if (appointment.getMicrochipNumber().equals(microchipNumber)
                    && !appointment.getAppointmentDate()
                    .isBefore(expiryDate)) {

                throw new IllegalArgumentException(
                        "Expiry date cannot be before an existing appointment."
                );
            }
        }

        pet.setName(validatedPet.getName());
        pet.setSpecies(validatedPet.getSpecies());
        pet.setWellnessPlanExpiryDate(
                validatedPet.getWellnessPlanExpiryDate()
        );
    }

    // Delete a pet if it has no active appointments
    public void deletePet(String microchipNumber) {

        Pet pet = findPetByMicrochip(microchipNumber);

        if (pet == null) {
            throw new IllegalArgumentException("Pet not found.");
        }

        for (Appointment appointment : appointments) {

            if (appointment.getMicrochipNumber().equals(microchipNumber)
                    && !appointment.getStatus().equals("Discharged")) {

                throw new IllegalArgumentException(
                        "Cannot delete pet with active appointments."
                );
            }
        }

        pets.remove(pet);
    }

    // ==============================
    // APPOINTMENT MANAGEMENT
    // ==============================

    // Find an appointment by ID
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

    // Return all appointments
    public ArrayList<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments);
    }

    // Add a new appointment
    public void addAppointment(Appointment appointment) {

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

        if (findOwnerById(appointment.getOwnerId()) == null) {
            throw new IllegalArgumentException(
                    "Owner does not exist."
            );
        }

        Pet pet = findPetByMicrochip(
                appointment.getMicrochipNumber()
        );

        if (pet == null) {
            throw new IllegalArgumentException(
                    "Pet does not exist."
            );
        }

        if (!pet.getOwnerId().equals(appointment.getOwnerId())) {
            throw new IllegalArgumentException(
                    "Pet does not belong to this owner."
            );
        }

        if (!appointment.getAppointmentDate()
                .isBefore(pet.getWellnessPlanExpiryDate())) {

            throw new IllegalArgumentException(
                    "Appointment must be before the wellness plan expiry date."
            );
        }

        appointments.add(appointment);
    }

    // Update appointment status
    public void updateAppointmentStatus(
            String appointmentId,
            String newStatus) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException(
                    "Appointment not found."
            );
        }

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Invalid appointment status update."
            );
        }

        appointment.updateStatus(newStatus);
    }

    // Upgrade appointment priority
    public void upgradeAppointmentPriority(
            String appointmentId,
            String newPriority) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException(
                    "Appointment not found."
            );
        }

        appointment.upgradePriority(newPriority);
    }

    // Delete an appointment, except discharged records
    public void deleteAppointment(String appointmentId) {

        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment == null) {
            throw new IllegalArgumentException(
                    "Appointment not found."
            );
        }

        if (appointment.getStatus().equals("Discharged")) {
            throw new IllegalArgumentException(
                    "Discharged appointments must be kept in the system."
            );
        }

        appointments.remove(appointment);
    }

    // ==============================
    // TRIAGE QUEUE
    // ==============================

    // Return active appointments sorted by priority and date
    public ArrayList<Appointment> getTriageQueue() {

        ArrayList<Appointment> queue = new ArrayList<>();

        for (Appointment appointment : appointments) {

            if (!appointment.getStatus().equals("Discharged")) {
                queue.add(appointment);
            }
        }

        // Emergency -> Urgent -> Routine
        // Earlier appointment dates come first
        queue.sort(
                Comparator.comparingInt(
                        (Appointment appointment) ->
                                getPriorityRank(appointment.getPriority())
                ).thenComparing(Appointment::getAppointmentDate)
        );

        return queue;
    }

    // Return a number based on priority
    private int getPriorityRank(String priority) {

        switch (priority) {
            case "Emergency":
                return 1;

            case "Urgent":
                return 2;

            case "Routine":
                return 3;

            default:
                throw new IllegalArgumentException(
                        "Invalid appointment priority."
                );
        }
    }

    // ==============================
    // WELLNESS PLAN ALERTS
    // ==============================

    // Return pets whose plans expire within the next 30 days
    public ArrayList<Pet> getPetsExpiringWithin30Days() {
        return getPetsExpiringWithin30Days(LocalDateTime.now());
    }

    // Version with a reference date for testing
    public ArrayList<Pet> getPetsExpiringWithin30Days(
            LocalDateTime currentDateTime) {

        if (currentDateTime == null) {
            throw new IllegalArgumentException(
                    "Current date cannot be null."
            );
        }

        ArrayList<Pet> expiringPets = new ArrayList<>();

        LocalDateTime endDate = currentDateTime.plusDays(30);

        for (Pet pet : pets) {

            LocalDateTime expiryDate =
                    pet.getWellnessPlanExpiryDate();

            if (!expiryDate.isBefore(currentDateTime)
                    && !expiryDate.isAfter(endDate)) {

                expiringPets.add(pet);
            }
        }

        expiringPets.sort(
                Comparator.comparing(Pet::getWellnessPlanExpiryDate)
        );

        return expiringPets;
    }

    // Return pets whose wellness plans have expired
    public ArrayList<Pet> getExpiredPets() {
        return getExpiredPets(LocalDateTime.now());
    }

    // Version with a reference date for testing
    public ArrayList<Pet> getExpiredPets(
            LocalDateTime currentDateTime) {

        if (currentDateTime == null) {
            throw new IllegalArgumentException(
                    "Current date cannot be null."
            );
        }

        ArrayList<Pet> expiredPets = new ArrayList<>();

        for (Pet pet : pets) {

            if (pet.getWellnessPlanExpiryDate()
                    .isBefore(currentDateTime)) {

                expiredPets.add(pet);
            }
        }

        expiredPets.sort(
                Comparator.comparing(Pet::getWellnessPlanExpiryDate)
        );

        return expiredPets;
    }
}
