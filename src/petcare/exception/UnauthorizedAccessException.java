package petcare.exception;

/**
 * Shows that a user tried an action outside their role.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class UnauthorizedAccessException extends PetCareException {

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
