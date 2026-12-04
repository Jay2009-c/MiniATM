package atm.model;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Vector;

/**
 * Abstract base class for all accounts.
 * The transaction log is retained by CustomerStore between application runs.
 */
public abstract class Account implements BankOperations {

    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final long accountNo;
    private final String accountHolderName;
    protected double balance;
    private final Vector<String> history;
    private static int totalAccounts = 0;

    public Account(long accountNo, String accountHolderName, double balance) {
        this(accountNo, accountHolderName, balance, null);
    }

    /** Restores an account with its existing transaction history. */
    protected Account(long accountNo, String accountHolderName, double balance,
            Vector<String> savedHistory) {
        if (accountNo <= 0) {
            throw new IllegalArgumentException("Account number must be greater than zero.");
        }
        if (accountHolderName == null || accountHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name is required.");
        }
        this.accountNo = accountNo;
        this.accountHolderName = accountHolderName.trim();
        this.balance = balance;
        this.history = savedHistory == null ? new Vector<String>() : new Vector<String>(savedHistory);
        if (savedHistory == null || savedHistory.isEmpty()) {
            record("ACCOUNT OPENED", balance);
        }
        totalAccounts++;
    }

    public Account(long accountNo, String accountHolderName) {
        this(accountNo, accountHolderName, 0.0);
    }

    public abstract String getAccountType();
    public abstract double getMinimumBalance();

    @Override
    public synchronized void deposit(double amount) throws InvalidAmountException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        balance += amount;
        record("DEPOSIT", amount);
    }

    @Override
    public synchronized void withdraw(double amount)
            throws InvalidAmountException, InsufficientBalanceException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        double available = balance - getMinimumBalance();
        if (amount > available) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. You can withdraw at most Rs. " + available,
                    amount - available);
        }
        balance -= amount;
        record("WITHDRAWAL", amount);
    }

    private void record(String type, double amount) {
        String line = LocalDateTime.now().format(TIMESTAMP)
                + " | " + type
                + " | Amount: Rs. " + String.format("%.2f", amount)
                + " | Balance: Rs. " + String.format("%.2f", balance);
        history.add(line);
    }

    @Override
    public final synchronized double getBalance() {
        return balance;
    }

    public long getAccountNo() {
        return accountNo;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public synchronized Vector<String> getHistory() {
        return new Vector<String>(history);
    }

    public static int getTotalAccounts() {
        return totalAccounts;
    }

    public synchronized String getMiniStatement(int lastN) {
        StringBuffer sb = new StringBuffer();
        sb.append("MINI ATM  |  ACCOUNT STATEMENT\n");
        sb.append("Account No : ").append(accountNo).append('\n');
        sb.append("Holder     : ").append(accountHolderName).append('\n');
        sb.append("Type       : ").append(getAccountType()).append('\n');
        sb.append("------------------------------------------------------------\n");
        int start = Math.max(0, history.size() - Math.max(0, lastN));
        for (int i = start; i < history.size(); i++) {
            sb.append(i + 1).append(". ").append(history.get(i)).append('\n');
        }
        sb.append("------------------------------------------------------------\n");
        sb.append("Available balance: Rs. ").append(String.format("%.2f", getBalance()));
        return sb.toString();
    }

    @Override
    public synchronized String toString() {
        return getAccountType() + " [" + accountNo + ", " + accountHolderName
                + ", Rs. " + String.format("%.2f", balance) + "]";
    }
}
