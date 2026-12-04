package atm.service;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import atm.model.Account;

/**
 * Multithreading by implementing the Runnable interface.
 * Used to simulate two people using the same account at the same time.
 */
public class TransactionTask implements Runnable {

    private final Account account;
    private final double amount;
    private final boolean isDeposit;
    private final int times;

    public TransactionTask(Account account, double amount, boolean isDeposit, int times) {
        this.account = account;
        this.amount = amount;
        this.isDeposit = isDeposit;
        this.times = times;
    }

    @Override
    public void run() {
        for (int i = 0; i < times; i++) {
            try {
                if (isDeposit) {
                    account.deposit(amount);
                } else {
                    account.withdraw(amount);
                }
            } catch (InvalidAmountException | InsufficientBalanceException e) {
                System.out.println(Thread.currentThread().getName() + ": " + e.getMessage());
                break;
            }
        }
    }
}
