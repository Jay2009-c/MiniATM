package atm.gui;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import atm.model.Transaction;
import atm.service.AccountRepository;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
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
import javax.swing.Box;
import javax.swing.BoxLayout;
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
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;

/**
 * The ATM screen shown after a successful login.
 * Every successful deposit / withdrawal is saved to the customer's own file.
 *
 * Unit IV concepts used here
 * --------------------------
 * Components : JFrame, JPanel, JLabel, JTextField, JButton, JCheckBox, JComboBox,
 *              JTextArea, JTabbedPane, JScrollPane, JTable (custom cell renderer), JTree,
 *              JProgressBar, tool tips, JMenuBar/JMenu/JMenuItem (with a sub menu)
 * Layouts    : BorderLayout, FlowLayout, GridLayout (keypad), BoxLayout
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
    private final AccountRepository repository;

    // Header
    private final JLabel balanceLabel = new JLabel();
    private final JCheckBox showBalanceCb = new JCheckBox("Show balance", true);

    // Transactions tab
    private final JTextField amountField = new JTextField(10);
    private final JComboBox<String> quickCombo = new JComboBox<String>(
            new String[] {"Quick amount", "500", "1000", "2000", "5000", "10000"});
    private final RoundedButton depositBtn = new RoundedButton("Deposit", Theme.GREEN, Color.WHITE);
    private final RoundedButton withdrawBtn = new RoundedButton("Withdraw", Theme.RED, Color.WHITE);
    private final RoundedButton balanceBtn = new RoundedButton("Balance", Theme.NAVY, Color.WHITE);
    private final RoundedButton clearBtn = new RoundedButton("Clear", Theme.KEY, Theme.TEXT);

    // History + statement tabs
    private final DefaultTableModel tableModel;
    private final JTextArea statementArea = new JTextArea(12, 40);
    private final JTabbedPane tabs = new JTabbedPane();

    // Status bar
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel statusLabel = new JLabel("Welcome back, " );

    private boolean busy = false;

    public ATMFrame(Account account, AccountRepository repository) {
        super("Mini ATM");
        this.account = account;
        this.repository = repository;

        setSize(600, 740);
        setMinimumSize(new Dimension(560, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);   // we ask for confirmation instead
        setJMenuBar(buildMenuBar());
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG);

        setupButton(depositBtn, "DEPOSIT", "Add the amount to the account");
        setupButton(withdrawBtn, "WITHDRAW", "Take the amount out of the account");
        setupButton(balanceBtn, "BALANCE", "Show available balance");
        setupButton(clearBtn, "CLEAR", "Clear the amount (Esc also works)");

        // A JTable whose cells cannot be edited
        tableModel = new DefaultTableModel(
                new Object[] {"No.", "Date & time", "Type", "Amount (Rs.)", "Balance (Rs.)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        statementArea.setEditable(false);
        statementArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        statementArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        statusLabel.setText("Welcome back, " + account.getAccountHolderName());
        statusLabel.setFont(Theme.SMALL);
        statusLabel.setForeground(Theme.MUTED);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        registerListeners();
        refreshView();
        updateButtonState();
    }

    // ---------------------------------------------------------------- building the UI

    private JPanel buildHeader() {
        GradientPanel header = new GradientPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(14, 22, 18, 22));

        // Top row: brand on the left, Log out on the right
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.label("MINI ATM", Theme.SMALL_BOLD, new Color(255, 255, 255, 190)), BorderLayout.WEST);
        RoundedButton logoutBtn = new RoundedButton("Log out", new Color(255, 255, 255, 50), Color.WHITE);
        logoutBtn.setFont(Theme.SMALL_BOLD);
        logoutBtn.setBorder(new EmptyBorder(6, 14, 6, 14));
        setupButton(logoutBtn, "LOGOUT", "Save and return to the login screen");
        top.add(logoutBtn, BorderLayout.EAST);

        // Name + account line + balance, stacked
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel holder = Theme.label(account.getAccountHolderName(), new Font("SansSerif", Font.BOLD, 22), Color.WHITE);
        JLabel info = Theme.label(account.getAccountType() + "   |   A/c " + maskedAccountNo(),
                Theme.BASE, new Color(255, 255, 255, 200));
        JLabel caption = Theme.label("Available balance", Theme.SMALL, new Color(255, 255, 255, 190));

        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setToolTipText("Click to show / hide the balance");

        showBalanceCb.setOpaque(false);
        showBalanceCb.setForeground(Color.WHITE);
        showBalanceCb.setFont(Theme.SMALL);
        showBalanceCb.setFocusPainted(false);

        JPanel balanceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        balanceRow.setOpaque(false);
        balanceRow.add(balanceLabel);
        balanceRow.add(Box.createHorizontalStrut(18));
        balanceRow.add(showBalanceCb);

        for (JLabel l : new JLabel[] {holder, info, caption}) {
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        balanceRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(Box.createVerticalStrut(8));
        body.add(holder);
        body.add(Box.createVerticalStrut(2));
        body.add(info);
        body.add(Box.createVerticalStrut(18));
        body.add(caption);
        body.add(balanceRow);

        header.add(top, BorderLayout.NORTH);
        header.add(body, BorderLayout.CENTER);
        return header;
    }

    private String maskedAccountNo() {
        String s = Long.toString(account.getAccountNo());
        return (s.length() > 4) ? "\u2022\u2022\u2022\u2022" + s.substring(s.length() - 4) : s;
    }

    private JTabbedPane buildTabs() {
        tabs.setFont(Theme.BOLD);
        tabs.setBorder(new EmptyBorder(8, 10, 0, 10));
        tabs.addTab("Transactions", buildTransactionPanel());
        tabs.addTab("History", buildHistoryPanel());
        tabs.addTab("Statement", wrap(new JScrollPane(statementArea)));
        tabs.addTab("Account", wrap(new JScrollPane(buildInfoTree())));
        return tabs;
    }

    /** Gives a tab's content the same light padding. */
    private JPanel wrap(Component c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(14, 6, 10, 6));
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildTransactionPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Theme.BG);
        panel.setBorder(new EmptyBorder(14, 6, 10, 6));

        // Top: amount entry in a white card
        amountField.setFont(new Font("SansSerif", Font.BOLD, 26));
        amountField.setHorizontalAlignment(SwingConstants.RIGHT);
        Theme.styleField(amountField);
        amountField.setFont(new Font("SansSerif", Font.BOLD, 26));
        amountField.setToolTipText("Type or use the keypad. Only digits and '.' are allowed");
        quickCombo.setToolTipText("Pick a common amount");
        quickCombo.setPreferredSize(new Dimension(150, 40));

        JPanel amountRow = new JPanel(new BorderLayout(10, 0));
        amountRow.setOpaque(false);
        amountRow.add(amountField, BorderLayout.CENTER);
        amountRow.add(quickCombo, BorderLayout.EAST);

        JPanel top = Theme.card();
        top.setLayout(new BorderLayout(0, 6));
        top.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(14, 16, 16, 16)));
        top.add(Theme.label("Enter amount (Rs.)", Theme.SMALL_BOLD, Theme.MUTED), BorderLayout.NORTH);
        top.add(amountRow, BorderLayout.CENTER);

        // Centre: keypad (GridLayout 4 x 3)
        JPanel keypad = new JPanel(new GridLayout(4, 3, 10, 10));
        keypad.setOpaque(false);
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "<"};
        for (int i = 0; i < keys.length; i++) {
            String k = keys[i];
            RoundedButton b = new RoundedButton(k, Theme.KEY, Theme.TEXT);
            b.setFont(new Font("SansSerif", Font.BOLD, 22));
            setupButton(b, k.equals("<") ? "BACK" : k, k.equals("<") ? "Backspace" : "Key " + k);
            keypad.add(b);
        }

        // Bottom: action buttons (GridLayout 1 x 4)
        JPanel actions = new JPanel(new GridLayout(1, 4, 10, 0));
        actions.setOpaque(false);
        actions.setPreferredSize(new Dimension(100, 48));
        actions.add(depositBtn);
        actions.add(withdrawBtn);
        actions.add(balanceBtn);
        actions.add(clearBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(keypad, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildHistoryPanel() {
        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setFont(Theme.BASE);
        table.getTableHeader().setFont(Theme.SMALL_BOLD);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new HistoryRenderer());
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        return wrap(scroll);
    }

    private JTree buildInfoTree() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Mini ATM");
        DefaultMutableTreeNode acc = new DefaultMutableTreeNode(account.getAccountType());
        acc.add(new DefaultMutableTreeNode("Account no: " + account.getAccountNo()));
        acc.add(new DefaultMutableTreeNode("Holder: " + account.getAccountHolderName()));
        acc.add(new DefaultMutableTreeNode("Minimum balance: Rs. " + account.getMinimumBalance()));
        root.add(acc);

        JTree tree = new JTree(root);
        tree.setFont(Theme.BASE);
        tree.setRowHeight(26);
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
        return tree;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1), new EmptyBorder(6, 16, 6, 16)));
        progressBar.setPreferredSize(new Dimension(140, 12));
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
        fileMenu.add(makeMenuItem("Log out", "LOGOUT"));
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

    private void setupButton(RoundedButton b, String command, String tip) {
        b.setActionCommand(command);
        b.setToolTipText(tip);
        b.addActionListener(this);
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

        // MouseListener: click toggles the balance, hover tints it
        balanceLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showBalanceCb.setSelected(!showBalanceCb.isSelected());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                balanceLabel.setForeground(new Color(0xBF, 0xDB, 0xFE));
                balanceLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                balanceLabel.setForeground(Color.WHITE);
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
            case "LOGOUT":
                logout();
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
            } else {
                account.withdraw(amount);
            }
            amountField.setText("");
            boolean saved = saveAccount();           // the new record goes to the customer's file
            statusLabel.setText((isDeposit ? "Deposited Rs. " : "Withdrew Rs. ") + amount
                    + (saved ? "  (saved)" : ""));
            JOptionPane.showMessageDialog(this,
                    isDeposit ? "Rs. " + amount + " deposited successfully."
                              : "Please collect your cash: Rs. " + amount,
                    isDeposit ? "Deposit" : "Withdraw", JOptionPane.INFORMATION_MESSAGE);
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

    /** Writes the customer file. Returns false (after telling the user) if saving failed. */
    private boolean saveAccount() {
        try {
            repository.save(account);
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "The transaction was done but could not be saved:\n" + ex.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Re-draws the balance, the history table and the mini statement. */
    private void refreshView() {
        if (showBalanceCb.isSelected()) {
            balanceLabel.setText("Rs. " + String.format("%.2f", account.getBalance()));
        } else {
            balanceLabel.setText("Rs. ******");
        }

        // Newest transaction first
        tableModel.setRowCount(0);
        Vector<Transaction> history = account.getHistory();
        for (int i = history.size() - 1; i >= 0; i--) {
            Transaction t = history.get(i);
            tableModel.addRow(new Object[] {
                Integer.valueOf(i + 1), t.getDisplayTime(), t.getType(),
                formatAmount(t), String.format("%.2f", t.getBalanceAfter())});
        }

        statementArea.setText(account.getMiniStatement(10));
        statementArea.setCaretPosition(0);
    }

    private static String formatAmount(Transaction t) {
        if (t.getType().equals(Transaction.DEPOSIT)) {
            return String.format("+%.2f", t.getAmount());
        } else if (t.getType().equals(Transaction.WITHDRAWAL)) {
            return String.format("-%.2f", t.getAmount());
        }
        return String.format("%.2f", t.getAmount());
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

    private void logout() {
        if (busy) {
            return;
        }
        saveAccount();
        new LoginFrame(repository).setVisible(true);
        dispose();
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to exit the ATM?",
                "Exit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            saveAccount();
            dispose();
            System.exit(0);
        }
    }

    /** Draws the history table: striped rows, right-aligned numbers, green / red amounts. */
    private static class HistoryRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, false, row, column);
            c.setOpaque(true);
            c.setBorder(new EmptyBorder(0, 10, 0, 10));
            c.setHorizontalAlignment(column >= 3 ? SwingConstants.RIGHT
                    : (column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT));

            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF6, 0xF8, 0xFC));
                c.setForeground(Theme.TEXT);
                String type = String.valueOf(table.getValueAt(row, 2));
                if (column == 2 || column == 3) {
                    if (type.equals(Transaction.DEPOSIT)) {
                        c.setForeground(Theme.GREEN);
                    } else if (type.equals(Transaction.WITHDRAWAL)) {
                        c.setForeground(Theme.RED);
                    } else {
                        c.setForeground(Theme.MUTED);
                    }
                }
            }
            return c;
        }
    }
}
