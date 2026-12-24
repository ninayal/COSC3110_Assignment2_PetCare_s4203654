package petcare.exception;

/**
 * Shows that an appointment date rule is broken.
 *
 * @author Lam Thanh Yen Nhi - s4203654
 */
public class InvalidAppointmentDateException extends PetCareException {

    public InvalidAppointmentDateException(String message) {
        super(message);
    }
}
