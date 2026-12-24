package petcare.exception;

/**
 * Shows that the information entered is not in the correct format.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class InvalidInputException extends PetCareException {

    public InvalidInputException(String message) {
        super(message);
    }
}
