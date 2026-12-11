package exception;

public class UndoNotAllowedException extends RuntimeException {

    public UndoNotAllowedException(String message) {
        super(message);
    }
}
