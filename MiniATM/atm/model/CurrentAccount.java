package atm.model;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;

/**
 * Hierarchical inheritance: SavingsAccount and CurrentAccount both extend Account.
 */
public class CurrentAccount extends Account {

    private static final double PER_TRANSACTION_LIMIT = 50000.0;

    public CurrentAccount(long accountNo, String accountHolderName, double balance) {
        super(accountNo, accountHolderName, balance);
    }

    @Override
    public String getAccountType() {
        return "Current Account";
    }

    @Override
    public double getMinimumBalance() {
        return 0.0; // no minimum balance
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
