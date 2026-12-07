package giams.model;

/**
 * The states a flight goes through:
 *   Scheduled -> Boarding -> Departed
 *   Scheduled or Boarding -> Cancelled
 * Departed and Cancelled are final states.
 */
public enum FlightStatus {
    SCHEDULED("Scheduled"),
    BOARDING("Boarding"),
    DEPARTED("Departed"),
    CANCELLED("Cancelled");

    private final String label;

    FlightStatus(String label) {
        this.label = label;
    }

    /** Checks whether moving from this status to the next one follows the correct order. */
    public boolean canChangeTo(FlightStatus next) {
        switch (this) {
            case SCHEDULED:
                return next == BOARDING || next == CANCELLED;
            case BOARDING:
                return next == DEPARTED || next == CANCELLED;
            default:
                return false; // DEPARTED and CANCELLED cannot change any more
        }
    }

    /** Converts text like "boarding" into BOARDING. Returns null if the text is not a status. */
    public static FlightStatus fromText(String text) {
        for (FlightStatus s : values()) {
            if (s.label.equalsIgnoreCase(text.trim()) || s.name().equalsIgnoreCase(text.trim())) {
                return s;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
