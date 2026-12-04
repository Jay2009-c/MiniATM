package atm.model;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import java.util.Vector;

/** Current account with no minimum-balance requirement. */
public class CurrentAccount extends Account {

    private static final double PER_TRANSACTION_LIMIT = 50000.0;

    public CurrentAccount(long accountNo, String accountHolderName, double balance) {
        super(accountNo, accountHolderName, balance);
        if (!Double.isFinite(balance) || balance < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative.");
        }
    }

    /** Constructor used when a previously saved customer signs in. */
    public CurrentAccount(long accountNo, String accountHolderName, double balance,
            Vector<String> history) {
        super(accountNo, accountHolderName, balance, history);
        if (!Double.isFinite(balance) || balance < 0) {
            throw new IllegalArgumentException("Saved balance is invalid.");
        }
    }

    @Override
    public String getAccountType() {
        return "Current Account";
    }

    @Override
    public double getMinimumBalance() {
        return 0.0;
    }

    @Override
    public void withdraw(double amount)
            throws InvalidAmountException, InsufficientBalanceException {
        if (amount > PER_TRANSACTION_LIMIT) {
            throw new InvalidAmountException(
                    "Current account limit per withdrawal is Rs. " + PER_TRANSACTION_LIMIT);
        }
        super.withdraw(amount);
    }
}
