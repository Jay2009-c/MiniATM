package atm.gui;

import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import atm.model.CurrentAccount;
import atm.model.SavingsAccount;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

/**
 * Window 1: accepts account_no, account_holder_name, account_balance.
 *
 * Unit IV concepts: JFrame, JLabel, JTextField, JRadioButton (+ButtonGroup),
 * JButton, GridBagLayout, FlowLayout, ActionListener, KeyListener (via KeyAdapter),
 * JOptionPane dialog boxes, tool tips.
 */
public class CreateAccountFrame extends JFrame implements ActionListener {

    private final JTextField accNoField = new JTextField(15);
    private final JTextField nameField = new JTextField(15);
    private final JTextField balanceField = new JTextField(15);
    private final JRadioButton savingsRb = new JRadioButton("Savings", true);
    private final JRadioButton currentRb = new JRadioButton("Current");
    private final JButton createBtn = new JButton("Create Account");
    private final JButton clearBtn = new JButton("Clear");

    public CreateAccountFrame() {
        super("Mini ATM - Open Account");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());          // layout manager for the frame

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 10, 6, 10);

        // Title (spans two columns)
        JLabel title = new JLabel("Open a new account");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        add(title, gc);

        // Form rows
        gc.gridwidth = 1;
        gc.anchor = GridBagConstraints.WEST;
        addRow(1, "Account number:", accNoField, gc);
        addRow(2, "Account holder name:", nameField, gc);
        addRow(3, "Opening balance (Rs.):", balanceField, gc);

        // Account type radio buttons (only one can be selected)
        ButtonGroup group = new ButtonGroup();
        group.add(savingsRb);
        group.add(currentRb);
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        typePanel.add(savingsRb);
        typePanel.add(currentRb);
        addRow(4, "Account type:", typePanel, gc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.add(createBtn);
        btnPanel.add(clearBtn);
        gc.gridx = 0;
        gc.gridy = 5;
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        add(btnPanel, gc);

        // Tool tips
        accNoField.setToolTipText("Digits only");
        balanceField.setToolTipText("Savings accounts need at least Rs. 500");
        createBtn.setToolTipText("Create the account and open the ATM");

        // Register listeners: this frame handles the button events
        createBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        // Key events: allow only digits (and '.' for the balance)
        accNoField.addKeyListener(new NumericKeyFilter(false));
        balanceField.addKeyListener(new NumericKeyFilter(true));

        pack();
        setLocationRelativeTo(null);            // centre on screen
    }

    private void addRow(int row, String labelText, Component field, GridBagConstraints gc) {
        gc.gridy = row;
        gc.gridx = 0;
        add(new JLabel(labelText), gc);
        gc.gridx = 1;
        add(field, gc);
    }

    /** Delegation event model: the source (button) sends an ActionEvent to this listener. */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == clearBtn) {
            accNoField.setText("");
            nameField.setText("");
            balanceField.setText("");
            savingsRb.setSelected(true);
            return;
        }

        // createBtn was clicked
        String accText = accNoField.getText().trim();
        String name = nameField.getText().trim();
        String balText = balanceField.getText().trim();

        if (accText.isEmpty() || name.isEmpty() || balText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all the fields.",
                    "Missing details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            long accNo = Long.parseLong(accText);
            double balance = Double.parseDouble(balText);
            if (balance < 0) {
                throw new InvalidAmountException("Opening balance cannot be negative.");
            }

            Account account;
            if (currentRb.isSelected()) {
                account = new CurrentAccount(accNo, name, balance);
            } else {
                account = new SavingsAccount(accNo, name, balance);
            }

            new ATMFrame(account).setVisible(true);   // open the main ATM window
            dispose();                                // close this window
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Account number and balance must be valid numbers.",
                    "Invalid input", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidAmountException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Cannot create account", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * KeyListener (through the KeyAdapter helper class): blocks keys that are not digits.
     * keyTyped is called when a character key is typed; consume() cancels it.
     */
    static class NumericKeyFilter extends KeyAdapter {
        private final boolean allowDot;

        NumericKeyFilter(boolean allowDot) {
            this.allowDot = allowDot;
        }

        @Override
        public void keyTyped(KeyEvent e) {
            char c = e.getKeyChar();
            boolean ok = Character.isDigit(c)
                    || c == KeyEvent.VK_BACK_SPACE
                    || c == KeyEvent.VK_DELETE
                    || (allowDot && c == '.');
            if (!ok) {
                e.consume();
            }
        }
    }
}
