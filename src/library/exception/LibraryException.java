package library.exception;

/**
 * Parent of every user-defined exception in this project.
 * It is a checked exception, so the compiler forces callers to handle it.
 */
public abstract class LibraryException extends Exception {

    private static final long serialVersionUID = 1L;

    protected LibraryException(String message) {
        super(message);
    }

    protected LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
