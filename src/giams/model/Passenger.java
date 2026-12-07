package giams.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * A passenger is a Person with a passport (number + expiry date) and a destination.
 * Person -> Passenger.
 */
public class Passenger extends Person {

    private String passportNumber;
    private String passportExpiryDate; // format: yyyy-MM-dd
    private String destination;

    /** Short constructor: ID generated automatically. */
    public Passenger(String name, String nationality, String passportNumber,
                     String passportExpiryDate, String destination) {
        this(generateId(), name, nationality, passportNumber, passportExpiryDate, destination);
    }

    /** Full constructor (used when loading from passengers.txt). */
    public Passenger(String id, String name, String nationality, String passportNumber,
                     String passportExpiryDate, String destination) {
        super(id, name, nationality);
        this.passportNumber = passportNumber;
        this.passportExpiryDate = passportExpiryDate;
        this.destination = destination;
    }

    public String getPassportNumber() { return passportNumber; }
    public void setPassportNumber(String passportNumber) { this.passportNumber = passportNumber; }

    public String getPassportExpiryDate() { return passportExpiryDate; }
    public void setPassportExpiryDate(String passportExpiryDate) { this.passportExpiryDate = passportExpiryDate; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    /** True if the passport has not expired yet. An unreadable date counts as not valid. */
    public boolean isPassportValid() {
        try {
            return LocalDate.parse(passportExpiryDate).isAfter(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Passport No : " + passportNumber);
        System.out.println("Expiry Date : " + passportExpiryDate);
        System.out.println("Destination : " + destination);
    }
}
