package atm.exceptions;

/**
 * User-defined (checked) exception.
 * Thrown when a withdrawal would break the account's minimum balance.
 */
public class InsufficientBalanceException extends Exception {
    private final double shortBy;

    public InsufficientBalanceException(String message, double shortBy) {
        super(message);
        this.shortBy = shortBy;
    }

    public double getShortBy() {
        return shortBy;
    }
}
