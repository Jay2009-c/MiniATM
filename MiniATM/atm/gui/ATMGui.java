package atm.gui;

import javax.swing.SwingUtilities;

/**
 * Entry point of the GUI version.
 *
 *   javac -d out atm/exceptions/*.java atm/model/*.java atm/service/*.java atm/gui/*.java atm/main/*.java
 *   java -cp out atm.gui.ATMGui
 *
 * Swing components must be created on the Event Dispatch Thread (EDT),
 * so the first window is created inside invokeLater().
 */
public class ATMGui {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CreateAccountFrame().setVisible(true);
            }
        });
    }
}
