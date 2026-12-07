package giams.model;

/**
 * An airport employee: a Person who also has a job title, a salary and a shift.
 * Level 1 of the inheritance chain: Person -> Employee.
 */
public class Employee extends Person {

    private String jobTitle;
    private double salary;
    private String shift; // e.g. "Morning", "Evening", "Night"

    /** Short constructor: ID is generated automatically. */
    public Employee(String name, String nationality, String jobTitle, double salary, String shift) {
        this(generateId(), name, nationality, jobTitle, salary, shift);
    }

    /** Full constructor. */
    public Employee(String id, String name, String nationality, String jobTitle, double salary, String shift) {
        super(id, name, nationality);
        this.jobTitle = jobTitle;
        this.salary = salary;
        this.shift = shift;
    }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    @Override
    public void displayInfo() {
        super.displayInfo(); // reuse the Person part instead of re-printing it
        System.out.println("Job Title   : " + jobTitle);
        System.out.println("Salary      : $" + String.format("%.2f", salary));
        System.out.println("Shift       : " + shift);
    }
}
