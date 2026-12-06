package atm.gui;

import atm.service.AccountRepository;
import atm.service.FileAccountRepository;
import java.io.File;
import javax.swing.SwingUtilities;

/**
 * Entry point of the GUI version.
 *
 *   see README.txt for the compile and run commands
 *   java -cp out atm.gui.ATMGui
 *
 * Customers are saved in the "data" folder next to where you run the program.
 * Swing components must be created on the Event Dispatch Thread (EDT),
 * so the first window is created inside invokeLater().
 */
public class ATMGui {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Theme.install();
                AccountRepository repository = new FileAccountRepository(new File("data"));
                new LoginFrame(repository).setVisible(true);
            }
        });
    }
}
