package petcare.app;

import petcare.exception.PetCareException;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.persistence.AppointmentFileHandler;
import petcare.persistence.LogFileHandler;
import petcare.persistence.PetFileHandler;
import petcare.persistence.UserFileHandler;
import petcare.repository.AppointmentRepository;
import petcare.repository.AuditLogRepository;
import petcare.repository.PetRepository;
import petcare.repository.UserRepository;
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

/**
 * Starts the PetCare management system.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class Main {

    public static void main(String[] args) {
        try {
            PricingService pricing = new PricingService();

            // Load order: users and owners, pets, then appointments.
            UserRepository users = new UserRepository(new UserFileHandler());

            List<Owner> owners = new ArrayList<>();
            users.getAll().forEach(user -> {
                if (user instanceof Owner owner) {
                    owners.add(owner);
                }
            });

            PetRepository pets =
                    new PetRepository(new PetFileHandler(), owners);

            AppointmentRepository appointments = new AppointmentRepository(
                    new AppointmentFileHandler(pricing), owners, pets.getAll());

            // The audit log is loaded last.
            AuthService auth = new AuthService(users);
            AuditService auditService = new AuditService(
                    new AuditLogRepository(new LogFileHandler()), auth);

            OwnerService ownerService = new OwnerService(
                    users, pets, pricing, auth, auditService);
            PetService petService = new PetService(
                    pets, appointments, ownerService, auth, auditService);
            AppointmentService appointmentService = new AppointmentService(
                    appointments, users, ownerService, petService, pricing,
                    auth, auditService);
            UserService userService = new UserService(
                    users, appointments, ownerService, auth, auditService);
            ReportService reportService =
                    new ReportService(
                            appointments, pets, users, pricing, auth);
            DataService dataService =
                    new DataService(List.of(users, pets, appointments));

            ownerService.linkPets();
            appointmentService.loadSpending();
            System.out.println("PetCare data loaded successfully.");

            new ConsoleMenu(auth, ownerService, petService, appointmentService,
                    reportService, auditService, userService,
                    new Scanner(System.in))
                    .start();

            dataService.saveAll();

            System.out.println("\nThank you for using PetCare!");

        } catch (IOException | IllegalArgumentException
                 | PetCareException e) {
            System.out.println("\nApplication error: " + e.getMessage());
        }
    }
}
