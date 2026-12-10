package exception;

/**
 * Thrown when an account number does not exist.
 * (Used by BankService in the next batch.)
 */
public class InvalidAccountException extends Exception {
    public InvalidAccountException(String message) {
        super(message);
    }
}
