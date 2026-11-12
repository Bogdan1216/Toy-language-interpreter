package interpreter.exceptions;

public class StatementException extends MyException {

    public StatementException(String message) {
        super(message);
    }

    public StatementException(String message, Throwable cause) {
        super(message, cause);
    }
}
