package giams.gui;

import giams.model.Employee;
import giams.model.Flight;
import giams.model.FlightAttendant;
import giams.model.FlightStatus;
import giams.model.Passenger;
import giams.model.Person;
import giams.model.Pilot;
import giams.system.AirportSystem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Graphical interface (Swing). It contains NO business logic:
 * every button only collects input and calls the same AirportSystem methods the console uses.
 */
public class MainWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color DARK_BLUE = new Color(20, 52, 92);

    private final transient AirportSystem system;

    private final DefaultTableModel flightsModel = readOnlyModel(
            "Flight", "Destination", "Status", "Passengers", "Pilot", "Attendants", "Waiting");
    private final DefaultTableModel peopleModel = readOnlyModel(
            "ID", "Type", "Name", "Nationality", "Details");
    private final JTextArea logArea = new JTextArea();

    public MainWindow(AirportSystem system) {
        super("GIAMS - Gaza International Airport Management System");
        this.system = system;

        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        // Save the files when the window is closed (R5)
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                String result = MainWindow.this.system.shutdown();
                JOptionPane.showMessageDialog(MainWindow.this, result, "Saved", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                System.exit(0);
            }
        });

        setSize(1000, 600);
        setLocationRelativeTo(null);
        refresh();
    }

    // =====================================================================
    //  Layout
    // =====================================================================

    private JComponent buildHeader() {
        JLabel title = new JLabel("  Gaza International Airport  -  Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JComponent buildTabs() {
        JTable flightsTable = new JTable(flightsModel);
        flightsTable.setRowHeight(26);
        flightsTable.getColumnModel().getColumn(2).setCellRenderer(new StatusRenderer());

        JTable peopleTable = new JTable(peopleModel);
        peopleTable.setRowHeight(24);
        peopleTable.getColumnModel().getColumn(4).setPreferredWidth(380);

        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Flights", new JScrollPane(flightsTable));
        tabs.addTab("People", new JScrollPane(peopleTable));
        tabs.addTab("Activity Log", new JScrollPane(logArea));
        return tabs;
    }

    private JComponent buildButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        panel.add(button("Add Flight", e -> addFlight()));
        panel.add(button("Add Person", e -> addPerson()));
        panel.add(button("Assign Crew", e -> assignCrew()));
        panel.add(button("Book Passenger", e -> bookPassenger()));
        panel.add(button("Change Status", e -> changeStatus()));
        panel.add(button("Daily Report", e -> showReport()));
        panel.add(button("Save Now", e -> info(system.shutdown())));
        return panel;
    }

    private JButton button(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.addActionListener(action);
        return b;
    }

    // =====================================================================
    //  Refresh tables from the system
    // =====================================================================

    private void refresh() {
        flightsModel.setRowCount(0);
        for (Flight f : system.getFlights()) {
            flightsModel.addRow(new Object[]{
                    f.getFlightNumber(), f.getDestination(), f.getStatus(),
                    f.getPassengers().size() + " / " + f.getMaxCapacity(),
                    f.getPilot() == null ? "-" : f.getPilot().getName(),
                    f.getAttendants().size(), f.getWaitingList().size()});
        }

        peopleModel.setRowCount(0);
        for (Person p : system.getPeople()) {
            peopleModel.addRow(new Object[]{p.getId(), p.getClass().getSimpleName(),
                    p.getName(), p.getNationality(), detailsOf(p)});
        }

        StringBuilder log = new StringBuilder();
        for (String entry : system.getActivityLog()) {
            log.append(entry).append('\n');
        }
        logArea.setText(log.toString());
    }

    /** Short type-specific description for the People table (uses instanceof). */
    private String detailsOf(Person p) {
        if (p instanceof Pilot) {
            Pilot pilot = (Pilot) p;
            return "License " + pilot.getLicenseNumber() + ", " + pilot.getFlightHours() + " hrs, " + pilot.getShift() + " shift";
        } else if (p instanceof FlightAttendant) {
            FlightAttendant fa = (FlightAttendant) p;
            return fa.getLanguages() + " - " + fa.getTripsCount() + " trips, " + fa.getShift() + " shift";
        } else if (p instanceof Passenger) {
            Passenger ps = (Passenger) p;
            return "Passport " + ps.getPassportNumber() + " (exp. " + ps.getPassportExpiryDate() + ") -> " + ps.getDestination()
                    + (ps.isPassportValid() ? "" : "  [EXPIRED]");
        }
        return "";
    }

    // =====================================================================
    //  Actions
    // =====================================================================

    private void addFlight() {
        JTextField number = new JTextField();
        JTextField destination = new JTextField();
        JTextField seats = new JTextField("100");
        if (!showForm("Add Flight", new String[]{"Flight number (empty = auto)", "Destination", "Seats"},
                number, destination, seats)) {
            return;
        }
        try {
            if (destination.getText().trim().isEmpty()) {
                error("Destination is required.");
                return;
            }
            int capacity = Integer.parseInt(seats.getText().trim());
            if (capacity <= 0) {
                error("Seats must be more than 0.");
                return;
            }
            Flight flight = number.getText().trim().isEmpty()
                    ? new Flight(destination.getText().trim(), capacity)
                    : new Flight(number.getText().trim(), destination.getText().trim(), capacity);
            if (system.addFlight(flight)) {
                info("Flight " + flight.getFlightNumber() + " added.");
            } else {
                error("A flight with number " + flight.getFlightNumber() + " already exists.");
            }
        } catch (NumberFormatException ex) {
            error("Seats must be a whole number.");
        }
        refresh();
    }

    private void addPerson() {
        String[] types = {"Passenger", "Pilot", "Flight Attendant"};
        int type = JOptionPane.showOptionDialog(this, "What type of person?", "Add Person",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
        if (type < 0) {
            return; // dialog closed
        }

        JTextField name = new JTextField();
        JTextField nationality = new JTextField("Palestinian");
        try {
            Person person;
            if (type == 0) {
                JTextField passport = new JTextField();
                JTextField expiry = new JTextField("2030-01-01");
                JTextField destination = new JTextField();
                if (!showForm("New Passenger", new String[]{"Name", "Nationality", "Passport number",
                        "Passport expiry (yyyy-MM-dd)", "Destination"}, name, nationality, passport, expiry, destination)) {
                    return;
                }
                person = new Passenger(name.getText().trim(), nationality.getText().trim(), passport.getText().trim(),
                        expiry.getText().trim(), destination.getText().trim());
            } else if (type == 1) {
                JTextField salary = new JTextField();
                JComboBox<String> shift = shiftBox();
                JTextField license = new JTextField();
                JTextField hours = new JTextField("0");
                JTextField certificates = new JTextField();
                if (!showForm("New Pilot", new String[]{"Name", "Nationality", "Salary", "Shift", "License number",
                        "Flight hours", "Certificates"}, name, nationality, salary, shift, license, hours, certificates)) {
                    return;
                }
                person = new Pilot(name.getText().trim(), nationality.getText().trim(),
                        Double.parseDouble(salary.getText().trim()), (String) shift.getSelectedItem(),
                        license.getText().trim(), Integer.parseInt(hours.getText().trim()), certificates.getText().trim());
            } else {
                JTextField salary = new JTextField();
                JComboBox<String> shift = shiftBox();
                JTextField languages = new JTextField("Arabic, English");
                if (!showForm("New Flight Attendant", new String[]{"Name", "Nationality", "Salary", "Shift", "Languages"},
                        name, nationality, salary, shift, languages)) {
                    return;
                }
                person = new FlightAttendant(name.getText().trim(), nationality.getText().trim(),
                        Double.parseDouble(salary.getText().trim()), (String) shift.getSelectedItem(),
                        languages.getText().trim());
            }

            if (person.getName().isEmpty()) {
                error("Name is required.");
                return;
            }
            system.addPerson(person);
            info(types[type] + " " + person.getName() + " registered with ID " + person.getId() + ".");
        } catch (NumberFormatException ex) {
            error("Salary and flight hours must be numbers.");
        }
        refresh();
    }

    private void assignCrew() {
        if (system.getFlights().isEmpty()) {
            error("Add a flight first.");
            return;
        }
        JComboBox<Flight> flight = new JComboBox<>(system.getFlights().toArray(new Flight[0]));
        JComboBox<Employee> employee = new JComboBox<>();
        for (Pilot p : system.getPilots()) employee.addItem(p);
        for (FlightAttendant fa : system.getAttendants()) employee.addItem(fa);
        employee.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                String text = value == null ? "" : ((Employee) value).getJobTitle() + ": " + value;
                return super.getListCellRendererComponent(list, text, index, selected, focus);
            }
        });

        if (!showForm("Assign Crew", new String[]{"Flight", "Employee"}, flight, employee)) {
            return;
        }
        Flight f = (Flight) flight.getSelectedItem();
        Employee e = (Employee) employee.getSelectedItem();
        if (e == null) {
            error("No crew members registered yet.");
            return;
        }
        info(e instanceof Pilot
                ? system.assignPilot(f.getFlightNumber(), e.getId())
                : system.assignAttendant(f.getFlightNumber(), e.getId()));
        refresh();
    }

    private void bookPassenger() {
        if (system.getFlights().isEmpty() || system.getPassengers().isEmpty()) {
            error("You need at least one flight and one passenger.");
            return;
        }
        JComboBox<Flight> flight = new JComboBox<>(system.getFlights().toArray(new Flight[0]));
        JComboBox<Passenger> passenger = new JComboBox<>(system.getPassengers().toArray(new Passenger[0]));
        if (!showForm("Book Passenger", new String[]{"Flight", "Passenger"}, flight, passenger)) {
            return;
        }
        info(system.bookPassenger(((Flight) flight.getSelectedItem()).getFlightNumber(),
                ((Passenger) passenger.getSelectedItem()).getId()));
        refresh();
    }

    private void changeStatus() {
        if (system.getFlights().isEmpty()) {
            error("Add a flight first.");
            return;
        }
        JComboBox<Flight> flight = new JComboBox<>(system.getFlights().toArray(new Flight[0]));
        JComboBox<FlightStatus> status = new JComboBox<>(FlightStatus.values());
        if (!showForm("Change Flight Status", new String[]{"Flight", "New status"}, flight, status)) {
            return;
        }
        info(system.changeFlightStatus(((Flight) flight.getSelectedItem()).getFlightNumber(),
                (FlightStatus) status.getSelectedItem()));
        refresh();
    }

    /** Opens the daily report in a separate window; the text comes from the polymorphic report loop. */
    private void showReport() {
        JTextArea area = new JTextArea(system.getDailyReportText());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setCaretPosition(0);

        JDialog dialog = new JDialog(this, "Daily Report", false);
        dialog.add(new JScrollPane(area));
        dialog.setSize(640, 650);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // =====================================================================
    //  Small helpers
    // =====================================================================

    /** Shows a form with labels and fields; returns true if the user pressed OK. */
    private boolean showForm(String title, String[] labels, JComponent... fields) {
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 8, 6));
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            form.add(fields[i]);
        }
        return JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private JComboBox<String> shiftBox() {
        return new JComboBox<>(new String[]{"Morning", "Evening", "Night"});
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "GIAMS", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "GIAMS", JOptionPane.ERROR_MESSAGE);
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Colors the status cell: Scheduled blue, Boarding orange, Departed green, Cancelled red. */
    private static class StatusRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            setFont(getFont().deriveFont(Font.BOLD));
            if (!selected && value instanceof FlightStatus) {
                switch ((FlightStatus) value) {
                    case SCHEDULED: c.setForeground(new Color(30, 90, 200)); break;
                    case BOARDING:  c.setForeground(new Color(215, 120, 0)); break;
                    case DEPARTED:  c.setForeground(new Color(20, 140, 60)); break;
                    case CANCELLED: c.setForeground(new Color(200, 30, 30)); break;
                }
            }
            return c;
        }
    }
}
