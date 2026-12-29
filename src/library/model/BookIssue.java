package library.model;

import java.time.LocalDate;

/** A validated book issue record. Objects of this class cannot be changed after creation. */
public class BookIssue {

    private final String studentName;
    private final String rollNumber;
    private final String bookTitle;
    private final String category;
    private final String bookType;
    private final int copies;
    private final LocalDate issueDate;
    private final LocalDate returnDate;
    private final String remarks;

    public BookIssue(String studentName, String rollNumber, String bookTitle, String category,
                     String bookType, int copies, LocalDate issueDate, LocalDate returnDate,
                     String remarks) {
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.bookTitle = bookTitle;
        this.category = category;
        this.bookType = bookType;
        this.copies = copies;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
        this.remarks = remarks;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getCategory() {
        return category;
    }

    public String getBookType() {
        return bookType;
    }

    public int getCopies() {
        return copies;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getRemarks() {
        return remarks;
    }
}
