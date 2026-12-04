package atm.gui;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import atm.service.CustomerStore;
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

/** Main ATM workspace for an authenticated customer. */
public class ATMFrame extends JFrame implements ActionListener {

    private final Account account;
    private final CustomerStore store;

    private final JLabel balanceLabel = new JLabel();
    private final JCheckBox showBalanceCb = new JCheckBox("Show balance", true);
    private final Color defaultLabelColor = UITheme.ACCENT_DARK;

    private final JTextField amountField = new JTextField(12);
    private final JComboBox<String> quickCombo = new JComboBox<String>(
            new String[] {"Quick amount", "500", "1000", "2000", "5000", "10000"});
    private final JButton depositBtn;
    private final JButton withdrawBtn;
    private final JButton balanceBtn;
    private final JButton clearBtn;

    private final DefaultTableModel tableModel;
    private final JTextArea statementArea = new JTextArea(12, 30);
    private final JTabbedPane tabs = new JTabbedPane();
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel statusLabel = new JLabel("Ready");
    private boolean busy = false;

    public ATMFrame(Account account, CustomerStore store) {
        super("Mini ATM | Customer dashboard");
        this.account = account;
        this.store = store;

        setSize(790, 650);
        setMinimumSize(new java.awt.Dimension(680, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setJMenuBar(buildMenuBar());
        setLayout(new BorderLayout(0, 8));

        depositBtn = makeButton("Deposit", "DEPOSIT", "Add money to your account", true);
        withdrawBtn = makeButton("Withdraw", "WITHDRAW", "Withdraw money from your account", true);
        balanceBtn = makeButton("Balance", "BALANCE", "Show available balance", false);
        clearBtn = makeButton("Clear", "CLEAR", "Clear the amount", false);

        tableModel = new DefaultTableModel(new Object[] {"No.", "Date, time and transaction details"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        statementArea.setEditable(false);
        statementArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        statementArea.setBackground(UITheme.CARD);
        statementArea.setForeground(UITheme.INK);
        statementArea.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        registerListeners();
        refreshView();
        updateButtonState();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setBackground(UITheme.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(14, 20, 12, 20)));

        JPanel identity = new JPanel(new GridLayout(2, 1, 0, 5));
        identity.setOpaque(false);
        JLabel eyebrow = new JLabel("CUSTOMER DASHBOARD  /  " + account.getAccountType().toUpperCase());
        eyebrow.setFont(UITheme.font(10, Font.BOLD));
        eyebrow.setForeground(UITheme.ACCENT_DARK);
        JLabel info = new JLabel(account.getAccountHolderName() + "    •    A/c " + account.getAccountNo());
        info.setFont(UITheme.font(16, Font.BOLD));
        info.setForeground(UITheme.INK);
        identity.add(eyebrow);
        identity.add(info);

        JPanel balance = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        balance.setOpaque(false);
        balanceLabel.setFont(UITheme.font(23, Font.BOLD));
        balanceLabel.setForeground(defaultLabelColor);
        balanceLabel.setToolTipText("Click to show or hide the balance");
        showBalanceCb.setOpaque(false);
        showBalanceCb.setFont(UITheme.font(11, Font.PLAIN));
        balance.add(balanceLabel);
        balance.add(showBalanceCb);

        header.add(identity, BorderLayout.CENTER);
        header.add(balance, BorderLayout.EAST);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(12, 14, 2, 14),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER),
                        BorderFactory.createEmptyBorder(14, 20, 12, 20))));
        return header;
    }

    private JTabbedPane buildTabs() {
        tabs.setFont(UITheme.font(12, Font.BOLD));
        tabs.setBackground(UITheme.BACKGROUND);
        tabs.addTab("  Transactions  ", buildTransactionPanel());

        JTable historyTable = new JTable(tableModel);
        historyTable.setRowHeight(28);
        historyTable.setFont(UITheme.font(12, Font.PLAIN));
        historyTable.setForeground(UITheme.INK);
        historyTable.setBackground(UITheme.CARD);
        historyTable.setGridColor(UITheme.BORDER);
        historyTable.setShowVerticalLines(false);
        historyTable.getTableHeader().setFont(UITheme.font(12, Font.BOLD));
        historyTable.getTableHeader().setBackground(UITheme.SOFT);
        historyTable.getTableHeader().setForeground(UITheme.INK);
        historyTable.getColumnModel().getColumn(0).setMaxWidth(55);
        tabs.addTab("  History  ", new JScrollPane(historyTable));
        tabs.addTab("  Mini statement  ", new JScrollPane(statementArea));
        tabs.addTab("  Account info  ", new JScrollPane(buildInfoTree()));
        return tabs;
    }

    private JPanel buildTransactionPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 14));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel amountCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        amountCard.setBackground(UITheme.CARD);
        amountCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JLabel amountLabel = new JLabel("Amount  (Rs.)");
        amountLabel.setFont(UITheme.font(12, Font.BOLD));
        amountLabel.setForeground(UITheme.MUTED);
        amountCard.add(amountLabel);
        UITheme.styleField(amountField);
        amountField.setColumns(13);
        amountField.setToolTipText("Type an amount or use the keypad below");
        amountCard.add(amountField);
        quickCombo.setFont(UITheme.font(12, Font.PLAIN));
        quickCombo.setToolTipText("Choose a quick amount");
        amountCard.add(quickCombo);

        JPanel keypadCard = new JPanel(new BorderLayout(0, 10));
        keypadCard.setBackground(UITheme.CARD);
        keypadCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        JLabel keypadTitle = new JLabel("Enter transaction amount");
        keypadTitle.setFont(UITheme.font(13, Font.BOLD));
        keypadTitle.setForeground(UITheme.INK);
        keypadCard.add(keypadTitle, BorderLayout.NORTH);

        JPanel keypad = new JPanel(new GridLayout(4, 3, 8, 8));
        keypad.setOpaque(false);
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "⌫"};
        for (String key : keys) {
            JButton button = makeButton(key, key.equals("⌫") ? "BACK" : key,
                    key.equals("⌫") ? "Backspace" : "Key " + key, false);
            button.setFont(UITheme.font(17, Font.BOLD));
            button.setPreferredSize(new java.awt.Dimension(70, 44));
            keypad.add(button);
        }
        keypadCard.add(keypad, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 4, 8, 0));
        actions.setOpaque(false);
        actions.add(depositBtn);
        actions.add(withdrawBtn);
        actions.add(balanceBtn);
        actions.add(clearBtn);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(keypadCard, BorderLayout.CENTER);
        center.add(actions, BorderLayout.SOUTH);

        panel.add(amountCard, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JTree buildInfoTree() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Mini ATM customer profile");
        DefaultMutableTreeNode acc = new DefaultMutableTreeNode(account.getAccountType());
        acc.add(new DefaultMutableTreeNode("Account number: " + account.getAccountNo()));
        acc.add(new DefaultMutableTreeNode("Holder: " + account.getAccountHolderName()));
        acc.add(new DefaultMutableTreeNode("Minimum balance: Rs. " + account.getMinimumBalance()));
        acc.add(new DefaultMutableTreeNode("Transactions recorded: " + account.getHistory().size()));
        root.add(acc);
        JTree tree = new JTree(root);
        tree.setBackground(UITheme.CARD);
        tree.setFont(UITheme.font(12, Font.PLAIN));
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
        return tree;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(UITheme.BACKGROUND);
        bar.setBorder(BorderFactory.createEmptyBorder(3, 20, 12, 20));
        statusLabel.setFont(UITheme.font(11, Font.PLAIN));
        statusLabel.setForeground(UITheme.MUTED);
        progressBar.setPreferredSize(new java.awt.Dimension(130, 9));
        progressBar.setStringPainted(false);
        progressBar.setForeground(UITheme.ACCENT);
        bar.add(statusLabel, BorderLayout.CENTER);
        bar.add(progressBar, BorderLayout.EAST);
        return bar;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        JMenu exportMenu = new JMenu("Export");
        exportMenu.add(makeMenuItem("Statement as text file...", "EXPORT"));
        fileMenu.add(exportMenu);
        fileMenu.addSeparator();
        fileMenu.add(makeMenuItem("Exit", "EXIT"));

        JMenu accountMenu = new JMenu("Account");
        accountMenu.setMnemonic(KeyEvent.VK_A);
        accountMenu.add(makeMenuItem("Check balance", "BALANCE"));
        accountMenu.add(makeMenuItem("Mini statement", "STATEMENT"));
        accountMenu.addSeparator();
        accountMenu.add(makeMenuItem("Sign out", "LOGOUT"));

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);
        helpMenu.add(makeMenuItem("About", "ABOUT"));
        bar.add(fileMenu);
        bar.add(accountMenu);
        bar.add(helpMenu);
        return bar;
    }

    private JButton makeButton(String text, String command, String tip, boolean primary) {
        JButton button = new JButton(text);
        button.setActionCommand(command);
        button.setToolTipText(tip);
        UITheme.styleButton(button, primary);
        button.addActionListener(this);
        return button;
    }

    private JMenuItem makeMenuItem(String text, String command) {
        JMenuItem item = new JMenuItem(text);
        item.setActionCommand(command);
        item.addActionListener(this);
        return item;
    }

    private void registerListeners() {
        showBalanceCb.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent event) {
                refreshView();
            }
        });

        quickCombo.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent event) {
                if (event.getStateChange() == ItemEvent.SELECTED && quickCombo.getSelectedIndex() > 0) {
                    amountField.setText((String) quickCombo.getSelectedItem());
                }
            }
        });

        amountField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent event) {
                char c = event.getKeyChar();
                boolean valid = Character.isDigit(c) || c == KeyEvent.VK_BACK_SPACE
                        || c == KeyEvent.VK_DELETE
                        || (c == '.' && amountField.getText().indexOf('.') == -1);
                if (!valid) {
                    event.consume();
                }
            }
            @Override
            public void keyPressed(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    amountField.setText("");
                }
            }
        });

        amountField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { updateButtonState(); }
            @Override public void removeUpdate(DocumentEvent event) { updateButtonState(); }
            @Override public void changedUpdate(DocumentEvent event) { updateButtonState(); }
        });

        balanceLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                showBalanceCb.setSelected(!showBalanceCb.isSelected());
            }
            @Override
            public void mouseEntered(MouseEvent event) {
                balanceLabel.setForeground(UITheme.ACCENT);
                balanceLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(MouseEvent event) {
                balanceLabel.setForeground(defaultLabelColor);
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                confirmExit();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        String command = event.getActionCommand();
        switch (command) {
            case "DEPOSIT":
                process(true);
                break;
            case "WITHDRAW":
                process(false);
                break;
            case "BALANCE":
                JOptionPane.showMessageDialog(this,
                        "Available balance: Rs. " + String.format("%.2f", account.getBalance()),
                        "Account balance", JOptionPane.INFORMATION_MESSAGE);
                break;
            case "CLEAR":
                amountField.setText("");
                break;
            case "BACK":
                String current = amountField.getText();
                if (!current.isEmpty()) {
                    amountField.setText(current.substring(0, current.length() - 1));
                }
                break;
            case "STATEMENT":
                tabs.setSelectedIndex(2);
                break;
            case "EXPORT":
                exportStatement();
                break;
            case "LOGOUT":
                signOut();
                break;
            case "EXIT":
                confirmExit();
                break;
            case "ABOUT":
                JOptionPane.showMessageDialog(this,
                        "Mini ATM\nJava Programming micro project",
                        "About Mini ATM", JOptionPane.INFORMATION_MESSAGE);
                break;
            default:
                appendKey(command);
        }
    }

    private void appendKey(String key) {
        String text = amountField.getText();
        if (text.length() >= 12 || (key.equals(".") && text.indexOf('.') != -1)) {
            return;
        }
        amountField.setText(text + key);
    }

    private Double parseAmount() {
        try {
            return Double.valueOf(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void process(final boolean isDeposit) {
        final Double amount = parseAmount();
        if (amount == null || !Double.isFinite(amount.doubleValue()) || amount.doubleValue() <= 0) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount greater than zero.",
                    "Invalid amount", JOptionPane.ERROR_MESSAGE);
            return;
        }

        busy = true;
        updateButtonState();
        progressBar.setValue(0);
        statusLabel.setText(isDeposit ? "Processing deposit..." : "Processing withdrawal...");

        final Timer timer = new Timer(55, null);
        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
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
            // Save after each successful operation so a later app run restores the latest state.
            store.saveAccount(account);
            statusLabel.setText((isDeposit ? "Deposit" : "Withdrawal") + " saved successfully");
            JOptionPane.showMessageDialog(this,
                    isDeposit ? "Rs. " + String.format("%.2f", amount) + " deposited successfully."
                            : "Please collect your cash: Rs. " + String.format("%.2f", amount),
                    isDeposit ? "Deposit complete" : "Withdrawal complete",
                    JOptionPane.INFORMATION_MESSAGE);
            amountField.setText("");
        } catch (InvalidAmountException ex) {
            statusLabel.setText("Transaction declined");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid amount",
                    JOptionPane.ERROR_MESSAGE);
        } catch (InsufficientBalanceException ex) {
            statusLabel.setText("Transaction declined");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Insufficient balance",
                    JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            statusLabel.setText("Database save failed");
            JOptionPane.showMessageDialog(this,
                    "The transaction changed the in-memory balance, but it could not be saved.\n"
                            + "Do not close the application until the storage issue is resolved.\n\n"
                            + ex.getMessage(),
                    "Could not save transaction", JOptionPane.ERROR_MESSAGE);
        } finally {
            busy = false;
            progressBar.setValue(0);
            refreshView();
            updateButtonState();
        }
    }

    private void refreshView() {
        balanceLabel.setText(showBalanceCb.isSelected()
                ? "Rs. " + String.format("%,.2f", account.getBalance()) : "Rs. ••••••");
        tableModel.setRowCount(0);
        Vector<String> history = account.getHistory();
        for (int i = 0; i < history.size(); i++) {
            tableModel.addRow(new Object[] {Integer.valueOf(i + 1), history.get(i)});
        }
        statementArea.setText(account.getMiniStatement(10));
        statementArea.setCaretPosition(0);
    }

    private void updateButtonState() {
        boolean hasText = !amountField.getText().trim().isEmpty();
        depositBtn.setEnabled(hasText && !busy);
        withdrawBtn.setEnabled(hasText && !busy);
        balanceBtn.setEnabled(!busy);
        clearBtn.setEnabled(!busy);
    }

    private void exportStatement() {
        FileDialog dialog = new FileDialog(this, "Save statement", FileDialog.SAVE);
        dialog.setFile("statement_" + account.getAccountNo() + ".txt");
        dialog.setVisible(true);
        if (dialog.getFile() == null) {
            return;
        }

        File file = new File(dialog.getDirectory(), dialog.getFile());
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println(account.getMiniStatement(account.getHistory().size()));
            statusLabel.setText("Statement exported: " + file.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save file: " + ex.getMessage(),
                    "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void signOut() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Sign out of account " + account.getAccountNo() + "?",
                "Sign out", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            new CreateAccountFrame(store).setVisible(true);
            dispose();
        }
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to exit the ATM?",
                "Exit Mini ATM", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
