package library.exception;

/** Thrown when the number of copies is outside the limit allowed by the library. */
public class BookLimitException extends LibraryException {

    private static final long serialVersionUID = 1L;

    public BookLimitException(String message) {
        super(message);
    }
}
