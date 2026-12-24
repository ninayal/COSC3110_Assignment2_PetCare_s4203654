package petcare.exception;

/**
 * Shows that related records block the action.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class EntityConstraintException extends PetCareException {

    public EntityConstraintException(String message) {
        super(message);
    }
}
