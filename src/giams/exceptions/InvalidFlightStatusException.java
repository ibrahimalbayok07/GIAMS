package giams.exceptions;

/**
 * Thrown when a flight status change breaks the allowed order
 * (e.g. Cancelled -> Boarding), or when the flight is not ready for the change.
 */
public class InvalidFlightStatusException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidFlightStatusException(String message) {
        super(message);
    }
}
