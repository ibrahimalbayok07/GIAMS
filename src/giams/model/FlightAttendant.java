package giams.model;

/**
 * A flight attendant is an Employee who speaks some languages
 * and has a count of completed trips.
 * Level 2 of the inheritance chain: Person -> Employee -> FlightAttendant.
 */
public class FlightAttendant extends Employee {

    private String languages; // e.g. "Arabic, English"
    private int tripsCount;

    /** Short constructor: new attendant, ID generated, zero trips so far. */
    public FlightAttendant(String name, String nationality, double salary, String shift, String languages) {
        this(generateId(), name, nationality, salary, shift, languages, 0);
    }

    /** Full constructor. */
    public FlightAttendant(String id, String name, String nationality, double salary, String shift,
                           String languages, int tripsCount) {
        super(id, name, nationality, "Flight Attendant", salary, shift);
        this.languages = languages;
        this.tripsCount = tripsCount;
    }

    public String getLanguages() { return languages; }
    public void setLanguages(String languages) { this.languages = languages; }

    public int getTripsCount() { return tripsCount; }
    public void setTripsCount(int tripsCount) { this.tripsCount = tripsCount; }

    /** Called when a flight this attendant works on departs. */
    public void incrementTrips() {
        tripsCount++;
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Languages   : " + languages);
        System.out.println("Trips Done  : " + tripsCount);
    }
}
