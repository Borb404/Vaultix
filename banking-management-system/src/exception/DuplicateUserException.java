package exception;

/**
 * Thrown when an Admin tries to create a customer login with a user ID that already exists.
 */
public class DuplicateUserException extends Exception {
    public DuplicateUserException(String message) {
        super(message);
    }
}
