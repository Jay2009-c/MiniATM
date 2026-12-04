package atm.exceptions;

/**
 * User-defined (checked) exception.
 * Thrown when an amount or opening balance is not acceptable.
 * Concept: Unit III - throwing our own exception.
 */
public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}
