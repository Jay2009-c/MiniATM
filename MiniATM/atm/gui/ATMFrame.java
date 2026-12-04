package atm.gui;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;

/**
 * Window 2: the ATM screen.
 *
 * Unit IV concepts used here
 * --------------------------
 * Components : JFrame, JPanel, JLabel, JTextField, JButton, JCheckBox, JComboBox,
 *              JTextArea, JTabbedPane, JScrollPane, JTable, JTree, JProgressBar,
 *              tool tips, JMenuBar/JMenu/JMenuItem (with a sub menu)
 * Layouts    : BorderLayout, FlowLayout, GridLayout (keypad)
 * AWT        : FileDialog (export statement)
 * Events     : ActionListener (buttons, menu items, Timer)
 *              ItemListener     (JCheckBox, JComboBox)
 *              KeyListener      (amount field, via KeyAdapter)
 *              MouseListener    (balance label, via MouseAdapter)
 *              DocumentListener (text change in the amount field)
 *              WindowListener   (confirm before closing, via WindowAdapter)
 */
public class ATMFrame extends JFrame implements ActionListener {

    private final Account account;

    // Header
    private final JLabel balanceLabel = new JLabel();
    private final JCheckBox showBalanceCb = new JCheckBox("Show balance", true);
    private final Color defaultLabelColor;

    // Transactions tab
    private final JTextField amountField = new JTextField(12);
    private final JComboBox<String> quickCombo = new JComboBox<String>(
            new String[] {"Quick amount", "500", "1000", "2000", "5000", "10000"});
    private final JButton depositBtn;
    private final JButton withdrawBtn;
    private final JButton balanceBtn;
    private final JButton clearBtn;

    // History + statement tabs
    private final DefaultTableModel tableModel;
    private final JTextArea statementArea = new JTextArea(12, 30);
    private final JTabbedPane tabs = new JTabbedPane();

    // Status bar
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel statusLabel = new JLabel("Ready");

    private boolean busy = false;

    public ATMFrame(Account account) {
        super("Mini ATM");
        this.account = account;

        setSize(520, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);   // we ask for confirmation instead
        setJMenuBar(buildMenuBar());
        setLayout(new BorderLayout());

        // Buttons (created by a helper so every button gets a command + tool tip)
        depositBtn = makeButton("Deposit", "DEPOSIT", "Add the amount to the account");
        withdrawBtn = makeButton("Withdraw", "WITHDRAW", "Take the amount out of the account");
        balanceBtn = makeButton("Balance", "BALANCE", "Show available balance");
        clearBtn = makeButton("Clear", "CLEAR", "Clear the amount (Esc also works)");

        // A JTable whose cells cannot be edited
        tableModel = new DefaultTableModel(new Object[] {"No.", "Transaction"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        statementArea.setEditable(false);
        statementArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        defaultLabelColor = balanceLabel.getForeground();

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        registerListeners();
        refreshView();
        updateButtonState();
    }

    // ---------------------------------------------------------------- building the UI

    private JPanel buildHeader() {
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));

        JLabel info = new JLabel(account.getAccountType() + "  |  "
                + account.getAccountHolderName() + "  |  A/c " + account.getAccountNo());
        info.setFont(new Font("SansSerif", Font.BOLD, 14));

        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        balanceLabel.setToolTipText("Click to show / hide the balance");

        JPanel balanceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        balanceRow.add(balanceLabel);
        balanceRow.add(javax.swing.Box.createHorizontalStrut(15));
        balanceRow.add(showBalanceCb);

        header.add(info);
        header.add(balanceRow);
        return header;
    }

    private JTabbedPane buildTabs() {
        tabs.addTab("Transactions", buildTransactionPanel());
        JTable historyTable = new JTable(tableModel);
        historyTable.getColumnModel().getColumn(0).setMaxWidth(50);   // narrow "No." column
        tabs.addTab("History", new JScrollPane(historyTable));
        tabs.addTab("Mini Statement", new JScrollPane(statementArea));
        tabs.addTab("Account Info", new JScrollPane(buildInfoTree()));
        return tabs;
    }

    private JPanel buildTransactionPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: amount entry (FlowLayout)
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Amount (Rs.):"));
        top.add(amountField);
        top.add(quickCombo);
        amountField.setToolTipText("Type or use the keypad. Only digits and '.' are allowed");
        quickCombo.setToolTipText("Pick a common amount");

