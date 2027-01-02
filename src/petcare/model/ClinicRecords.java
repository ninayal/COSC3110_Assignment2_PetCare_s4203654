package petcare.model;

/**
 * Questions an account asks the clinic before it can be deactivated.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public interface ClinicRecords {

    boolean hasActivePets(String ownerId);

    boolean hasOpenAppointments(String vetStaffId);

    long countActiveManagers();
}
