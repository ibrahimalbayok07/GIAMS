package giams.model;

import giams.exceptions.DuplicatePassengerException;
import giams.exceptions.FlightFullException;
import giams.exceptions.InvalidFlightStatusException;

import java.util.ArrayList;

/**
 * A flight is NOT a person, so it does not inherit from Person.
 * Instead it is linked to other classes (composition / association):
 *   - one responsible Pilot
 *   - a list of FlightAttendants (at least 2 are required before boarding)
 *   - a list of booked Passengers, plus a waiting list
 */
public class Flight {

    public static final int MIN_ATTENDANTS = 2;

    private String flightNumber;
    private String destination;
    private int maxCapacity;
    private FlightStatus status;

    private Pilot pilot;
    private ArrayList<FlightAttendant> attendants;
    private ArrayList<Passenger> passengers;
    private ArrayList<Passenger> waitingList;

    // static fields belong to the class, not to one flight
    private static int flightNumberCounter = 100;   // used to generate numbers like "GA-101"
    private static int totalFlightsCreated = 0;     // all flights created in the system
    private static int departedTodayCount = 0;      // flights actually executed (departed) today

    /** Basic constructor: only destination and seats; the flight number is generated. */
    public Flight(String destination, int maxCapacity) {
        this(generateFlightNumber(), destination, maxCapacity);
    }

    /** Full constructor: also receives the flight number. Every flight starts as Scheduled. */
    public Flight(String flightNumber, String destination, int maxCapacity) {
        this.flightNumber = flightNumber;
        this.destination = destination;
        this.maxCapacity = maxCapacity;
        this.status = FlightStatus.SCHEDULED;
        this.attendants = new ArrayList<>();
        this.passengers = new ArrayList<>();
        this.waitingList = new ArrayList<>();
        totalFlightsCreated++;
    }

    private static String generateFlightNumber() {
        flightNumberCounter++;
        return "GA-" + flightNumberCounter;
    }

    /**
     * Changes the status only if the order is correct.
     * Extra rule from the scenario: a flight cannot start boarding
     * without a pilot and at least two attendants.
     */
    public void changeStatus(FlightStatus newStatus) throws InvalidFlightStatusException {
        if (!status.canChangeTo(newStatus)) {
            throw new InvalidFlightStatusException("Flight " + flightNumber + ": cannot change status from "
                    + status + " to " + newStatus + ". Allowed order: Scheduled -> Boarding -> Departed "
                    + "(or Cancelled before departure).");
        }
        if (newStatus == FlightStatus.BOARDING && !hasRequiredCrew()) {
            throw new InvalidFlightStatusException("Flight " + flightNumber + " cannot start boarding: it needs a pilot and at least "
                    + MIN_ATTENDANTS + " attendants (pilot: " + (pilot == null ? "none" : pilot.getName())
                    + ", attendants: " + attendants.size() + ").");
        }

        this.status = newStatus;

        if (newStatus == FlightStatus.DEPARTED) {
            departedTodayCount++;
            for (FlightAttendant fa : attendants) {
                fa.incrementTrips(); // each attendant gets one more completed trip
            }
        }
    }

    /**
     * Books a passenger on this flight.
     * Checks, in this order: is booking still open? already booked? any free seat?
     */
    public void addPassenger(Passenger passenger)
            throws FlightFullException, DuplicatePassengerException, InvalidFlightStatusException {

        if (status == FlightStatus.DEPARTED || status == FlightStatus.CANCELLED) {
            throw new InvalidFlightStatusException("Flight " + flightNumber + " is " + status
                    + ", booking is closed.");
        }
        if (isBooked(passenger)) {
            throw new DuplicatePassengerException("Passenger " + passenger.getName() + " (" + passenger.getId()
                    + ") is already booked on flight " + flightNumber + ".");
        }
        if (passengers.size() >= maxCapacity) {
            throw new FlightFullException("Flight " + flightNumber + " is full (" + passengers.size() + "/"
                    + maxCapacity + " seats).");
        }
        passengers.add(passenger);
    }

    /** Same person = same ID or same passport number. */
    public boolean isBooked(Passenger passenger) {
        for (Passenger p : passengers) {
            if (p.getId().equalsIgnoreCase(passenger.getId())
                    || p.getPassportNumber().equalsIgnoreCase(passenger.getPassportNumber())) {
                return true;
            }
        }
        return false;
    }

    /** Adds to the waiting list (if not there already). Returns the position in the list. */
    public int addToWaitingList(Passenger passenger) {
        if (!waitingList.contains(passenger)) {
            waitingList.add(passenger);
        }
        return waitingList.indexOf(passenger) + 1;
    }

    public boolean hasRequiredCrew() {
        return pilot != null && attendants.size() >= MIN_ATTENDANTS;
    }

    public int getFreeSeats() {
        return maxCapacity - passengers.size();
    }

    /** Adds an attendant to the crew (ignored if already in the crew). Returns true if added. */
    public boolean addAttendant(FlightAttendant attendant) {
        if (attendants.contains(attendant)) {
            return false;
        }
        attendants.add(attendant);
        return true;
    }

    public void displayFlightInfo() {
        System.out.println("Flight      : " + flightNumber + "  ->  " + destination);
        System.out.println("Status      : " + status);
        System.out.println("Pilot       : " + (pilot != null ? pilot.getName() : "Not assigned"));
        System.out.println("Attendants  : " + attendants.size());
        System.out.println("Passengers  : " + passengers.size() + "/" + maxCapacity
                + (waitingList.isEmpty() ? "" : "   (waiting list: " + waitingList.size() + ")"));
    }

    // ---------- getters & setters ----------

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }

    /** No setStatus(): the status may only change through changeStatus(), which checks the order. */
    public FlightStatus getStatus() { return status; }

    public Pilot getPilot() { return pilot; }
    public void setPilot(Pilot pilot) { this.pilot = pilot; }

    public ArrayList<FlightAttendant> getAttendants() { return attendants; }
    public ArrayList<Passenger> getPassengers() { return passengers; }
    public ArrayList<Passenger> getWaitingList() { return waitingList; }

    public static int getTotalFlightsCreated() { return totalFlightsCreated; }
    public static int getDepartedTodayCount() { return departedTodayCount; }

    @Override
    public String toString() {
        return flightNumber + " -> " + destination + " [" + status + "]";
    }
}
