package giams;

import giams.console.ConsoleMenu;
import giams.gui.MainWindow;
import giams.system.AirportSystem;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point.
 *   - Run normally            -> opens the graphical interface.
 *   - Run with "--console"    -> text menu in the terminal.
 */
public class GIAMS {

    public static void main(String[] args) {
        AirportSystem system = new AirportSystem(); // loads passengers.txt
        system.loadDemoData();                      // sample crew and flights

        boolean consoleMode = args.length > 0 && args[0].equalsIgnoreCase("--console");
        if (consoleMode) {
            new ConsoleMenu(system).run();
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                // Nimbus looks nicer than the default Swing style; if missing, the default is used.
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                    }
                }
            } catch (Exception e) {
                System.out.println("Nimbus style not available, using the default style.");
            }
            new MainWindow(system).setVisible(true);
        });
    }
}
