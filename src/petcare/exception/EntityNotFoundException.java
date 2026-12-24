package petcare.exception;

/**
 * Shows that a record does not exist or is inactive.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class EntityNotFoundException extends PetCareException {

    public EntityNotFoundException(String message) {
        super(message);
    }
}
