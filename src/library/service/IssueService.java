package library.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import library.exception.BookLimitException;
import library.exception.EmptyFieldException;
import library.exception.InvalidDateException;
import library.exception.InvalidRollNumberException;
import library.exception.LibraryException;
import library.exception.NullSelectionException;
import library.model.BookIssue;
import library.model.IssueRequest;

/**
 * Backend of the system. It validates the form input and creates the issue record.
 * It has no GUI code: every problem is reported to the caller by throwing an exception.
 */
public class IssueService {

    public static final String STUDENT_NAME = "Student Name";
    public static final String ROLL_NUMBER = "Roll Number";
    public static final String BOOK_TITLE = "Book Title";
    public static final String COPIES = "Copies";
    public static final String ISSUE_DATE = "Issue Date";
    public static final String RETURN_DATE = "Return Date";

    public static final int MAX_COPIES = 3;

    /** Strict style rejects impossible dates such as 31-02-2026. */
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final String ROLL_NUMBER_PATTERN = "[0-9]{3,10}";

    /**
     * Validates the request and creates a book issue record.
     *
     * @throws LibraryException      if any library rule is broken
     * @throws NumberFormatException if the number of copies is not a whole number
     */
    public BookIssue issueBook(IssueRequest request) throws LibraryException {
        String name = requireText(request.studentName, STUDENT_NAME);
        String roll = requireText(request.rollNumber, ROLL_NUMBER);
        String title = requireText(request.bookTitle, BOOK_TITLE);
        String copiesText = requireText(request.copies, COPIES);
        String issueText = requireText(request.issueDate, ISSUE_DATE);
        String returnText = requireText(request.returnDate, RETURN_DATE);

        validateRollNumber(roll);
        validateSelection(request.category, "book category");
        validateSelection(request.bookType, "book type (New or Old Edition)");
        int copies = parseCopies(copiesText);

        LocalDate issueDate = parseDate(issueText, ISSUE_DATE);
        LocalDate returnDate = parseDate(returnText, RETURN_DATE);
        if (returnDate.isBefore(issueDate)) {
            throw new InvalidDateException(RETURN_DATE, "Return Date (" + returnText
                    + ") cannot be earlier than Issue Date (" + issueText + ").");
        }

        String remarks = request.remarks == null ? "" : request.remarks.trim();
        return new BookIssue(name, roll, title, request.category, request.bookType,
                copies, issueDate, returnDate, remarks);
    }

    private String requireText(String value, String fieldName) throws EmptyFieldException {
        if (value == null || value.trim().isEmpty()) {
            throw new EmptyFieldException(fieldName);
        }
        return value.trim();
    }

    private void validateRollNumber(String roll) throws InvalidRollNumberException {
        if (!roll.matches(ROLL_NUMBER_PATTERN)) {
            throw new InvalidRollNumberException(
                    "\"" + roll + "\" is not a valid Roll Number.\n"
                    + "Use 3 to 10 digits only, without alphabets (for example 0265).");
        }
    }

    private void validateSelection(String value, String description) throws NullSelectionException {
        if (value == null) {
            throw new NullSelectionException("Please select a " + description + ".");
        }
    }

    private int parseCopies(String text) throws BookLimitException {
        int copies;
        try {
            copies = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            // Same exception type, but with a message the student can understand.
            NumberFormatException friendly = new NumberFormatException(
                    "Copies must be a whole number. You entered \"" + text + "\".");
            friendly.initCause(e);
            throw friendly;
        }
        if (copies < 1 || copies > MAX_COPIES) {
            throw new BookLimitException("A student can issue 1 to " + MAX_COPIES
                    + " copies at a time. You requested " + copies + ".");
        }
        return copies;
    }

    private LocalDate parseDate(String text, String fieldName) throws InvalidDateException {
        try {
            return LocalDate.parse(text, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidDateException(fieldName, fieldName + " \"" + text + "\" is not a valid date.\n"
                    + "Use the format dd-MM-yyyy (for example 23-12-2026).", e);
        }
    }
}
