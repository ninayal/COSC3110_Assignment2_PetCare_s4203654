package petcare.app;
import petcare.manager.ClinicManager;
import petcare.model.Owner;
import petcare.model.Pet;
import petcare.model.Appointment;
import java.time.LocalDateTime;
import java.util.ArrayList;
/**
 * Tests all major operations in ClinicManager.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class ClinicManagerTest {

    public static void main(String[] args) {

        ClinicManager manager = new ClinicManager();

        LocalDateTime bookingDate =
                LocalDateTime.of(2026, 11, 27, 9, 0);

        LocalDateTime referenceDate =
                LocalDateTime.of(2026, 11, 27, 12, 0);

        // =================================
        // TEST 1: OWNER MANAGEMENT
        // =================================

        System.out.println("\n===== OWNER MANAGEMENT =====");

        Owner owner = new Owner(
                "o-1234567",
                "Nina",
                "0123456789"
        );

        manager.addOwner(owner);

        assertTrue(
                manager.findOwnerById("o-1234567") != null,
                "Add and find owner"
        );

        expectException(
                () -> manager.addOwner(
                        new Owner("o-1234567", "Another Owner", "0987654321")
                ),
                "Owner ID already exists."
        );

        manager.updateOwner(
                "o-1234567",
                "Nina Updated",
                "0987654321"
        );

        assertTrue(
                manager.findOwnerById("o-1234567")
                        .getFullName().equals("Nina Updated"),
                "Update owner name"
        );

        expectException(
                () -> manager.updateOwner(
                        "o-1234567",
                        "Invalid Update",
                        "123"
                ),
                "Phone number must contain exactly 10 digits."
        );

        assertTrue(
                manager.findOwnerById("o-1234567")
                        .getFullName().equals("Nina Updated"),
                "Invalid owner update does not change existing data"
        );

        // =================================
        // TEST 2: PET MANAGEMENT
        // =================================

        System.out.println("\n===== PET MANAGEMENT =====");

        Pet mainPet = new Pet(
                "1234567890",
                "Milo",
                "Cat",
                "o-1234567",
                LocalDateTime.of(2026, 12, 31, 23, 59)
        );

        manager.addPet(mainPet);

        assertTrue(
                manager.findPetByMicrochip("1234567890") != null,
                "Add and find pet"
        );

        expectException(
                () -> manager.addPet(
                        new Pet(
                                "1234567890",
                                "Duplicate",
                                "Dog",
                                "o-1234567",
                                LocalDateTime.of(2026, 12, 31, 23, 59)
                        )
                ),
                "Microchip number already exists."
        );

        expectException(
                () -> manager.addPet(
                        new Pet(
                                "1111111111",
                                "Unknown Owner Pet",
                                "Dog",
                                "o-7654321",
                                LocalDateTime.of(2026, 12, 31, 23, 59)
                        )
                ),
                "Owner does not exist."
        );

        // =================================
        // TEST 3: WELLNESS PLAN ALERTS
        // =================================

        System.out.println("\n===== WELLNESS PLAN ALERTS =====");

        Pet soonPet = new Pet(
                "1234567891",
                "Buddy",
                "Dog",
                "o-1234567",
                LocalDateTime.of(2026, 11, 28, 12, 0)
        );

        Pet laterPet = new Pet(
                "1234567892",
                "Luna",
                "Cat",
                "o-1234567",
                LocalDateTime.of(2026, 12, 10, 12, 0)
        );

        Pet lastDayPet = new Pet(
                "1234567893",
                "Coco",
                "Rabbit",
                "o-1234567",
                LocalDateTime.of(2026, 12, 27, 12, 0)
        );

        Pet expiredPet = new Pet(
                "1234567894",
                "Max",
                "Dog",
                "o-1234567",
                LocalDateTime.of(2026, 11, 26, 12, 0)
        );

        Pet futurePet = new Pet(
                "1234567895",
                "Rocky",
                "Dog",
                "o-1234567",
                LocalDateTime.of(2026, 12, 28, 12, 0)
        );

        manager.addPet(soonPet);
        manager.addPet(laterPet);
        manager.addPet(lastDayPet);
        manager.addPet(expiredPet);
        manager.addPet(futurePet);

        ArrayList<Pet> expiringPets =
                manager.getPetsExpiringWithin30Days(referenceDate);

        assertTrue(
                expiringPets.size() == 3,
                "Find pets expiring within 30 days"
        );

        assertTrue(
                expiringPets.get(0).getMicrochipNumber()
                        .equals("1234567891"),
                "Sort upcoming expiry dates"
        );

        assertTrue(
                expiringPets.get(2).getMicrochipNumber()
                        .equals("1234567893"),
                "Include pet expiring exactly in 30 days"
        );

        ArrayList<Pet> expiredPets =
                manager.getExpiredPets(referenceDate);

        assertTrue(
                expiredPets.size() == 1,
                "Find expired wellness plans"
        );

        assertTrue(
                expiredPets.get(0).getMicrochipNumber()
                        .equals("1234567894"),
                "Identify expired pet correctly"
        );

        // =================================
        // TEST 4: APPOINTMENT MANAGEMENT
        // =================================

        System.out.println("\n===== APPOINTMENT MANAGEMENT =====");

        Appointment routineEarly = new Appointment(
                "a-0000000001",
                bookingDate,
                "o-1234567",
                "1234567890",
                LocalDateTime.of(2026, 11, 27, 10, 0),
                "Routine",
                200000
        );

        Appointment routineLater = new Appointment(
                "a-0000000002",
                bookingDate,
                "o-1234567",
                "1234567890",
                LocalDateTime.of(2026, 11, 28, 8, 0),
                "Routine",
                200000
        );

        Appointment urgentEarly = new Appointment(
                "a-0000000003",
                bookingDate,
                "o-1234567",
                "1234567890",
                LocalDateTime.of(2026, 11, 27, 16, 0),
                "Urgent",
                200000
        );

        Appointment urgentLater = new Appointment(
                "a-0000000004",
                bookingDate,
                "o-1234567",
                "1234567890",
                LocalDateTime.of(2026, 11, 28, 10, 0),
                "Urgent",
                200000
        );

        Appointment emergency = new Appointment(
                "a-0000000005",
                bookingDate,
                "o-1234567",
                "1234567890",
                LocalDateTime.of(2026, 11, 27, 14, 0),
                "Emergency",
                200000
        );

        Appointment priorityTest = new Appointment(
                "a-0000000006",
                bookingDate,
                "o-1234567",
                "1234567890",
                LocalDateTime.of(2026, 11, 28, 12, 0),
                "Routine",
                200000
        );

        manager.addAppointment(routineEarly);
        manager.addAppointment(routineLater);
        manager.addAppointment(urgentEarly);
        manager.addAppointment(urgentLater);
        manager.addAppointment(emergency);
        manager.addAppointment(priorityTest);

        assertTrue(
                manager.findAppointmentById("a-0000000001") != null,
                "Add and find appointment"
        );

        expectException(
                () -> manager.addAppointment(routineEarly),
                "Appointment ID already exists."
        );

        // =================================
        // TEST 5: UPDATE APPOINTMENT STATUS
        // =================================

        System.out.println("\n===== APPOINTMENT STATUS =====");

        manager.updateAppointmentStatus(
                "a-0000000002",
                "InTreatment"
        );

        assertTrue(
                routineLater.getStatus().equals("InTreatment"),
                "Scheduled to InTreatment"
        );

        manager.updateAppointmentStatus(
                "a-0000000002",
                "Discharged"
        );

        assertTrue(
                routineLater.getStatus().equals("Discharged"),
                "InTreatment to Discharged"
        );

        expectException(
                () -> manager.updateAppointmentStatus(
                        "a-0000000001",
                        "Discharged"
                ),
                "Invalid appointment status update."
        );

        // =================================
        // TEST 6: UPGRADE APPOINTMENT PRIORITY
        // =================================

        System.out.println("\n===== PRIORITY MANAGEMENT =====");

        manager.upgradeAppointmentPriority(
                "a-0000000006",
                "Urgent"
        );

        assertTrue(
                priorityTest.getPriority().equals("Urgent"),
                "Upgrade Routine to Urgent"
        );

        assertTrue(
                priorityTest.getFee() == 250000,
                "Recalculate urgent fee"
        );

        expectException(
                () -> manager.upgradeAppointmentPriority(
                        "a-0000000006",
                        "Routine"
                ),
                "Priority can only be upgraded."
        );

        expectException(
                () -> manager.upgradeAppointmentPriority(
                        "a-0000000006",
                        "Emergency"
                ),
                "Emergency appointments must be on the booking date."
        );

        assertTrue(
                priorityTest.getPriority().equals("Urgent")
                        && priorityTest.getFee() == 250000,
                "Rejected upgrade leaves priority and fee unchanged"
        );

        manager.updateAppointmentStatus(
                "a-0000000006",
                "InTreatment"
        );

        manager.updateAppointmentStatus(
                "a-0000000006",
                "Discharged"
        );

        // =================================
        // TEST 7: TRIAGE QUEUE
        // =================================

        System.out.println("\n===== TRIAGE QUEUE =====");

        ArrayList<Appointment> queue =
                manager.getTriageQueue();

        assertTrue(
                queue.size() == 4,
                "Exclude discharged appointments"
        );

        assertTrue(
                queue.get(0).getId().equals("a-0000000005"),
                "Emergency appointments appear first"
        );

        assertTrue(
                queue.get(1).getId().equals("a-0000000003"),
                "Urgent appointments sorted by date"
        );

        assertTrue(
                queue.get(2).getId().equals("a-0000000004"),
                "Later urgent appointment appears next"
        );

        assertTrue(
                queue.get(3).getId().equals("a-0000000001"),
                "Routine appointments appear last"
        );

        // =================================
        // TEST 8: UPDATE PET
        // =================================

        System.out.println("\n===== PET UPDATE =====");

        manager.updatePet(
                "1234567890",
                "Milo Updated",
                "Cat",
                LocalDateTime.of(2026, 12, 31, 23, 59)
        );

        assertTrue(
                mainPet.getName().equals("Milo Updated"),
                "Update pet name"
        );

        expectException(
                () -> manager.updatePet(
                        "1234567890",
                        "Invalid Milo",
                        "Cat",
                        LocalDateTime.of(2026, 11, 27, 15, 0)
                ),
                "Expiry date cannot be before an existing appointment."
        );

        assertTrue(
                mainPet.getName().equals("Milo Updated"),
                "Rejected pet update preserves existing information"
        );

        // =================================
        // TEST 9: DELETE PET AND OWNER
        // =================================

        System.out.println("\n===== DELETE OPERATIONS =====");

        Owner secondOwner = new Owner(
                "o-7654321",
                "David",
                "0111111111"
        );

        manager.addOwner(secondOwner);

        Pet secondPet = new Pet(
                "2222222222",
                "Charlie",
                "Dog",
                "o-7654321",
                LocalDateTime.of(2026, 12, 31, 23, 59)
        );

        manager.addPet(secondPet);

        Appointment secondAppointment = new Appointment(
                "a-0000000007",
                bookingDate,
                "o-7654321",
                "2222222222",
                LocalDateTime.of(2026, 11, 27, 11, 0),
                "Routine",
                200000
        );

        manager.addAppointment(secondAppointment);

        expectException(
                () -> manager.addAppointment(
                        new Appointment(
                                "a-0000000008",
                                bookingDate,
                                "o-1234567",
                                "2222222222",
                                LocalDateTime.of(2026, 11, 27, 11, 0),
                                "Routine",
                                200000
                        )
                ),
                "Pet does not belong to this owner."
        );

        expectException(
                () -> manager.deletePet("2222222222"),
                "Cannot delete pet with active appointments."
        );

        expectException(
                () -> manager.deleteOwner("o-7654321"),
                "Cannot delete owner with registered pets."
        );

        // Complete the appointment before deleting the pet
        manager.updateAppointmentStatus(
                "a-0000000007",
                "InTreatment"
        );

        manager.updateAppointmentStatus(
                "a-0000000007",
                "Discharged"
        );

        expectException(
                () -> manager.deleteAppointment("a-0000000007"),
                "Discharged appointments must be kept in the system."
        );

        assertTrue(
                manager.findAppointmentById("a-0000000007") != null,
                "Keep discharged appointment records"
        );

        manager.deletePet("2222222222");

        assertTrue(
                manager.findPetByMicrochip("2222222222") == null,
                "Delete pet without active appointments"
        );

        manager.deleteOwner("o-7654321");

        assertTrue(
                manager.findOwnerById("o-7654321") == null,
                "Delete owner without registered pets"
        );

        // =================================
        // TEST 10: DELETE ACTIVE APPOINTMENT
        // =================================

        System.out.println("\n===== APPOINTMENT DELETION =====");

        Appointment removableAppointment = new Appointment(
                "a-0000000009",
                bookingDate,
                "o-1234567",
                "1234567890",
                LocalDateTime.of(2026, 11, 27, 18, 0),
                "Routine",
                200000
        );

        manager.addAppointment(removableAppointment);

        manager.deleteAppointment("a-0000000009");

        assertTrue(
                manager.findAppointmentById("a-0000000009") == null,
                "Delete active appointment"
        );

        // =================================
        // TEST 11: GET ALL RECORDS
        // =================================

        System.out.println("\n===== GET ALL RECORDS =====");

        ArrayList<Owner> ownerList = manager.getAllOwners();
        ArrayList<Pet> petList = manager.getAllPets();
        ArrayList<Appointment> appointmentList =
                manager.getAllAppointments();

        assertTrue(
                ownerList.size() == 1,
                "Get all owners"
        );

        assertTrue(
                petList.size() == 6,
                "Get all pets"
        );

        assertTrue(
                appointmentList.size() == 7,
                "Get all appointments including discharged records"
        );

        // Test that returned lists cannot modify manager collections
        ownerList.clear();
        petList.clear();
        appointmentList.clear();

        assertTrue(
                manager.getAllOwners().size() == 1,
                "Owner list is protected from external modification"
        );

        assertTrue(
                manager.getAllPets().size() == 6,
                "Pet list is protected from external modification"
        );

        assertTrue(
                manager.getAllAppointments().size() == 7,
                "Appointment list is protected from external modification"
        );

        // =================================
        // FINAL RESULT
        // =================================

        System.out.println("\n==================================");
        System.out.println("ALL CLINIC MANAGER TESTS COMPLETED");
        System.out.println("==================================");
    }

    // Check whether a condition is true
    private static void assertTrue(
            boolean condition,
            String message) {

        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }

        System.out.println("PASSED: " + message);
    }

    // Check whether an expected exception is thrown
    private static void expectException(
            Runnable action,
            String expectedMessage) {

        try {
            action.run();

            throw new AssertionError(
                    "FAILED: Expected exception: " + expectedMessage
            );

        } catch (IllegalArgumentException e) {

            if (!e.getMessage().equals(expectedMessage)) {
                throw new AssertionError(
                        "FAILED: Expected: " + expectedMessage
                                + " but received: " + e.getMessage()
                );
            }

            System.out.println("PASSED: " + expectedMessage);
        }
    }
}
