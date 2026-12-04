package atm.model;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import java.util.Vector;

/** Savings account with a minimum balance and a per-withdrawal limit. */
public class SavingsAccount extends Account {

    private static final double MIN_BALANCE = 500.0;
    private static final double PER_TRANSACTION_LIMIT = 20000.0;

    public SavingsAccount(long accountNo, String accountHolderName, double balance)
            throws InvalidAmountException {
        super(accountNo, accountHolderName, validateOpening(balance));
    }

    /** Constructor used when a previously saved customer signs in. */
    public SavingsAccount(long accountNo, String accountHolderName, double balance,
            Vector<String> history) throws InvalidAmountException {
        super(accountNo, accountHolderName, validateOpening(balance), history);
    }

    private static double validateOpening(double balance) throws InvalidAmountException {
        if (!Double.isFinite(balance) || balance < MIN_BALANCE) {
            throw new InvalidAmountException(
                    "Savings account needs an opening balance of at least Rs. " + MIN_BALANCE);
        }
        return balance;
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }

    @Override
    public double getMinimumBalance() {
        return MIN_BALANCE;
    }

    @Override
    public void withdraw(double amount)
            throws InvalidAmountException, InsufficientBalanceException {
        if (amount > PER_TRANSACTION_LIMIT) {
            throw new InvalidAmountException(
                    "Savings limit per withdrawal is Rs. " + PER_TRANSACTION_LIMIT);
        }
        super.withdraw(amount);
    }
}
