package petcare.app;
import petcare.model.Owner;
public class OwnerTest {
    public static void main(String[] args) {
        Owner owner1 = new Owner(
                "o-1234567",
                "John Smith",
                "0912345678"
        );
        System.out.println("Owner ID: " + owner1.getId());
        System.out.println("Name: " + owner1.getFullName());
        System.out.println("Phone: " + owner1.getPhoneNumber());
    }
}
