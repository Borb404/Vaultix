package exception;

/**
 * Thrown when an amount is zero or negative.
 */
public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}
