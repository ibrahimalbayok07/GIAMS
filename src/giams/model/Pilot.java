package giams.model;

/**
 * A pilot is an Employee with a license, flight hours and certificates.
 * Level 2 of the inheritance chain: Person -> Employee -> Pilot.
 */
public class Pilot extends Employee {

    private String licenseNumber;
    private int flightHours;
    private String certificates; // e.g. "ATPL, A320 Type Rating"

    /** Short constructor: ID generated automatically, job title is always "Pilot". */
    public Pilot(String name, String nationality, double salary, String shift,
                 String licenseNumber, int flightHours, String certificates) {
        this(generateId(), name, nationality, salary, shift, licenseNumber, flightHours, certificates);
    }

    /** Full constructor. */
    public Pilot(String id, String name, String nationality, double salary, String shift,
                 String licenseNumber, int flightHours, String certificates) {
        super(id, name, nationality, "Pilot", salary, shift);
        this.licenseNumber = licenseNumber;
        this.flightHours = flightHours;
        this.certificates = certificates;
    }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public int getFlightHours() { return flightHours; }
    public void setFlightHours(int flightHours) { this.flightHours = flightHours; }

    public String getCertificates() { return certificates; }
    public void setCertificates(String certificates) { this.certificates = certificates; }

    @Override
    public void displayInfo() {
        super.displayInfo(); // prints Person + Employee parts
        System.out.println("License No  : " + licenseNumber);
        System.out.println("Flight Hours: " + flightHours + " hrs");
        System.out.println("Certificates: " + certificates);
    }
}
