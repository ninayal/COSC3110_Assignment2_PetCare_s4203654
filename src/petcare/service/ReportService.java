package petcare.service;

import petcare.model.Appointment;
import petcare.model.Pet;
import petcare.model.Role;
import petcare.repository.AppointmentManageable;
import petcare.repository.PetManageable;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Builds the triage queue and wellness plan alerts.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ReportService {

    private static final int WELLNESS_ALERT_DAYS = 30;

    private final AppointmentManageable appointments;
    private final PetManageable pets;
    private final AuthService auth;

    public ReportService(
            AppointmentManageable appointments,
            PetManageable pets,
            AuthService auth
    ) {
        this.appointments = appointments;
        this.pets = pets;
        this.auth = auth;
    }

    // Emergency first, then by appointment date.
    public List<Appointment> getTriageQueue() {
        auth.require(Role.MANAGER, Role.VET);
        Comparator<Appointment> order = Comparator
                .comparingInt((Appointment a) -> priorityRank(a.getPriority()))
                .thenComparing(Appointment::getAppointmentDate);

        return appointments.getAllSorted(order).stream()
                .filter(a -> !"Discharged".equals(a.getStatus()))
                .toList();
    }

    public List<Pet> getUpcomingWellnessPlanAlerts() {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusDays(WELLNESS_ALERT_DAYS);

        return activePetsByExpiry().stream()
                .filter(pet -> !pet.getWellnessPlanExpiryDate().isBefore(now)
                        && !pet.getWellnessPlanExpiryDate().isAfter(end))
                .toList();
    }

    public List<Pet> getExpiredWellnessPlans() {
        auth.require(Role.MANAGER, Role.RECEPTIONIST);
        LocalDateTime now = LocalDateTime.now();

        return activePetsByExpiry().stream()
                .filter(pet -> pet.getWellnessPlanExpiryDate().isBefore(now))
                .toList();
    }

    public String getWellnessAlertStatus(Pet pet) {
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

    private List<Pet> activePetsByExpiry() {
        return pets.getAllSorted(
                        Comparator.comparing(Pet::getWellnessPlanExpiryDate))
                .stream()
                .filter(Pet::isActive)
                .toList();
    }

    private int priorityRank(String priority) {
        return switch (priority) {
            case "Emergency" -> 1;
            case "Urgent" -> 2;
            default -> 3;
        };
    }
}
