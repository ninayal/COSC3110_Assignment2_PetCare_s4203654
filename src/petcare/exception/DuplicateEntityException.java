package petcare.exception;

/**
 * Shows that an ID, microchip number or username already exists.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class DuplicateEntityException extends PetCareException {

    public DuplicateEntityException(String message) {
        super(message);
    }
}
