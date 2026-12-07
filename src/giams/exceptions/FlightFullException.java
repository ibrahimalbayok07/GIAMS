package giams.exceptions;

/** Thrown when trying to book a passenger on a flight that reached its maximum capacity. */
public class FlightFullException extends Exception {

    private static final long serialVersionUID = 1L;

    public FlightFullException(String message) {
        super(message);
    }
}
