package library.exception;

/** Thrown when a required field is left empty. */
public class EmptyFieldException extends LibraryException {

    private static final long serialVersionUID = 1L;

    private final String fieldName;

    public EmptyFieldException(String fieldName) {
        super(fieldName + " is required. Please fill it in.");
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