        // Centre: keypad (GridLayout 4 x 3)
        JPanel keypad = new JPanel(new GridLayout(4, 3, 5, 5));
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "<"};
        for (int i = 0; i < keys.length; i++) {
            String k = keys[i];
            String command = k.equals("<") ? "BACK" : k;
            JButton b = makeButton(k, command, k.equals("<") ? "Backspace" : "Key " + k);
            b.setFont(new Font("SansSerif", Font.BOLD, 18));
            keypad.add(b);
        }

        // Bottom: action buttons (GridLayout 1 x 4)
        JPanel actions = new JPanel(new GridLayout(1, 4, 6, 0));
        actions.add(depositBtn);
        actions.add(withdrawBtn);
        actions.add(balanceBtn);
        actions.add(clearBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(keypad, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JTree buildInfoTree() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Mini ATM");
        DefaultMutableTreeNode acc = new DefaultMutableTreeNode(account.getAccountType());
        acc.add(new DefaultMutableTreeNode("Account no: " + account.getAccountNo()));
        acc.add(new DefaultMutableTreeNode("Holder: " + account.getAccountHolderName()));
        acc.add(new DefaultMutableTreeNode("Minimum balance: Rs. " + account.getMinimumBalance()));
        root.add(acc);

        JTree tree = new JTree(root);
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
        return tree;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
        bar.add(statusLabel, BorderLayout.CENTER);
        bar.add(progressBar, BorderLayout.EAST);
        return bar;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        JMenu exportMenu = new JMenu("Export");                    // sub menu
        exportMenu.add(makeMenuItem("Statement as text file...", "EXPORT"));
        fileMenu.add(exportMenu);
        fileMenu.addSeparator();
        fileMenu.add(makeMenuItem("Exit", "EXIT"));

        JMenu accountMenu = new JMenu("Account");
        accountMenu.setMnemonic(KeyEvent.VK_A);
        accountMenu.add(makeMenuItem("Check Balance", "BALANCE"));
        accountMenu.add(makeMenuItem("Mini Statement", "STATEMENT"));

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);
        helpMenu.add(makeMenuItem("About", "ABOUT"));

        bar.add(fileMenu);
        bar.add(accountMenu);
        bar.add(helpMenu);
        return bar;
    }

    private JButton makeButton(String text, String command, String tip) {
        JButton b = new JButton(text);
        b.setActionCommand(command);
        b.setToolTipText(tip);
        b.addActionListener(this);
        return b;
    }

    private JMenuItem makeMenuItem(String text, String command) {
        JMenuItem item = new JMenuItem(text);
        item.setActionCommand(command);
        item.addActionListener(this);
        return item;
    }

    // ---------------------------------------------------------------- event handling

    private void registerListeners() {

        // ItemListener: fires when the check box is ticked / unticked
        showBalanceCb.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                refreshView();
            }
        });

        // ItemListener on the combo box (called for both deselect and select)
        quickCombo.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && quickCombo.getSelectedIndex() > 0) {
                    amountField.setText((String) quickCombo.getSelectedItem());
                }
            }
        });

        // KeyListener: digits and one '.' only; Esc clears the field
        amountField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                boolean isDot = (c == '.');
                boolean ok = Character.isDigit(c)
                        || c == KeyEvent.VK_BACK_SPACE
                        || c == KeyEvent.VK_DELETE
                        || (isDot && amountField.getText().indexOf('.') == -1);
                if (!ok) {
                    e.consume();
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    amountField.setText("");
                }
            }
        });

        // "Text event" for Swing: a DocumentListener reports every change in the text
        amountField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateButtonState();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateButtonState();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateButtonState();
            }
        });

        // MouseListener: click toggles the balance, hover highlights it
        balanceLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showBalanceCb.setSelected(!showBalanceCb.isSelected());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                balanceLabel.setForeground(new Color(0, 102, 204));
                balanceLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                balanceLabel.setForeground(defaultLabelColor);
            }
        });

        // WindowListener: ask before closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
    }

    /** One actionPerformed for every button and menu item; the action command tells them apart. */
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        switch (cmd) {
            case "DEPOSIT":
                process(true);
                break;
            case "WITHDRAW":
                process(false);
                break;
            case "BALANCE":
                JOptionPane.showMessageDialog(this,
                        "Available balance: Rs. " + String.format("%.2f", account.getBalance()),
                        "Balance", JOptionPane.INFORMATION_MESSAGE);
                break;
            case "CLEAR":
                amountField.setText("");
                break;
            case "BACK":
                String text = amountField.getText();
                if (!text.isEmpty()) {
                    amountField.setText(text.substring(0, text.length() - 1));
                }
                break;
            case "STATEMENT":
                tabs.setSelectedIndex(2);
                break;
            case "EXPORT":
                exportStatement();
                break;
            case "EXIT":
                confirmExit();
                break;
            case "ABOUT":
                JOptionPane.showMessageDialog(this,
                        "Mini ATM\nJava Programming (314317) micro project",
                        "About", JOptionPane.INFORMATION_MESSAGE);
                break;
            default:
                appendKey(cmd);      // keypad digits and '.'
        }
    }

    // ---------------------------------------------------------------- actions

    private void appendKey(String key) {
        String text = amountField.getText();
        if (text.length() >= 10) {
            return;
        }
        if (key.equals(".") && text.indexOf('.') != -1) {
            return;
        }
        amountField.setText(text + key);
    }

    /** Wrapper class Double lets us return null for "not a number". */
    private Double parseAmount() {
        try {
            return Double.valueOf(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Shows a short progress animation with a javax.swing.Timer (it fires ActionEvents on the
     * event thread, so the window never freezes), then performs the transaction.
     */
    private void process(final boolean isDeposit) {
        final Double amount = parseAmount();
        if (amount == null) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount.",
                    "Invalid amount", JOptionPane.ERROR_MESSAGE);
            return;
        }

        busy = true;
        updateButtonState();
        progressBar.setValue(0);
        statusLabel.setText(isDeposit ? "Depositing..." : "Withdrawing...");

        final Timer timer = new Timer(60, null);
        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int value = progressBar.getValue() + 20;
                progressBar.setValue(value);
                if (value >= 100) {
                    timer.stop();
                    completeTransaction(isDeposit, amount.doubleValue());
                }
            }
        });
        timer.start();
    }

    private void completeTransaction(boolean isDeposit, double amount) {
        try {
            if (isDeposit) {
                account.deposit(amount);
                statusLabel.setText("Deposited Rs. " + amount);
                JOptionPane.showMessageDialog(this, "Rs. " + amount + " deposited successfully.",
                        "Deposit", JOptionPane.INFORMATION_MESSAGE);
            } else {
                account.withdraw(amount);
                statusLabel.setText("Withdrew Rs. " + amount);
                JOptionPane.showMessageDialog(this, "Please collect your cash: Rs. " + amount,
                        "Withdraw", JOptionPane.INFORMATION_MESSAGE);
            }
            amountField.setText("");
        } catch (InvalidAmountException ex) {
            statusLabel.setText("Transaction failed");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid amount", JOptionPane.ERROR_MESSAGE);
        } catch (InsufficientBalanceException ex) {
            statusLabel.setText("Transaction declined");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Declined", JOptionPane.WARNING_MESSAGE);
        } finally {
            busy = false;
            progressBar.setValue(0);
            refreshView();
            updateButtonState();
        }
    }

    /** Re-draws the balance, the history table and the mini statement. */
    private void refreshView() {
        if (showBalanceCb.isSelected()) {
            balanceLabel.setText("Rs. " + String.format("%.2f", account.getBalance()));
        } else {
            balanceLabel.setText("Rs. ******");
        }

        tableModel.setRowCount(0);
        Vector<String> history = account.getHistory();
        for (int i = 0; i < history.size(); i++) {
            tableModel.addRow(new Object[] {Integer.valueOf(i + 1), history.get(i)});
        }

        statementArea.setText(account.getMiniStatement(10));
        statementArea.setCaretPosition(0);
    }

    /** Deposit / Withdraw are enabled only when there is text in the amount box. */
    private void updateButtonState() {
        boolean hasText = !amountField.getText().trim().isEmpty();
        depositBtn.setEnabled(hasText && !busy);
        withdrawBtn.setEnabled(hasText && !busy);
        balanceBtn.setEnabled(!busy);
        clearBtn.setEnabled(!busy);
    }

    /** AWT FileDialog: lets the user choose where to save the statement. */
    private void exportStatement() {
        FileDialog dialog = new FileDialog(this, "Save statement", FileDialog.SAVE);
        dialog.setFile("statement_" + account.getAccountNo() + ".txt");
        dialog.setVisible(true);                          // blocks until the user closes it

        if (dialog.getFile() == null) {
            return;                                       // user cancelled
        }

        File file = new File(dialog.getDirectory(), dialog.getFile());
        PrintWriter writer = null;
        try {
            writer = new PrintWriter(new FileWriter(file));
            writer.println(account.getMiniStatement(account.getHistory().size()));
            statusLabel.setText("Statement saved: " + file.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save file: " + ex.getMessage(),
                    "Export failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to exit the ATM?",
                "Exit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
