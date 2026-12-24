package petcare.repository;

import petcare.exception.DataAccessException;
import petcare.exception.DuplicateEntityException;
import petcare.exception.EntityNotFoundException;
import petcare.model.Appointment;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.persistence.AppointmentFileHandler;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps appointment records in memory and saves them to file.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentRepository implements AppointmentManageable {

    private final AppointmentFileHandler fileHandler;
    private final ArrayList<Appointment> items;

    public AppointmentRepository(
            AppointmentFileHandler fileHandler,
            List<Owner> owners,
            List<Pet> pets
    ) throws IOException {
        this.fileHandler = fileHandler;
        this.items = fileHandler.loadAppointments(owners, pets);
    }

    @Override
    public void add(Appointment item) {
        if (getById(item.getId()) != null) {
            throw new DuplicateEntityException("Appointment already exists.");
        }
        items.add(item);
        save();
    }

    // The object is already changed by the service, so only save it.
    @Override
    public void update(Appointment item) {
        if (!items.contains(item)) {
            throw new EntityNotFoundException("Appointment not found.");
        }
        save();
    }

    @Override
    public Appointment getById(String id) {
        for (Appointment item : items) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public List<Appointment> getAll() {
        return new ArrayList<>(items);
    }

    @Override
    public void save() {
        try {
            fileHandler.saveAppointments(items);
        } catch (IOException e) {
            throw new DataAccessException("Could not save data: " + e.getMessage());
        }
    }
}
