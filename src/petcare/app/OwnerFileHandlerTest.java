package petcare.app;
import petcare.model.Owner;
import petcare.persistence.OwnerFileHandler;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Tests owner file operations.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class OwnerFileHandlerTest {
    public static void main(String[] args) {
        OwnerFileHandler handler = new OwnerFileHandler();

        try {
            // Test loading owners
            System.out.println("===== LOAD OWNERS =====");
            ArrayList<Owner> owners = handler.loadOwners();

            System.out.println("Total owners: " + owners.size());

            for (Owner owner : owners) {
                System.out.println(
                        owner.getId() + " | "
                                + owner.getFullName() + " | "
                                + owner.getPhoneNumber()
                );
            }

            // Test saving owners
            System.out.println("\n===== SAVE OWNERS =====");
            handler.saveOwners(owners);
            System.out.println("Owners saved successfully.");

            // Test loading saved data again
            System.out.println("\n===== VERIFY SAVED DATA =====");
            ArrayList<Owner> savedOwners = handler.loadOwners();

            if (savedOwners.size() == owners.size()) {
                System.out.println("PASSED: Owner data saved correctly.");
            } else {
                System.out.println("FAILED: Owner data count does not match.");
            }

            System.out.println("Total saved owners: " + savedOwners.size());

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}
