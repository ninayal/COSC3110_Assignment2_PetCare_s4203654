package petcare.repository;

import petcare.model.Appointment;
import petcare.persistence.AppointmentFileHandler;

import java.io.IOException;
import java.util.List;

/**
 * Stores appointments. It has no delete method.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentRepository extends InMemoryRepository<Appointment>
        implements AppointmentManageable {

    private final AppointmentFileHandler fileHandler;

    public AppointmentRepository(AppointmentFileHandler fileHandler)
            throws IOException {
        super(fileHandler.loadAppointments(), "Appointment");
        this.fileHandler = fileHandler;
    }

    @Override
    protected String idOf(Appointment item) {
        return item.getId();
    }

    @Override
    protected void write(List<Appointment> records) throws IOException {
        fileHandler.saveAppointments(records);
    }
}
