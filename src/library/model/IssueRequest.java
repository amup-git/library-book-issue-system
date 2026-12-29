package library.model;

/**
 * Raw values exactly as the student typed or selected them in the form.
 * Nothing here is validated yet. Category and bookType are null when not selected.
 */
public class IssueRequest {

    public String studentName;
    public String rollNumber;
    public String bookTitle;
    public String category;
    public String bookType;
    public String copies;
    public String issueDate;
    public String returnDate;
    public String remarks;
}
