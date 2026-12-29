package library.exception;

/** Thrown when no book category or no book type is selected. */
public class NullSelectionException extends LibraryException {

    private static final long serialVersionUID = 1L;

    public NullSelectionException(String message) {
        super(message);
    }
}
