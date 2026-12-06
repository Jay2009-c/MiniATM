package atm.gui;

import atm.model.Account;
import atm.service.AccountRepository;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.JButton;
import javax.swing.Box;

/**
 * First screen: an existing customer logs in with account number + PIN.
 * New customers use the "Open an account" link.
 *
 * Three wrong attempts lock the Log in button for a few seconds (javax.swing.Timer).
 */
public class LoginFrame extends JFrame implements ActionListener {

    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCK_SECONDS = 10;

    private final AccountRepository repository;

    private final JTextField accNoField = new JTextField(18);
    private final JPasswordField pinField = new JPasswordField(18);
    private final JLabel messageLabel = Theme.label(" ", Theme.SMALL_BOLD, Theme.RED);
    private final RoundedButton loginBtn = new RoundedButton("Log in", Theme.BLUE, Color.WHITE);
    private final JButton newBtn = Theme.link("Open an account");

    private int failedAttempts = 0;
    private int lockRemaining = 0;
    private Timer lockTimer;

    public LoginFrame(AccountRepository repository) {
        super("Mini ATM - Log in");
        this.repository = repository;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel root = new GradientPanel(new GridBagLayout());
        root.setPreferredSize(new Dimension(480, 600));
        setContentPane(root);

        root.add(buildCard());

        // Enter key presses the Log in button
        getRootPane().setDefaultButton(loginBtn);

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel buildCard() {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel brand = Theme.label("MINI ATM", Theme.SMALL_BOLD, Theme.BLUE);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        JLabel title = Theme.label("Welcome back", Theme.TITLE, Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.label("Log in with your account number and PIN", Theme.BASE, Theme.MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        Theme.styleField(accNoField);
        Theme.styleField(pinField);
        accNoField.setToolTipText("Digits only");
        pinField.setToolTipText("Your 4-digit PIN");
        accNoField.addKeyListener(new DigitFilter(false, 15));
        pinField.addKeyListener(new DigitFilter(false, 4));

        messageLabel.setAlignmentX(LEFT_ALIGNMENT);

        loginBtn.setActionCommand("LOGIN");
        loginBtn.addActionListener(this);
        loginBtn.fullWidth(46);

        newBtn.setActionCommand("NEW");
        newBtn.addActionListener(this);

        JPanel newRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        newRow.setOpaque(false);
        newRow.add(Theme.label("New customer?", Theme.BASE, Theme.MUTED));
        newRow.add(newBtn);
        newRow.setAlignmentX(LEFT_ALIGNMENT);

        card.add(brand);
        card.add(Box.createVerticalStrut(6));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(26));
        card.add(Theme.labeled("Account number", accNoField));
        card.add(Box.createVerticalStrut(14));
        card.add(Theme.labeled("PIN", pinField));
        card.add(Box.createVerticalStrut(10));
        card.add(messageLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(18));
        card.add(newRow);

        card.setPreferredSize(new Dimension(390, card.getPreferredSize().height));
        return card;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if ("NEW".equals(e.getActionCommand())) {
            new CreateAccountFrame(repository).setVisible(true);
            dispose();
            return;
        }
        attemptLogin();
    }

    private void attemptLogin() {
        if (lockRemaining > 0) {
            return;
        }

        String accText = accNoField.getText().trim();
        String pin = new String(pinField.getPassword());
        if (accText.isEmpty() || pin.isEmpty()) {
            showError("Enter your account number and PIN.");
            return;
        }

        Account account = null;
        try {
            account = repository.load(Long.parseLong(accText));
        } catch (NumberFormatException ex) {
            account = null;                         // not a valid number -> treated as unknown account
        } catch (IOException ex) {
            showError("Could not read customer data: " + ex.getMessage());
            return;
        }

        // Same message for "no such account" and "wrong PIN" so nobody can probe for account numbers
        if (account != null && account.verifyPin(pin)) {
            new ATMFrame(account, repository).setVisible(true);
            dispose();
        } else {
            loginFailed();
        }
    }

    private void loginFailed() {
        failedAttempts++;
        pinField.setText("");
        if (failedAttempts >= MAX_ATTEMPTS) {
            startLock();
        } else {
            int left = MAX_ATTEMPTS - failedAttempts;
            showError("Invalid account number or PIN. " + left + (left == 1 ? " attempt" : " attempts") + " left.");
        }
    }

    /** Disables the Log in button and counts down once per second. */
    private void startLock() {
        lockRemaining = LOCK_SECONDS;
        loginBtn.setEnabled(false);
        loginBtn.setText("Locked (" + lockRemaining + "s)");
        showError("Too many wrong attempts. Please wait.");

        lockTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lockRemaining--;
                if (lockRemaining <= 0) {
                    lockTimer.stop();
                    failedAttempts = 0;
                    loginBtn.setEnabled(true);
                    loginBtn.setText("Log in");
                    showError(" ");
                } else {
                    loginBtn.setText("Locked (" + lockRemaining + "s)");
                }
            }
        });
        lockTimer.start();
    }

    private void showError(String text) {
        messageLabel.setText(text);
    }
}
