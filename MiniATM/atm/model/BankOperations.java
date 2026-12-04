package atm.model;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;

/**
 * Interface: defines WHAT an account can do, not HOW.
 * Concept: Unit II - interfaces.
 */
public interface BankOperations {
    void deposit(double amount) throws InvalidAmountException;

    void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException;

    double getBalance();
}
