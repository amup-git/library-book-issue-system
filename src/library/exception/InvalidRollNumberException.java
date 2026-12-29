package library.exception;

/** Thrown when the roll number contains alphabets or has an invalid format. */
public class InvalidRollNumberException extends LibraryException {

    private static final long serialVersionUID = 1L;

    public InvalidRollNumberException(String message) {
        super(message);
    }
}
