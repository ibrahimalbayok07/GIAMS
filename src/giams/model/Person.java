package giams.model;

/**
 * Superclass for everyone inside the airport.
 * Holds ONLY the fields shared by all people (id, name, nationality),
 * so no subclass repeats them.
 */
public class Person {

    private String id;
    private String name;
    private String nationality;

    // static counter: shared by all objects, used to generate a unique ID for each new person
    private static int idCounter = 1000;

    /** Short constructor: generates the ID automatically, then delegates to the full one. */
    public Person(String name, String nationality) {
        this(generateId(), name, nationality);
    }

    /** Full constructor: used when the ID is already known (e.g. loaded from passengers.txt). */
    public Person(String id, String name, String nationality) {
        this.id = id;
        this.name = name;
        this.nationality = nationality;
    }

    /** Returns the next ID, e.g. "PER-1001". */
    protected static String generateId() {
        idCounter++;
        return "PER-" + idCounter;
    }

    /**
     * When people are loaded from a file with IDs like "PER-1005",
     * move the counter forward so new IDs never repeat an old one.
     */
    public static void syncIdCounter(String existingId) {
        if (existingId != null && existingId.startsWith("PER-")) {
            try {
                int number = Integer.parseInt(existingId.substring(4));
                if (number > idCounter) {
                    idCounter = number;
                }
            } catch (NumberFormatException e) {
                // Not a generated ID (custom format) -> it can't clash with generated ones, keep counter as is.
            }
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    /** Prints the common information. Every subclass overrides this and adds its own lines. */
    public void displayInfo() {
        System.out.println("ID          : " + id);
        System.out.println("Name        : " + name);
        System.out.println("Nationality : " + nationality);
    }

    /** Short text used in GUI lists and combo boxes. */
    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
