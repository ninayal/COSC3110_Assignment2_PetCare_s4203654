package petcare.exception;

/**
 * Base class for the errors in the PetCare system.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public abstract class PetCareException extends RuntimeException {

    protected PetCareException(String message) {
        super(message);
    }
}
