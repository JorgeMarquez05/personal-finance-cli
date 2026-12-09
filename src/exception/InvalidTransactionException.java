package exception;

public class InvalidTransactionException extends RuntimeException {
    public InvalidTransactionException(String message) {
        super(message);
    }

    public InvalidTransactionException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
