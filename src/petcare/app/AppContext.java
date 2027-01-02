package petcare.app;

import petcare.model.ClinicRecords;
import petcare.model.Owner;
import petcare.persistence.AppointmentFileHandler;
import petcare.persistence.LogFileHandler;
import petcare.persistence.PetFileHandler;
import petcare.persistence.UserFileHandler;
import petcare.repository.AppointmentManageable;
import petcare.repository.AppointmentRepository;
import petcare.repository.AuditLogManageable;
import petcare.repository.AuditLogRepository;
import petcare.repository.PetManageable;
import petcare.repository.PetRepository;
import petcare.repository.UserManageable;
import petcare.repository.UserRepository;
import petcare.service.AppointmentLoadRules;
import petcare.service.AppointmentService;
import petcare.service.AuditService;
import petcare.service.AuthService;
import petcare.service.ClinicServices;
import petcare.service.DataService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import petcare.service.PricingService;
import petcare.service.RepositoryRecords;
import petcare.service.ReportService;
import petcare.service.UserService;
import petcare.ui.ConsoleMenu;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;

/**
 * Loads the data and connects the repositories to the services.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
class AppContext {

    private final ClinicServices services;
    private final DataService dataService;
    private final List<String> loadWarnings = new ArrayList<>();

    AppContext() throws IOException {
        PricingService pricing = new PricingService();
        Consumer<String> warnings = loadWarnings::add;

        // Load order: users and owners, pets, appointments, then the log.
        UserRepository users =
                new UserRepository(new UserFileHandler(warnings));
        PetRepository pets = new PetRepository(
                new PetFileHandler(warnings), users.getByType(Owner.class));
        AppointmentRepository appointments = new AppointmentRepository(
                new AppointmentFileHandler(new AppointmentLoadRules(
                        users.getAll(), pets.getAll(), pricing), warnings));
        AuditLogRepository log =
                new AuditLogRepository(new LogFileHandler(warnings));

        services = createServices(users, pets, appointments, log, pricing);
        dataService = new DataService(List.of(users, pets, appointments));

        // Link pets to owners and work out their spending.
        services.owners().linkPets();
        services.appointments().loadSpending();
    }

    // Services only see the repository interfaces, never the classes.
    private static ClinicServices createServices(
            UserManageable users, PetManageable pets,
            AppointmentManageable appointments, AuditLogManageable log,
            PricingService pricing) {
        AuthService auth = new AuthService(users);
        AuditService audit = new AuditService(log, auth);
        ClinicRecords records =
                new RepositoryRecords(users, pets, appointments);
        OwnerService owners = new OwnerService(
                users, pets, records, pricing, auth, audit);
        PetService petService =
                new PetService(pets, appointments, owners, auth, audit);

        return new ClinicServices(auth, owners, petService,
                new AppointmentService(appointments, users, owners,
                        petService, pricing, auth, audit),
                new ReportService(appointments, pets, users, pricing, auth),
                audit,
                new UserService(users, records, owners, auth, audit));
    }

    // Lines that were skipped while loading.
    List<String> getLoadWarnings() {
        return List.copyOf(loadWarnings);
    }

    ConsoleMenu createMenu(Scanner scanner) {
        return new ConsoleMenu(services, scanner);
    }

    void saveAll() {
        dataService.saveAll();
    }
}
