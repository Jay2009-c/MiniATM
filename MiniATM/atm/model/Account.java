package atm.model;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import atm.util.PinSecurity;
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

    // The customer's transaction history (grows dynamically)
    private final Vector<Transaction> history = new Vector<Transaction>();

    // Only the salted hash of the PIN is kept, never the PIN itself
    private String pinSalt = "";
    private String pinHash = "";

    // static -> one copy shared by all objects
    private static int totalAccounts = 0;

    // Constructor 1
    public Account(long accountNo, String accountHolderName, double balance) {
        this.accountNo = accountNo;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
        totalAccounts++;
        history.add(new Transaction(Transaction.OPENING, balance, balance));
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
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        balance += amount;
        history.add(new Transaction(Transaction.DEPOSIT, amount, balance));
    }

    @Override
    public synchronized void withdraw(double amount)
            throws InvalidAmountException, InsufficientBalanceException {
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
        history.add(new Transaction(Transaction.WITHDRAWAL, amount, balance));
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

    public static int getTotalAccounts() {
        return totalAccounts;
    }

    // ------------------------------------------------------------------ PIN

    /** Sets a new PIN (stored as a salted hash). */
    public void setPin(String pin) {
        pinSalt = PinSecurity.newSalt();
        pinHash = PinSecurity.hash(pinSalt, pin);
    }

    public boolean verifyPin(String pin) {
        return !pinHash.isEmpty() && PinSecurity.matches(pinSalt, pinHash, pin);
    }

    /** Used when loading a saved customer: restores the stored salt and hash. */
    public void loadPinHash(String salt, String hash) {
        this.pinSalt = (salt == null) ? "" : salt;
        this.pinHash = (hash == null) ? "" : hash;
    }

    public String getPinSalt() {
        return pinSalt;
    }

    public String getPinHash() {
        return pinHash;
    }

    // -------------------------------------------------------------- history

    /** Returns a copy of the transaction history (used by the GUI table and the file saver). */
    public synchronized Vector<Transaction> getHistory() {
        return new Vector<Transaction>(history);
    }

    /** Replaces the history with the saved one when a customer is loaded from file. */
    public synchronized void restoreHistory(Vector<Transaction> saved) {
        history.clear();
        history.addAll(saved);
    }

    /** Builds the last few transactions using StringBuffer. */
    public String getMiniStatement(int lastN) {
        StringBuffer sb = new StringBuffer();
        sb.append("MINI STATEMENT\n");
        sb.append("Account No : ").append(accountNo).append('\n');
        sb.append("Holder     : ").append(accountHolderName).append('\n');
        sb.append("Type       : ").append(getAccountType()).append('\n');
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-17s %-10s %10s %12s", "Date & time", "Type", "Amount", "Balance"));
        sb.append('\n');
        sb.append("----------------------------------------------------\n");
        Vector<Transaction> copy = getHistory();
        int start = Math.max(0, copy.size() - lastN);
        for (int i = start; i < copy.size(); i++) {
            sb.append(copy.get(i).toStatementLine()).append('\n');
        }
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("Current balance: Rs. %.2f", getBalance()));
        return sb.toString();
    }

    @Override
    public String toString() {
        return getAccountType() + " [" + accountNo + ", " + accountHolderName
                + ", Rs. " + balance + "]";
    }
}
