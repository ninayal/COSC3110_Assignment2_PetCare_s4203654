package petcare.app;

import petcare.model.Owner;
import petcare.persistence.AppointmentFileHandler;
import petcare.persistence.LogFileHandler;
import petcare.persistence.PetFileHandler;
import petcare.persistence.UserFileHandler;
import petcare.repository.AppointmentRepository;
import petcare.repository.AuditLogRepository;
import petcare.repository.PetRepository;
import petcare.repository.UserRepository;
import petcare.service.AppointmentLoadRules;
import petcare.service.AppointmentService;
import petcare.service.AuditService;
import petcare.service.AuthService;
import petcare.service.DataService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import petcare.service.PricingService;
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

    private final AuthService auth;
    private final AuditService auditService;
    private final OwnerService ownerService;
    private final PetService petService;
    private final AppointmentService appointmentService;
    private final ReportService reportService;
    private final UserService userService;
    private final DataService dataService;
    private final List<String> loadWarnings = new ArrayList<>();

    AppContext() throws IOException {
        PricingService pricing = new PricingService();
        Consumer<String> warnings = loadWarnings::add;

        // Load order: users and owners, pets, appointments, then the log.
        UserRepository users =
                new UserRepository(new UserFileHandler(warnings));
        PetRepository pets = new PetRepository(
                new PetFileHandler(warnings), ownersIn(users));
        AppointmentRepository appointments = new AppointmentRepository(
                new AppointmentFileHandler(new AppointmentLoadRules(
                        users.getAll(), pets.getAll(), pricing), warnings));

        auth = new AuthService(users);
        auditService = new AuditService(
                new AuditLogRepository(new LogFileHandler(warnings)), auth);
        ownerService = new OwnerService(
                users, pets, pricing, auth, auditService);
        petService = new PetService(
                pets, appointments, ownerService, auth, auditService);
        appointmentService = new AppointmentService(
                appointments, users, ownerService, petService, pricing,
                auth, auditService);
        reportService = new ReportService(
                appointments, pets, users, pricing, auth);
        userService = new UserService(
                users, appointments, ownerService, auth, auditService);
        dataService = new DataService(List.of(users, pets, appointments));

        // Link pets to owners and work out their spending.
        ownerService.linkPets();
        appointmentService.loadSpending();
    }

    private static List<Owner> ownersIn(UserRepository users) {
        List<Owner> owners = new ArrayList<>();
        users.getAll().forEach(user -> {
            if (user instanceof Owner owner) {
                owners.add(owner);
            }
        });
        return owners;
    }

    // Lines that were skipped while loading.
    List<String> getLoadWarnings() {
        return List.copyOf(loadWarnings);
    }

    ConsoleMenu createMenu(Scanner scanner) {
        return new ConsoleMenu(auth, ownerService, petService,
                appointmentService, reportService, auditService,
                userService, scanner);
    }

    void saveAll() {
        dataService.saveAll();
    }
}
