package atm.gui;

import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import atm.model.CurrentAccount;
import atm.model.SavingsAccount;
import atm.service.AccountRepository;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

/**
 * New customer screen: account_no, account_holder_name, opening balance, type and a 4-digit PIN.
 * The customer is saved to the repository and goes straight to the ATM screen.
 *
 * Unit IV concepts: JFrame, JLabel, JTextField, JPasswordField, JRadioButton (+ButtonGroup),
 * GridBagLayout, FlowLayout, ActionListener, KeyListener (DigitFilter), JOptionPane.
 */
public class CreateAccountFrame extends JFrame implements ActionListener {

    private final AccountRepository repository;

    private final JTextField accNoField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField balanceField = new JTextField();
    private final JPasswordField pinField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();
    private final JRadioButton savingsRb = new JRadioButton("Savings", true);
    private final JRadioButton currentRb = new JRadioButton("Current");
    private final JLabel messageLabel = Theme.label(" ", Theme.SMALL_BOLD, Theme.RED);
    private final RoundedButton createBtn = new RoundedButton("Create account", Theme.BLUE, Color.WHITE);
    private final JButton backBtn = Theme.link("Log in");

    public CreateAccountFrame(AccountRepository repository) {
        super("Mini ATM - Open an account");
        this.repository = repository;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel root = new GradientPanel(new GridBagLayout());
        root.setPreferredSize(new Dimension(520, 720));
        setContentPane(root);
        root.add(buildCard());

        getRootPane().setDefaultButton(createBtn);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel buildCard() {
        JPanel card = Theme.card();
        card.setLayout(new GridBagLayout());          // GridBagLayout for the form

        Theme.styleField(accNoField);
        Theme.styleField(nameField);
        Theme.styleField(balanceField);
        Theme.styleField(pinField);
        Theme.styleField(confirmField);

        accNoField.addKeyListener(new DigitFilter(false, 15));
        balanceField.addKeyListener(new DigitFilter(true, 10));
        pinField.addKeyListener(new DigitFilter(false, 4));
        confirmField.addKeyListener(new DigitFilter(false, 4));

        accNoField.setToolTipText("Digits only");
        balanceField.setToolTipText("Savings accounts need at least Rs. 500");
        pinField.setToolTipText("Exactly 4 digits");

        // Account type radio buttons (only one can be selected)
        ButtonGroup group = new ButtonGroup();
        group.add(savingsRb);
        group.add(currentRb);
        savingsRb.setOpaque(false);
        currentRb.setOpaque(false);
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        typePanel.setOpaque(false);
        typePanel.add(savingsRb);
        typePanel.add(currentRb);

        createBtn.setActionCommand("CREATE");
        createBtn.addActionListener(this);
        createBtn.setPreferredSize(new Dimension(100, 46));
        backBtn.setActionCommand("BACK");
        backBtn.addActionListener(this);

        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        backRow.setOpaque(false);
        backRow.add(Theme.label("Already a customer?", Theme.BASE, Theme.MUTED));
        backRow.add(backBtn);

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets = new Insets(6, 0, 6, 0);
        gc.anchor = GridBagConstraints.WEST;

        int row = 0;
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.gridy = row++;
        card.add(Theme.label("MINI ATM", Theme.SMALL_BOLD, Theme.BLUE), gc);
        gc.gridy = row++;
        card.add(Theme.label("Open an account", Theme.TITLE, Theme.TEXT), gc);
        gc.gridy = row++;
        gc.insets = new Insets(2, 0, 18, 0);
        card.add(Theme.label("Choose a 4-digit PIN to protect it", Theme.BASE, Theme.MUTED), gc);
        gc.insets = new Insets(6, 0, 6, 0);

        gc.gridy = row++;
        card.add(Theme.labeled("Account number", accNoField), gc);
        gc.gridy = row++;
        card.add(Theme.labeled("Account holder name", nameField), gc);
        gc.gridy = row++;
        card.add(Theme.labeled("Opening balance (Rs.)", balanceField), gc);
        gc.gridy = row++;
        card.add(Theme.labeled("Account type", typePanel), gc);

        // PIN and confirm PIN side by side
        gc.gridwidth = 1;
        gc.gridy = row++;
        gc.gridx = 0;
        gc.insets = new Insets(6, 0, 6, 8);
        card.add(Theme.labeled("PIN", pinField), gc);
        gc.gridx = 1;
        gc.insets = new Insets(6, 8, 6, 0);
        card.add(Theme.labeled("Confirm PIN", confirmField), gc);

        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.insets = new Insets(6, 0, 6, 0);
        gc.gridy = row++;
        card.add(messageLabel, gc);
        gc.gridy = row++;
        card.add(createBtn, gc);
        gc.gridy = row++;
        gc.insets = new Insets(14, 0, 0, 0);
        card.add(backRow, gc);

        card.setPreferredSize(new Dimension(420, card.getPreferredSize().height));
        return card;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if ("BACK".equals(e.getActionCommand())) {
            new LoginFrame(repository).setVisible(true);
            dispose();
            return;
        }
        createAccount();
    }

    private void createAccount() {
        String accText = accNoField.getText().trim();
        String name = nameField.getText().trim();
        String balText = balanceField.getText().trim();
        String pin = new String(pinField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (accText.isEmpty() || name.isEmpty() || balText.isEmpty()) {
            messageLabel.setText("Please fill in all the fields.");
            return;
        }
        if (!pin.matches("\\d{4}")) {
            messageLabel.setText("PIN must be exactly 4 digits.");
            return;
        }
        if (!pin.equals(confirm)) {
            messageLabel.setText("The two PINs do not match.");
            return;
        }

        try {
            long accNo = Long.parseLong(accText);
            double balance = Double.parseDouble(balText);
            if (balance < 0) {
                throw new InvalidAmountException("Opening balance cannot be negative.");
            }
            if (repository.exists(accNo)) {
                messageLabel.setText("This account number is already registered.");
                return;
            }

            Account account;
            if (currentRb.isSelected()) {
                account = new CurrentAccount(accNo, name, balance);
            } else {
                account = new SavingsAccount(accNo, name, balance);
            }
            account.setPin(pin);
            repository.save(account);

            JOptionPane.showMessageDialog(this,
                    "Account " + accNo + " created for " + name + ".\nUse this number and your PIN to log in next time.",
                    "Welcome", JOptionPane.INFORMATION_MESSAGE);
            new ATMFrame(account, repository).setVisible(true);
            dispose();
        } catch (NumberFormatException ex) {
            messageLabel.setText("Account number and balance must be valid numbers.");
        } catch (InvalidAmountException ex) {
            messageLabel.setText(ex.getMessage());
        } catch (IOException ex) {
            messageLabel.setText("Could not save the account: " + ex.getMessage());
        }
    }
}
