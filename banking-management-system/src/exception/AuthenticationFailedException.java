package exception;

/**
 * Thrown when the user ID, password or role entered at login is wrong.
 * (Used by BankService in the next batch.)
 */
public class AuthenticationFailedException extends Exception {
    public AuthenticationFailedException(String message) {
        super(message);
    }
}
