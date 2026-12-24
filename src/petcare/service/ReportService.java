package petcare.service;

import petcare.model.Appointment;
import petcare.model.Pet;
import petcare.model.Role;
import petcare.model.User;
import petcare.model.Veterinarian;
import petcare.repository.AppointmentManageable;
import petcare.repository.PetManageable;
import petcare.repository.UserManageable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the triage queue, alerts, reports and searches.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ReportService {

    private static final int WELLNESS_ALERT_DAYS = 30;

    private final AppointmentManageable appointments;
    private final PetManageable pets;
    private final UserManageable users;
    private final PricingService pricing;
    private final AuthService auth;

    public ReportService(
            AppointmentManageable appointments,
            PetManageable pets,
            UserManageable users,
            PricingService pricing,
            AuthService auth
    ) {
        this.appointments = appointments;
        this.pets = pets;
        this.users = users;
        this.pricing = pricing;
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

    // Discharged appointments in the day, week or month of the date.
    public RevenueSummary getRevenueByPeriod(
            LocalDate date, ReportPeriod period) {
        auth.require(Role.MANAGER);

        LocalDate first = period.getFirstDay(date);
        LocalDate last = period.getLastDay(date);
        RevenueSummary summary = new RevenueSummary();

        for (Appointment appointment : dischargedAppointments()) {
            if (isBetween(appointment, first, last)) {
                addTo(summary, appointment);
            }
        }
        return summary;
    }

    // Every veterinarian is listed, even with no discharged appointments.
    public Map<Veterinarian, RevenueSummary> getRevenueByVeterinarian() {
        auth.require(Role.MANAGER);
        Map<Veterinarian, RevenueSummary> report = new LinkedHashMap<>();

        for (User user : users.getAll()) {
            if (user instanceof Veterinarian vet) {
                RevenueSummary summary = new RevenueSummary();

                for (Appointment appointment : dischargedAppointments()) {
                    if (appointment.getAssignedVetId()
                            .equals(vet.getStaffId())) {
                        addTo(summary, appointment);
                    }
                }
                report.put(vet, summary);
            }
        }
        return report;
    }

    public Map<LoyaltyTier, RevenueSummary> getTierSummary() {
        auth.require(Role.MANAGER);
        Map<LoyaltyTier, RevenueSummary> report =
                new EnumMap<>(LoyaltyTier.class);

        for (LoyaltyTier tier : LoyaltyTier.values()) {
            report.put(tier, new RevenueSummary());
        }
        for (Appointment appointment : dischargedAppointments()) {
            LoyaltyTier tier = pricing.getAppliedTier(appointment.getFee(),
                    appointment.getBaseFee(), appointment.getPriority());
            addTo(report.get(tier), appointment);
        }
        return report;
    }

    // All the given conditions must match. Oldest appointment first.
    public List<Appointment> searchAppointments(AppointmentFilter filter) {
        auth.require(Role.MANAGER, Role.VET, Role.RECEPTIONIST);

        return appointments.getAllSorted(
                        Comparator.comparing(Appointment::getAppointmentDate))
                .stream()
                .filter(a -> filter.getStatus() == null
                        || filter.getStatus().equals(a.getStatus()))
                .filter(a -> filter.getPriority() == null
                        || filter.getPriority().equals(a.getPriority()))
                .filter(a -> filter.getOwnerId() == null
                        || filter.getOwnerId().equals(a.getOwnerId()))
                .filter(a -> filter.getSpecies() == null
                        || isSpecies(a, filter.getSpecies()))
                .filter(a -> isBetween(
                        a, filter.getFromDate(), filter.getToDate()))
                .toList();
    }

    private List<Appointment> dischargedAppointments() {
        return appointments.filter(
                a -> "Discharged".equals(a.getStatus()));
    }

    // A missing limit means there is no limit on that side.
    private boolean isBetween(
            Appointment appointment, LocalDate from, LocalDate to) {
        LocalDate date = appointment.getAppointmentDate().toLocalDate();

        return (from == null || !date.isBefore(from))
                && (to == null || !date.isAfter(to));
    }

    // Inactive pets are included because their history still counts.
    private boolean isSpecies(Appointment appointment, String species) {
        Pet pet = pets.getById(appointment.getMicrochipNumber());

        return pet != null && pet.getSpecies().equalsIgnoreCase(species);
    }

    private void addTo(RevenueSummary summary, Appointment appointment) {
        summary.add(appointment.getFee(), pricing.getSavings(
                appointment.getFee(), appointment.getBaseFee(),
                appointment.getPriority()));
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
