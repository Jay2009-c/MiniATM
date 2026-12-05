package atm.model;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import java.util.Vector;

/**
 * Abstract base class for all accounts.
 * Concepts: class & object, constructors (overloaded), visibility control,
 * abstract class/method, interface implementation, final method,
 * static member, Vector, StringBuffer, synchronization.
 */
public abstract class Account implements BankOperations {

    // private -> hidden from outside (encapsulation)
    private final long accountNo;
    private final String accountHolderName;

    // protected -> visible to subclasses and the same package
    protected double balance;

    // Vector stores the transaction history (grows dynamically)
    private final Vector<String> history = new Vector<>();

    // static -> one copy shared by all objects
    private static int totalAccounts = 0;

    // Constructor 1
    public Account(long accountNo, String accountHolderName, double balance) {
        this.accountNo = accountNo;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
        totalAccounts++;
        history.add("Account opened with Rs. " + balance);
    }

    // Constructor 2 (constructor overloading) - opens with zero balance
    public Account(long accountNo, String accountHolderName) {
        this(accountNo, accountHolderName, 0.0);
    }

    // Abstract methods: every subclass MUST provide these
    public abstract String getAccountType();

    public abstract double getMinimumBalance();

    // synchronized -> only one thread can change the balance at a time
    @Override
    public synchronized void deposit(double amount) throws InvalidAmountException {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new InvalidAmountException("Please enter a valid amount.");
        }
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        balance += amount;
        history.add("Deposited  Rs. " + amount + " | Balance: " + balance);
    }

    @Override
    public synchronized void withdraw(double amount)
            throws InvalidAmountException, InsufficientBalanceException {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new InvalidAmountException("Please enter a valid amount.");
        }
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        double available = balance - getMinimumBalance();
        if (amount > available) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. You can withdraw at most Rs. " + available,
                    amount - available);
        }
        balance -= amount;
        history.add("Withdrawn  Rs. " + amount + " | Balance: " + balance);
    }

    // final -> cannot be overridden, so the balance rule stays consistent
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

    /** Returns a copy of the transaction history (used by the GUI table). */
    public synchronized Vector<String> getHistory() {
        return new Vector<String>(history);
    }

    public static int getTotalAccounts() {
        return totalAccounts;
    }

    /** Builds the last few transactions using StringBuffer. */
    public String getMiniStatement(int lastN) {
        StringBuffer sb = new StringBuffer();
        sb.append("------ MINI STATEMENT ------\n");
        sb.append("Account No : ").append(accountNo).append('\n');
        sb.append("Holder     : ").append(accountHolderName).append('\n');
        sb.append("Type       : ").append(getAccountType()).append('\n');
        sb.append("----------------------------\n");
        int start = Math.max(0, history.size() - lastN);
        for (int i = start; i < history.size(); i++) {
            sb.append(i + 1).append(". ").append(history.get(i)).append('\n');
        }
        sb.append("----------------------------\n");
        sb.append("Current Balance: Rs. ").append(getBalance());
        return sb.toString();
    }

    @Override
    public String toString() {
        return getAccountType() + " [" + accountNo + ", " + accountHolderName
                + ", Rs. " + balance + "]";
    }
}
