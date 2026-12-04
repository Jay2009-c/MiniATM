package atm.gui;

import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import atm.model.CurrentAccount;
import atm.model.SavingsAccount;
import atm.service.CustomerStore;
import atm.service.PinSecurity;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Welcome window: existing customers sign in; new customers register once. */
public class CreateAccountFrame extends JFrame implements ActionListener {

    private final CustomerStore store;

    // Existing customer sign-in fields
    private final JTextField loginAccountField = new JTextField(18);
    private final JPasswordField loginPinField = new JPasswordField(18);
    private final JButton loginBtn = new JButton("Sign in securely");

    // New customer fields
    private final JTextField accNoField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JTextField balanceField = new JTextField(18);
    private final JPasswordField newPinField = new JPasswordField(18);
    private final JPasswordField confirmPinField = new JPasswordField(18);
    private final JRadioButton savingsRb = new JRadioButton("Savings", true);
    private final JRadioButton currentRb = new JRadioButton("Current");
    private final JButton createBtn = new JButton("Create account");
    private final JButton clearBtn = new JButton("Clear fields");

    public CreateAccountFrame(CustomerStore store) {
        super("Mini ATM | Welcome");
        this.store = store;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(600, 560));
        setSize(660, 620);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout(0, 16));

        add(buildHero(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.font(13, Font.BOLD));
        tabs.setBackground(UITheme.BACKGROUND);
        tabs.addTab("  Existing customer  ", buildLoginPanel());
        tabs.addTab("  New customer  ", buildCreatePanel());
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 22));
        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loginBtn.addActionListener(this);
        createBtn.addActionListener(this);
        clearBtn.addActionListener(this);
        accNoField.addKeyListener(new NumericKeyFilter(false));
        loginAccountField.addKeyListener(new NumericKeyFilter(false));
        balanceField.addKeyListener(new NumericKeyFilter(true));

        pack();
        setSize(660, 620);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(loginBtn);
    }

    private JPanel buildHero() {
        JPanel hero = new JPanel(new BorderLayout(10, 4));
        hero.setBackground(UITheme.INK);
        hero.setBorder(BorderFactory.createEmptyBorder(22, 28, 20, 28));

        JLabel eyebrow = new JLabel("MINI ATM  /  PERSONAL BANKING");
        eyebrow.setFont(UITheme.font(10, Font.BOLD));
        eyebrow.setForeground(new java.awt.Color(165, 214, 211));

        JLabel title = new JLabel("Banking, made simple.");
        title.setFont(UITheme.font(26, Font.BOLD));
        title.setForeground(java.awt.Color.WHITE);

        JLabel subtitle = new JLabel("Sign in to continue or open your first account.");
        subtitle.setFont(UITheme.font(13, Font.PLAIN));
        subtitle.setForeground(new java.awt.Color(205, 216, 228));

        JPanel text = new JPanel(new BorderLayout(0, 5));
        text.setOpaque(false);
        text.add(eyebrow, BorderLayout.NORTH);
        JPanel copy = new JPanel(new BorderLayout(0, 4));
        copy.setOpaque(false);
        copy.add(title, BorderLayout.NORTH);
        copy.add(subtitle, BorderLayout.CENTER);
        text.add(copy, BorderLayout.CENTER);
        hero.add(text, BorderLayout.CENTER);
        return hero;
    }

    private JPanel buildLoginPanel() {
        JPanel wrapper = cardPanel();
        wrapper.setLayout(new GridBagLayout());
        GridBagConstraints gc = constraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.WEST;
        JLabel heading = new JLabel("Welcome back");
        heading.setFont(UITheme.font(20, Font.BOLD));
        heading.setForeground(UITheme.INK);
        wrapper.add(heading, gc);

        gc.gridy++;
        JLabel hint = new JLabel("Use your account number and 4–6 digit PIN.");
        hint.setFont(UITheme.font(12, Font.PLAIN));
        hint.setForeground(UITheme.MUTED);
        wrapper.add(hint, gc);

        gc.gridwidth = 1;
        addFormRow(wrapper, gc, "Account number", loginAccountField);
        addFormRow(wrapper, gc, "PIN", loginPinField);

        gc.gridx = 1;
        gc.gridy++;
        gc.anchor = GridBagConstraints.EAST;
        UITheme.styleButton(loginBtn, true);
        loginBtn.setPreferredSize(new Dimension(190, 42));
        wrapper.add(loginBtn, gc);
        return wrapper;
    }

    private JPanel buildCreatePanel() {
        JPanel wrapper = cardPanel();
        wrapper.setLayout(new GridBagLayout());
        GridBagConstraints gc = constraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.WEST;
        JLabel heading = new JLabel("Open a new account");
        heading.setFont(UITheme.font(20, Font.BOLD));
        heading.setForeground(UITheme.INK);
        wrapper.add(heading, gc);

        gc.gridwidth = 1;
        addFormRow(wrapper, gc, "Account number", accNoField);
        addFormRow(wrapper, gc, "Account holder", nameField);
        addFormRow(wrapper, gc, "Opening balance (Rs.)", balanceField);

        ButtonGroup group = new ButtonGroup();
        group.add(savingsRb);
        group.add(currentRb);
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        typePanel.setOpaque(false);
        savingsRb.setOpaque(false);
        currentRb.setOpaque(false);
        typePanel.add(savingsRb);
        typePanel.add(currentRb);
        addFormRow(wrapper, gc, "Account type", typePanel);

        addFormRow(wrapper, gc, "Create PIN", newPinField);
        addFormRow(wrapper, gc, "Confirm PIN", confirmPinField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        UITheme.styleButton(clearBtn, false);
        UITheme.styleButton(createBtn, true);
        buttons.add(clearBtn);
        buttons.add(createBtn);
        gc.gridx = 0;
        gc.gridy++;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.EAST;
        gc.insets = new Insets(16, 7, 7, 7);
        wrapper.add(buttons, gc);
        return wrapper;
    }

    private JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(22, 26, 22, 26)));
        return panel;
    }

    private GridBagConstraints constraints() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 7, 7, 7);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        return gc;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gc, String label, Component field) {
        gc.gridy++;
        gc.gridx = 0;
        gc.weightx = 0;
        gc.anchor = GridBagConstraints.WEST;
        JLabel title = new JLabel(label);
        title.setFont(UITheme.font(12, Font.BOLD));
        title.setForeground(UITheme.MUTED);
        panel.add(title, gc);
        gc.gridx = 1;
        gc.weightx = 1;
        if (field instanceof JTextField) {
            UITheme.styleField((JTextField) field);
        }
        panel.add(field, gc);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == loginBtn) {
            signIn();
        } else if (event.getSource() == createBtn) {
            createAccount();
        } else if (event.getSource() == clearBtn) {
            accNoField.setText("");
            nameField.setText("");
            balanceField.setText("");
            newPinField.setText("");
            confirmPinField.setText("");
            savingsRb.setSelected(true);
        }
    }

    private void signIn() {
        char[] pin = loginPinField.getPassword();
        try {
            long accountNo = Long.parseLong(loginAccountField.getText().trim());
            Account account = store.authenticate(accountNo, pin);
            if (account == null) {
                JOptionPane.showMessageDialog(this,
                        "The account number or PIN is incorrect.", "Sign-in failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            openAtm(account);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid account number.",
                    "Invalid account number", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            showStorageError(ex);
        } finally {
            java.util.Arrays.fill(pin, '\0');
            loginPinField.setText("");
        }
    }

    private void createAccount() {
        char[] pin = newPinField.getPassword();
        char[] confirm = confirmPinField.getPassword();
        try {
            String accountText = accNoField.getText().trim();
            String name = nameField.getText().trim();
            String balanceText = balanceField.getText().trim();
            if (accountText.isEmpty() || name.isEmpty() || balanceText.isEmpty()) {
                throw new IllegalArgumentException("Please complete all account details.");
            }
            if (!PinSecurity.isValidPin(pin)) {
                throw new IllegalArgumentException("PIN must contain 4 to 6 digits.");
            }
            if (!java.util.Arrays.equals(pin, confirm)) {
                throw new IllegalArgumentException("The PIN entries do not match.");
            }

            long accountNo = Long.parseLong(accountText);
            double balance = Double.parseDouble(balanceText);
            if (!Double.isFinite(balance) || balance < 0) {
                throw new InvalidAmountException("Opening balance must be a valid non-negative amount.");
            }

            Account account = currentRb.isSelected()
                    ? new CurrentAccount(accountNo, name, balance)
                    : new SavingsAccount(accountNo, name, balance);
            store.createCustomer(account, pin);
            JOptionPane.showMessageDialog(this,
                    "Your account has been created. Your account number is " + accountNo + ".",
                    "Account created", JOptionPane.INFORMATION_MESSAGE);
            openAtm(account);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Account number and opening balance must be valid numbers.",
                    "Invalid details", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidAmountException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Could not create account", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            showStorageError(ex);
        } finally {
            java.util.Arrays.fill(pin, '\0');
            java.util.Arrays.fill(confirm, '\0');
            newPinField.setText("");
            confirmPinField.setText("");
        }
    }

    private void openAtm(Account account) {
        new ATMFrame(account, store).setVisible(true);
        dispose();
    }

    private void showStorageError(IOException ex) {
        JOptionPane.showMessageDialog(this,
                "The local customer database could not be accessed.\n" + ex.getMessage(),
                "Storage error", JOptionPane.ERROR_MESSAGE);
    }

    /** Prevents non-numeric key input for account numbers and amounts. */
    static class NumericKeyFilter extends KeyAdapter {
        private final boolean allowDot;
        NumericKeyFilter(boolean allowDot) {
            this.allowDot = allowDot;
        }
        @Override
        public void keyTyped(KeyEvent event) {
            char c = event.getKeyChar();
            boolean allowed = Character.isDigit(c) || c == KeyEvent.VK_BACK_SPACE
                    || c == KeyEvent.VK_DELETE || (allowDot && c == '.');
            if (!allowed) {
                event.consume();
            }
        }
    }
}
