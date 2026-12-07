package giams.exceptions;

/** Thrown when trying to book a passenger who is already booked on the same flight. */
public class DuplicatePassengerException extends Exception {

    private static final long serialVersionUID = 1L;

    public DuplicatePassengerException(String message) {
        super(message);
    }
}
