package petcare.app;
import petcare.model.Pet;
import java.time.LocalDateTime;

public class PetTest {
    public static void main(String[] args) {
        // Test 1: Valid microchip number
        Pet pet1 = new Pet("1234567890", "Milo", "Cat", "o-1234567",  LocalDateTime.now());

        System.out.println("Valid pet created successfully.");

        // Test 2: Invalid microchip number
        try {
            Pet pet2 = new Pet("12345", "Milo", "Cat", "o-1234567",  LocalDateTime.now());

            System.out.println("Test failed: Invalid microchip accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("Test passed: " + e.getMessage());
        }
    }
}
