package giams.system;

import giams.exceptions.DuplicatePassengerException;
import giams.exceptions.FlightFullException;
import giams.exceptions.InvalidFlightStatusException;
import giams.model.Employee;
import giams.model.Flight;
import giams.model.FlightAttendant;
import giams.model.FlightStatus;
import giams.model.Passenger;
import giams.model.Person;
import giams.model.Pilot;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * The "brain" of the airport: keeps all flights and people and contains the business logic.
 * Both the console menu and the GUI call these same methods, so no logic is duplicated.
 */
public class AirportSystem {

    public static final String PASSENGERS_FILE = "passengers.txt";
    public static final String FLIGHTS_LOG_FILE = "flights_log.txt";
    private static final String SEPARATOR = "|";

    private ArrayList<Flight> flights;
    private ArrayList<Person> people;        // holds Passengers, Pilots and FlightAttendants together
    private ArrayList<String> activityLog;   // problems and important events, shown in the daily report

    public AirportSystem() {
        this.flights = new ArrayList<>();
        this.people = new ArrayList<>();
        this.activityLog = new ArrayList<>();
        loadPassengersFromFile(); // R5: read previously registered passengers at start-up
    }

    // =====================================================================
    //  File I/O
    // =====================================================================

    /**
     * Reads passengers.txt. Each line: id|name|nationality|passport|expiry|destination
     * Lines starting with # are comments.
     */
    public void loadPassengersFromFile() {
        File file = new File(PASSENGERS_FILE);
        int loaded = 0;
        int skipped = 0;

        try (Scanner scanner = new Scanner(file, "UTF-8")) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] data = line.split("\\|");
                if (data.length < 5) {
                    skipped++; // broken line: skip it instead of crashing the whole load
                    continue;
                }
                String destination = data.length >= 6 ? data[5].trim() : "Unknown";
                Passenger p = new Passenger(data[0].trim(), data[1].trim(), data[2].trim(),
                        data[3].trim(), data[4].trim(), destination);
                if (findPersonById(p.getId()) == null) {
                    people.add(p);
                    Person.syncIdCounter(p.getId());
                    loaded++;
                }
            }
            log("Loaded " + loaded + " passenger(s) from " + PASSENGERS_FILE
                    + (skipped > 0 ? " (" + skipped + " broken line(s) skipped)" : ""));
        } catch (FileNotFoundException e) {
            // First run: the file does not exist yet -> create an empty one so the next save/load works.
            createEmptyPassengersFile(file);
        }
    }

    private void createEmptyPassengersFile(File file) {
        try {
            if (file.createNewFile()) {
                try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
                    writer.println("# id|name|nationality|passport|expiry(yyyy-MM-dd)|destination");
                }
                log(PASSENGERS_FILE + " was not found, a new empty file was created.");
            }
        } catch (IOException e) {
            log("Could not create " + PASSENGERS_FILE + " (" + e.getMessage() + "). Starting with no saved passengers.");
        }
    }

    /** Saves every Passenger back to passengers.txt so they are loaded again next time. */
    public boolean savePassengersToFile() {
        try (PrintWriter writer = new PrintWriter(PASSENGERS_FILE, "UTF-8")) {
            writer.println("# id|name|nationality|passport|expiry(yyyy-MM-dd)|destination");
            for (Person p : people) {
                if (p instanceof Passenger) {
                    Passenger ps = (Passenger) p;
                    writer.println(ps.getId() + SEPARATOR + ps.getName() + SEPARATOR + ps.getNationality()
                            + SEPARATOR + ps.getPassportNumber() + SEPARATOR + ps.getPassportExpiryDate()
                            + SEPARATOR + ps.getDestination());
                }
            }
            return true;
        } catch (FileNotFoundException e) {
            log("Could not write " + PASSENGERS_FILE + ": " + e.getMessage());
        } catch (UnsupportedEncodingException e) {
            log("UTF-8 is not supported on this machine: " + e.getMessage());
        }
        return false;
    }

    /**
     * Writes flights_log.txt: one flight per line with its status and number of passengers.
     * If the file can't be written (e.g. it is open/locked), a backup file in the user's home folder is tried.
     */
    public String saveFlightsLog() {
        String[] targets = {FLIGHTS_LOG_FILE,
                System.getProperty("user.home") + File.separator + "giams_" + FLIGHTS_LOG_FILE};

        for (String target : targets) {
            try {
                writeFlightsLog(target);
                return target;
            } catch (FileNotFoundException e) {
                log("Could not write " + target + " (" + e.getMessage() + "), trying the next location...");
            } catch (IOException e) {
                log("Error while writing " + target + ": " + e.getMessage());
            }
        }
        return null; // both locations failed
    }

    private void writeFlightsLog(String fileName) throws IOException {
        try (PrintWriter writer = new PrintWriter(fileName, "UTF-8")) {
            writer.println("# GIAMS flights log - " + LocalDate.now());
            writer.println("# flight|destination|status|passengers/capacity|pilot|attendants|waiting");
            for (Flight f : flights) {
                writer.println(f.getFlightNumber() + SEPARATOR + f.getDestination() + SEPARATOR + f.getStatus()
                        + SEPARATOR + f.getPassengers().size() + "/" + f.getMaxCapacity()
                        + SEPARATOR + (f.getPilot() == null ? "-" : f.getPilot().getName())
                        + SEPARATOR + f.getAttendants().size()
                        + SEPARATOR + f.getWaitingList().size());
            }
        }
    }

    /** Called when the program closes (console exit or GUI window close). */
    public String shutdown() {
        boolean passengersSaved = savePassengersToFile();
        String logFile = saveFlightsLog();
        return (passengersSaved ? "Passengers saved to " + PASSENGERS_FILE : "Passengers could NOT be saved")
                + "\n" + (logFile != null ? "Flights log saved to " + logFile : "Flights log could NOT be saved");
    }

    // =====================================================================
    //  Adding and finding
    // =====================================================================

    public boolean addFlight(Flight flight) {
        if (findFlight(flight.getFlightNumber()) != null) {
            return false; // flight numbers must be unique
        }
        flights.add(flight);
        log("Flight " + flight.getFlightNumber() + " to " + flight.getDestination() + " added");
        return true;
    }

    public boolean addPerson(Person person) {
        if (findPersonById(person.getId()) != null) {
            return false; // IDs must be unique
        }
        people.add(person);
        return true;
    }

    public Flight findFlight(String flightNumber) {
        for (Flight f : flights) {
            if (f.getFlightNumber().equalsIgnoreCase(flightNumber.trim())) {
                return f;
            }
        }
        return null;
    }

    public Person findPersonById(String id) {
        for (Person p : people) {
            if (p.getId().equalsIgnoreCase(id.trim())) {
                return p;
            }
        }
        return null;
    }

    // =====================================================================
    //  Crew assignment
    // =====================================================================

    public String assignPilot(String flightNumber, String pilotId) {
        Flight flight = findFlight(flightNumber);
        Person person = findPersonById(pilotId);
        if (flight == null) return "Flight " + flightNumber + " not found.";
        if (!(person instanceof Pilot)) return "No pilot with ID " + pilotId + ".";

        flight.setPilot((Pilot) person);
        return person.getName() + " is now the pilot of flight " + flight.getFlightNumber() + ".";
    }

    public String assignAttendant(String flightNumber, String attendantId) {
        Flight flight = findFlight(flightNumber);
        Person person = findPersonById(attendantId);
        if (flight == null) return "Flight " + flightNumber + " not found.";
        if (!(person instanceof FlightAttendant)) return "No flight attendant with ID " + attendantId + ".";

        if (!flight.addAttendant((FlightAttendant) person)) {
            return person.getName() + " is already in the crew of " + flight.getFlightNumber() + ".";
        }
        return person.getName() + " joined the crew of flight " + flight.getFlightNumber()
                + " (" + flight.getAttendants().size() + " attendant(s) now).";
    }

    // =====================================================================
    //  Booking (custom exceptions handled with real logic)
    // =====================================================================

    public String bookPassenger(String flightNumber, String passengerId) {
        Flight flight = findFlight(flightNumber);
        if (flight == null) return "Flight " + flightNumber + " not found.";

        Person person = findPersonById(passengerId);
        if (person == null) return "No person with ID " + passengerId + ".";
        if (!(person instanceof Passenger)) return person.getName() + " is an employee, not a passenger.";

        Passenger passenger = (Passenger) person;

        try {
            flight.addPassenger(passenger);
            String msg = passenger.getName() + " booked on flight " + flight.getFlightNumber()
                    + " (" + flight.getFreeSeats() + " seat(s) left).";
            if (!passenger.isPassportValid()) {
                msg += "\nWarning: passport expired/invalid (" + passenger.getPassportExpiryDate() + ").";
                log("Booked " + passenger.getId() + " with an expired/invalid passport");
            }
            return msg;

        } catch (DuplicatePassengerException e) {
            // Logic: the booking is refused, the seat count stays the same, and the attempt is recorded.
            log("Duplicate booking blocked: " + e.getMessage());
            return "Not booked again. " + e.getMessage();

        } catch (FlightFullException e) {
            // Logic: try another open flight to the same destination; otherwise put the passenger on the waiting list.
            Flight alternative = findAlternativeFlight(flight, passenger);
            if (alternative != null) {
                try {
                    alternative.addPassenger(passenger);
                    log(e.getMessage() + " -> " + passenger.getId() + " moved to " + alternative.getFlightNumber());
                    return e.getMessage() + "\n" + passenger.getName() + " was booked on alternative flight "
                            + alternative.getFlightNumber() + " to " + alternative.getDestination() + " instead.";
                } catch (FlightFullException | DuplicatePassengerException | InvalidFlightStatusException ex) {
                    // Should not happen because findAlternativeFlight checked it; fall back to the waiting list.
                    log("Alternative booking failed: " + ex.getMessage());
                }
            }
            int position = flight.addToWaitingList(passenger);
            log(e.getMessage() + " -> " + passenger.getId() + " added to waiting list (#" + position + ")");
            return e.getMessage() + "\nNo other flight to " + flight.getDestination()
                    + " has free seats, so " + passenger.getName() + " was added to the waiting list (position " + position + ").";

        } catch (InvalidFlightStatusException e) {
            // Logic: booking refused; suggest an open flight to the same destination if one exists.
            log("Booking refused: " + e.getMessage());
            Flight alternative = findAlternativeFlight(flight, passenger);
            return e.getMessage() + (alternative != null
                    ? "\nSuggestion: flight " + alternative.getFlightNumber() + " to " + alternative.getDestination()
                      + " still has " + alternative.getFreeSeats() + " free seat(s)."
                    : "");
        }
    }

    /** Another flight to the same destination, still Scheduled/Boarding, with a free seat, not already booked. */
    private Flight findAlternativeFlight(Flight original, Passenger passenger) {
        for (Flight f : flights) {
            boolean open = f.getStatus() == FlightStatus.SCHEDULED || f.getStatus() == FlightStatus.BOARDING;
            if (f != original && open
                    && f.getDestination().equalsIgnoreCase(original.getDestination())
                    && f.getFreeSeats() > 0
                    && !f.isBooked(passenger)) {
                return f;
            }
        }
        return null;
    }

    // =====================================================================
    //  Flight status
    // =====================================================================

    public String changeFlightStatus(String flightNumber, FlightStatus newStatus) {
        Flight flight = findFlight(flightNumber);
        if (flight == null) return "Flight " + flightNumber + " not found.";

        FlightStatus oldStatus = flight.getStatus();
        try {
            flight.changeStatus(newStatus);
            log("Flight " + flight.getFlightNumber() + ": " + oldStatus + " -> " + newStatus);
            return "Flight " + flight.getFlightNumber() + " is now " + newStatus + ".";
        } catch (InvalidFlightStatusException e) {
            // Logic: the status is NOT changed (stays as it was) and the wrong attempt is recorded for the report.
            log("Status change rejected: " + e.getMessage());
            return e.getMessage() + "\nThe flight stays " + flight.getStatus() + ".";
        }
    }

    // =====================================================================
    //  Daily report (Polymorphism)
    // =====================================================================

    /**
     * Prints a full summary of the system.
     * Polymorphism: ONE loop over a Person[] array; p.displayInfo() runs the version
     * of the real object's class (Pilot, FlightAttendant or Passenger).
     */
    public void generateDailyReport() {
        System.out.println("==================================================");
        System.out.println("   GAZA INTERNATIONAL AIRPORT - DAILY REPORT");
        System.out.println("   " + LocalDate.now());
        System.out.println("==================================================");

        System.out.println("\n----------------- FLIGHTS -----------------------");
        if (flights.isEmpty()) {
            System.out.println("No flights.");
        }
        for (Flight f : flights) {
            f.displayFlightInfo();
            System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -");
        }

        System.out.println("\n----------------- PEOPLE ------------------------");
        Person[] everyone = people.toArray(new Person[0]); // array of the Superclass type
        int pilots = 0, attendants = 0, passengers = 0;

        for (Person p : everyone) {
            System.out.println("[" + p.getClass().getSimpleName() + "]");
            p.displayInfo(); // polymorphic call

            // instanceof: show extra information that only makes sense for each type
            if (p instanceof Pilot) {
                pilots++;
                Pilot pilot = (Pilot) p;
                System.out.println("  >> Flights in charge: " + countFlightsOfPilot(pilot)
                        + (pilot.getFlightHours() >= 1000 ? "  (senior captain)" : ""));
            } else if (p instanceof FlightAttendant) {
                attendants++;
                FlightAttendant fa = (FlightAttendant) p;
                System.out.println("  >> Assigned to " + countFlightsOfAttendant(fa) + " flight(s) today");
            } else if (p instanceof Passenger) {
                passengers++;
                Passenger ps = (Passenger) p;
                System.out.println("  >> Booked flight: " + findFlightOfPassenger(ps)
                        + (ps.isPassportValid() ? "" : "   !! PASSPORT EXPIRED"));
            }
            if (p instanceof Employee) {
                System.out.println("  >> Employee on " + ((Employee) p).getShift() + " shift");
            }
            System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -");
        }

        System.out.println("\n----------------- SUMMARY -----------------------");
        System.out.println("Flights in system      : " + flights.size());
        System.out.println("Flights departed today : " + Flight.getDepartedTodayCount());
        System.out.println("Pilots                 : " + pilots);
        System.out.println("Flight attendants      : " + attendants);
        System.out.println("Passengers             : " + passengers);

        System.out.println("\n----------------- ACTIVITY LOG ------------------");
        if (activityLog.isEmpty()) {
            System.out.println("Nothing recorded.");
        }
        for (String entry : activityLog) {
            System.out.println(entry);
        }
        System.out.println("==================================================");
    }

    /**
     * Runs generateDailyReport() but collects its printed text instead of showing it in the console.
     * The GUI uses this, so the report logic is written only once.
     */
    public String getDailyReportText() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(buffer, true, "UTF-8")) {
            System.setOut(capture);
            generateDailyReport();
            System.out.flush();
            return buffer.toString("UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "Could not build the report: " + e.getMessage();
        } finally {
            System.setOut(originalOut); // always give the console back
        }
    }

    private int countFlightsOfPilot(Pilot pilot) {
        int count = 0;
        for (Flight f : flights) {
            if (f.getPilot() == pilot) count++;
        }
        return count;
    }

    private int countFlightsOfAttendant(FlightAttendant fa) {
        int count = 0;
        for (Flight f : flights) {
            if (f.getAttendants().contains(fa)) count++;
        }
        return count;
    }

    private String findFlightOfPassenger(Passenger passenger) {
        StringBuilder result = new StringBuilder();
        for (Flight f : flights) {
            if (f.getPassengers().contains(passenger)) {
                result.append(result.length() > 0 ? ", " : "").append(f.getFlightNumber());
            } else if (f.getWaitingList().contains(passenger)) {
                result.append(result.length() > 0 ? ", " : "").append(f.getFlightNumber()).append(" (waiting)");
            }
        }
        return result.length() == 0 ? "none" : result.toString();
    }

    // =====================================================================
    //  Helpers
    // =====================================================================

    private void log(String message) {
        activityLog.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "  " + message);
    }

    public ArrayList<Flight> getFlights() { return flights; }
    public ArrayList<Person> getPeople() { return people; }
    public ArrayList<String> getActivityLog() { return activityLog; }

    public ArrayList<Pilot> getPilots() {
        ArrayList<Pilot> list = new ArrayList<>();
        for (Person p : people) if (p instanceof Pilot) list.add((Pilot) p);
        return list;
    }

    public ArrayList<FlightAttendant> getAttendants() {
        ArrayList<FlightAttendant> list = new ArrayList<>();
        for (Person p : people) if (p instanceof FlightAttendant) list.add((FlightAttendant) p);
        return list;
    }

    public ArrayList<Passenger> getPassengers() {
        ArrayList<Passenger> list = new ArrayList<>();
        for (Person p : people) if (p instanceof Passenger) list.add((Passenger) p);
        return list;
    }

    /**
     * Demo crew and flights so the program is not empty on first run.
     * (Flights are not saved between runs - only passengers.txt is loaded at start, as the spec asks.)
     */
    public void loadDemoData() {
        Pilot p1 = new Pilot("Tariq Mansour", "Palestinian", 4000, "Morning", "LIC-PS-0099", 5200, "ATPL, A320 Type Rating");
        Pilot p2 = new Pilot("Samer Haddad", "Palestinian", 3600, "Evening", "LIC-PS-0141", 860, "CPL, Instrument Rating");
        FlightAttendant a1 = new FlightAttendant("Lina Said", "Palestinian", 1300, "Morning", "Arabic, English");
        FlightAttendant a2 = new FlightAttendant("Rana Khalil", "Palestinian", 1250, "Morning", "Arabic, English, French");
        FlightAttendant a3 = new FlightAttendant("Omar Nasser", "Jordanian", 1200, "Evening", "Arabic, English, Turkish");
        addPerson(p1);
        addPerson(p2);
        addPerson(a1);
        addPerson(a2);
        addPerson(a3);

        Flight f1 = new Flight("Cairo", 3);
        Flight f2 = new Flight("Cairo", 120);
        Flight f3 = new Flight("Istanbul", 150);
        addFlight(f1);
        addFlight(f2);
        addFlight(f3);

        f1.setPilot(p1);
        f1.addAttendant(a1);
        f1.addAttendant(a2);
        f3.setPilot(p2);
        f3.addAttendant(a3);
    }
}
