package exception;

/**
 * Thrown when a withdrawal or transfer would take the balance
 * below the minimum balance allowed for that account type.
 *
 * Custom exception: it extends Exception, so it is a CHECKED exception.
 * The compiler forces every caller to either catch it or declare "throws".
 */
public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message); // passes the message to Exception, readable later with getMessage()
    }
}
