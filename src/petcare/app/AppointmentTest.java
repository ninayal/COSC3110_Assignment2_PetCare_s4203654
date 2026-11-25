package petcare.app;
import petcare.model.Appointment;
import java.time.LocalDateTime;
/**
 * Tests the Appointment class, including validation,
 * fee calculation, priority upgrades, status changes
 * and document validation.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AppointmentTest {
    public static void main(String[] args) {
        // Test data
        LocalDateTime bookingDate =
                LocalDateTime.of(2026, 11, 25, 9, 0);
        LocalDateTime appointmentDate =
                LocalDateTime.of(2026, 11, 26, 10, 0);
        LocalDateTime sameDayAppointment =
                LocalDateTime.of(2026, 11, 25, 14, 0);
        String ownerId = "o-1234567";
        String microchipNumber = "1234567890";
        // ==========================================
        // TEST 1: Create a valid appointment
        // ==========================================
        System.out.println("TEST 1: Valid appointment");
        Appointment appointment1 = new Appointment(
                "a-1234567890",
                bookingDate,
                ownerId,
                microchipNumber,
                appointmentDate,
                "Routine",
                200000
        );
        System.out.println("Appointment created successfully.");
        System.out.println("Priority: " + appointment1.getPriority());
        System.out.println("Fee: " + appointment1.getFee());
        System.out.println("Status: " + appointment1.getStatus());


        // ==========================================
        // TEST 2: Invalid appointment ID
        // ==========================================
        System.out.println("\nTEST 2: Invalid appointment ID");
        try {
            new Appointment(
                    "invalid-id",
                    bookingDate,
                    ownerId,
                    microchipNumber,
                    appointmentDate,
                    "Routine",
                    200000
            );

            System.out.println("FAILED: Invalid ID was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }


        // ==========================================
        // TEST 3: Invalid microchip number
        // ==========================================

        System.out.println("\nTEST 3: Invalid microchip number");

        try {
            new Appointment(
                    "a-1234567891",
                    bookingDate,
                    ownerId,
                    "12345",
                    appointmentDate,
                    "Routine",
                    200000
            );

            System.out.println("FAILED: Invalid microchip was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }


        // ==========================================
        // TEST 4: Invalid priority
        // ==========================================

        System.out.println("\nTEST 4: Invalid priority");

        try {
            new Appointment(
                    "a-1234567892",
                    bookingDate,
                    ownerId,
                    microchipNumber,
                    appointmentDate,
                    "urgent",
                    200000
            );

            System.out.println("FAILED: Invalid priority was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }


        // ==========================================
        // TEST 5: Invalid base fee
        // ==========================================

        System.out.println("\nTEST 5: Invalid base fee");

        try {
            new Appointment(
                    "a-1234567893",
                    bookingDate,
                    ownerId,
                    microchipNumber,
                    appointmentDate,
                    "Routine",
                    -100
            );

            System.out.println("FAILED: Invalid fee was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }


        // ==========================================
        // TEST 6: Appointment before booking date
        // ==========================================

        System.out.println("\nTEST 6: Invalid appointment date");

        try {
            new Appointment(
                    "a-1234567894",
                    bookingDate,
                    ownerId,
                    microchipNumber,
                    bookingDate.minusDays(1),
                    "Routine",
                    200000
            );

            System.out.println("FAILED: Invalid date was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }


        // ==========================================
        // TEST 7: Emergency appointment on another day
        // ==========================================

        System.out.println("\nTEST 7: Emergency appointment date");

        try {
            new Appointment(
                    "a-1234567895",
                    bookingDate,
                    ownerId,
                    microchipNumber,
                    appointmentDate,
                    "Emergency",
                    200000
            );

            System.out.println("FAILED: Invalid emergency date was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }


        // ==========================================
        // TEST 8: Urgent fee calculation
        // ==========================================

        System.out.println("\nTEST 8: Urgent fee calculation");

        Appointment urgentAppointment = new Appointment(
                "a-1234567896",
                bookingDate,
                ownerId,
                microchipNumber,
                appointmentDate,
                "Urgent",
                200000
        );

        if (Math.abs(urgentAppointment.getFee() - 250000) < 0.01) {
            System.out.println("PASSED: Urgent fee = 250000");
        } else {
            System.out.println("FAILED: Incorrect urgent fee.");
        }


        // ==========================================
        // TEST 9: Emergency fee calculation
        // ==========================================

        System.out.println("\nTEST 9: Emergency fee calculation");

        Appointment emergencyAppointment = new Appointment(
                "a-1234567897",
                bookingDate,
                ownerId,
                microchipNumber,
                sameDayAppointment,
                "Emergency",
                200000
        );

        if (Math.abs(emergencyAppointment.getFee() - 300000) < 0.01) {
            System.out.println("PASSED: Emergency fee = 300000");
        } else {
            System.out.println("FAILED: Incorrect emergency fee.");
        }


        // ==========================================
        // TEST 10: Upgrade appointment priority
        // ==========================================

        System.out.println("\nTEST 10: Priority upgrade");

        Appointment upgradeAppointment = new Appointment(
                "a-1234567898",
                bookingDate,
                ownerId,
                microchipNumber,
                sameDayAppointment,
                "Routine",
                200000
        );

        upgradeAppointment.upgradePriority("Urgent");

        System.out.println("Priority: " + upgradeAppointment.getPriority());
        System.out.println("Updated fee: " + upgradeAppointment.getFee());

        upgradeAppointment.upgradePriority("Emergency");

        System.out.println("Priority: " + upgradeAppointment.getPriority());
        System.out.println("Updated fee: " + upgradeAppointment.getFee());

        if (Math.abs(upgradeAppointment.getFee() - 300000) < 0.01) {
            System.out.println("PASSED: Fee recalculated correctly.");
        } else {
            System.out.println("FAILED: Incorrect upgraded fee.");
        }


        // ==========================================
        // TEST 11: Reject priority downgrade
        // ==========================================

        System.out.println("\nTEST 11: Priority downgrade");

        try {
            emergencyAppointment.upgradePriority("Urgent");

            System.out.println("FAILED: Priority downgrade was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }


        // ==========================================
        // TEST 12: Valid status transitions
        // ==========================================

        System.out.println("\nTEST 12: Valid status transitions");

        Appointment statusAppointment = new Appointment(
                "a-1234567899",
                bookingDate,
                ownerId,
                microchipNumber,
                appointmentDate,
                "Routine",
                200000
        );

        statusAppointment.updateStatus("InTreatment");

        System.out.println("Status: " + statusAppointment.getStatus());

        statusAppointment.updateStatus("Discharged");

        System.out.println("Status: " + statusAppointment.getStatus());

        System.out.println("PASSED: Status transitions completed.");


        // ==========================================
        // TEST 13: Reject invalid status transition
        // ==========================================

        System.out.println("\nTEST 13: Invalid status transition");

        try {
            statusAppointment.updateStatus("Scheduled");

            System.out.println("FAILED: Backward transition was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }


        // ==========================================
        // TEST 14: Add a valid PDF document
        // ==========================================

        System.out.println("\nTEST 14: Valid PDF document");

        upgradeAppointment.addDocument(
                "a-1234567898_1234567890_BloodTest.pdf"
        );

        System.out.println("Documents: " + upgradeAppointment.getDocuments());
        System.out.println("Document count: " + upgradeAppointment.getDocuments().size());


        // ==========================================
        // TEST 15: Reject an invalid document
        // ==========================================

        System.out.println("\nTEST 15: Invalid document");
        try {
            upgradeAppointment.addDocument(
                    "BloodTest.txt"
            );

            System.out.println("FAILED: Invalid document was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }
    }
}
