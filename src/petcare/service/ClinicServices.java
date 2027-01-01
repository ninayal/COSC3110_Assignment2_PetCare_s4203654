package petcare.service;

/**
 * The services the menus need, passed around as one object.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public record ClinicServices(
        AuthService auth,
        OwnerService owners,
        PetService pets,
        AppointmentService appointments,
        ReportService reports,
        AuditService audit,
        UserService users) {
}
