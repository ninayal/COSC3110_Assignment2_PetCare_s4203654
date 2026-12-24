package petcare.exception;

/**
 * Shows that a login attempt failed.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class AuthenticationException extends PetCareException {

    public AuthenticationException(String message) {
        super(message);
    }
}
