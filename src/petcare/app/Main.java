package petcare.app;

import petcare.exception.PetCareException;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.persistence.AppointmentFileHandler;
import petcare.persistence.PetFileHandler;
import petcare.persistence.UserFileHandler;
import petcare.repository.AppointmentRepository;
import petcare.repository.PetRepository;
import petcare.repository.UserRepository;
import petcare.service.AppointmentService;
import petcare.service.OwnerService;
import petcare.service.PetService;
import petcare.service.PricingService;
import petcare.service.ReportService;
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

            OwnerService ownerService = new OwnerService(users, pets, pricing);
            PetService petService =
                    new PetService(pets, appointments, ownerService);
            AppointmentService appointmentService = new AppointmentService(
                    appointments, users, ownerService, petService, pricing);
            ReportService reportService =
                    new ReportService(appointments, pets);

            ownerService.linkPets();
            appointmentService.loadSpending();
            System.out.println("PetCare data loaded successfully.");

            new ConsoleMenu(ownerService, petService, appointmentService,
                    reportService, new Scanner(System.in)).start();

            System.out.println("\nThank you for using PetCare!");

        } catch (IOException | IllegalArgumentException
                 | PetCareException e) {
            System.out.println("\nApplication error: " + e.getMessage());
        }
    }
}
