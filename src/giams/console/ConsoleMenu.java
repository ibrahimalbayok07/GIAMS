package giams.console;

import giams.model.Flight;
import giams.model.FlightAttendant;
import giams.model.FlightStatus;
import giams.model.Passenger;
import giams.model.Person;
import giams.model.Pilot;
import giams.system.AirportSystem;

import java.util.Scanner;

/**
 * Text menu version of the system. It only reads input and prints results;
 * all the real work is done by AirportSystem.
 */
public class ConsoleMenu {

    private final AirportSystem system;
    private final Scanner input;

    public ConsoleMenu(AirportSystem system) {
        this.system = system;
        this.input = new Scanner(System.in);
    }

    public void run() {
        System.out.println("====================================================");
        System.out.println("   WELCOME TO GAZA INTERNATIONAL AIRPORT (GIAMS)");
        System.out.println("====================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1: addFlight(); break;
                case 2: addPassenger(); break;
                case 3: addPilot(); break;
                case 4: addAttendant(); break;
                case 5: assignCrew(); break;
                case 6: book(); break;
                case 7: changeStatus(); break;
                case 8: listFlights(); break;
                case 9: listPeople(); break;
                case 10: system.generateDailyReport(); break;
                case 0: running = false; break;
                default: System.out.println("Unknown option, try again.");
            }
        }
        System.out.println(system.shutdown());
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println(" 1) Add flight           6) Book passenger");
        System.out.println(" 2) Add passenger        7) Change flight status");
        System.out.println(" 3) Add pilot            8) List flights");
        System.out.println(" 4) Add flight attendant 9) List people");
        System.out.println(" 5) Assign crew         10) Daily report");
        System.out.println(" 0) Save & exit");
    }

    private void addFlight() {
        String number = readText("Flight number (leave empty to generate): ");
        String destination = readText("Destination: ");
        int seats = readPositiveInt("Number of seats: ");

        // The two Flight constructors in action
        Flight flight = number.isEmpty() ? new Flight(destination, seats) : new Flight(number, destination, seats);
        System.out.println(system.addFlight(flight)
                ? "Flight " + flight.getFlightNumber() + " added."
                : "A flight with number " + flight.getFlightNumber() + " already exists.");
    }

    private void addPassenger() {
        Passenger p = new Passenger(readText("Name: "), readText("Nationality: "), readText("Passport number: "),
                readText("Passport expiry (yyyy-MM-dd): "), readText("Destination: "));
        system.addPerson(p);
        System.out.println("Passenger registered with ID " + p.getId());
    }

    private void addPilot() {
        Pilot p = new Pilot(readText("Name: "), readText("Nationality: "), readPositiveDouble("Salary: "),
                readText("Shift: "), readText("License number: "), readPositiveInt("Flight hours: "),
                readText("Certificates: "));
        system.addPerson(p);
        System.out.println("Pilot registered with ID " + p.getId());
    }

    private void addAttendant() {
        FlightAttendant fa = new FlightAttendant(readText("Name: "), readText("Nationality: "),
                readPositiveDouble("Salary: "), readText("Shift: "), readText("Languages: "));
        system.addPerson(fa);
        System.out.println("Flight attendant registered with ID " + fa.getId());
    }

    private void assignCrew() {
        String flight = readText("Flight number: ");
        String role = readText("Assign (P)ilot or (A)ttendant? ");
        String id = readText("Employee ID: ");
        System.out.println(role.equalsIgnoreCase("P")
                ? system.assignPilot(flight, id)
                : system.assignAttendant(flight, id));
    }

    private void book() {
        System.out.println(system.bookPassenger(readText("Flight number: "), readText("Passenger ID: ")));
    }

    private void changeStatus() {
        String flight = readText("Flight number: ");
        FlightStatus status = null;
        while (status == null) {
            status = FlightStatus.fromText(readText("New status (Scheduled/Boarding/Departed/Cancelled): "));
            if (status == null) System.out.println("Not a valid status, try again.");
        }
        System.out.println(system.changeFlightStatus(flight, status));
    }

    private void listFlights() {
        for (Flight f : system.getFlights()) {
            f.displayFlightInfo();
            System.out.println("--------------------------------");
        }
    }

    private void listPeople() {
        for (Person p : system.getPeople()) {
            System.out.println(p.getClass().getSimpleName() + ": " + p);
        }
    }

    // ---------- safe input helpers: wrong input asks again instead of crashing ----------

    private String readText(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        int value = readInt(prompt);
        while (value < 0) {
            System.out.println("The number can't be negative.");
            value = readInt(prompt);
        }
        return value;
    }

    private double readPositiveDouble(String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(readText(prompt));
                if (value >= 0) return value;
                System.out.println("The number can't be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number, e.g. 1500 or 1500.50");
            }
        }
    }
}
