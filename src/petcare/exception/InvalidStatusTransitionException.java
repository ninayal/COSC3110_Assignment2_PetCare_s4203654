package petcare.exception;

/**
 * Shows that a status change is not allowed.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class InvalidStatusTransitionException extends PetCareException {

    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
