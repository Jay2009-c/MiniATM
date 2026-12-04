package atm.gui;

import atm.service.CustomerStore;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point of the Mini ATM graphical application. */
public class ATMGui {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                        if ("Nimbus".equals(info.getName())) {
                            UIManager.setLookAndFeel(info.getClassName());
                            break;
                        }
                    }
                    CustomerStore store = new CustomerStore();
                    new CreateAccountFrame(store).setVisible(true);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null,
                            "Mini ATM could not open its customer database.\n" + ex.getMessage(),
                            "Startup error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Could not start Mini ATM: " + ex.getMessage(),
                            "Startup error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
