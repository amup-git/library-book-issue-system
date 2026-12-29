package library.exception;

/** Thrown when a date cannot be read, or the return date is earlier than the issue date. */
public class InvalidDateException extends LibraryException {

    private static final long serialVersionUID = 1L;

    private final String fieldName;

    public InvalidDateException(String fieldName, String message) {
        this(fieldName, message, null);
    }

    public InvalidDateException(String fieldName, String message, Throwable cause) {
        super(message, cause);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
