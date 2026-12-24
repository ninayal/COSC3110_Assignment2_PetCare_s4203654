package petcare.repository;

import petcare.model.Appointment;

/**
 * Storage contract for appointments. There is no delete method.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public interface AppointmentManageable extends CrudRepository<Appointment> {
}
