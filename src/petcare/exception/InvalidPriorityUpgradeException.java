package petcare.exception;

/**
 * Shows that a priority change is not allowed.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class InvalidPriorityUpgradeException extends PetCareException {

    public InvalidPriorityUpgradeException(String message) {
        super(message);
    }
}
