package library.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;

import library.exception.BookLimitException;
import library.exception.EmptyFieldException;
import library.exception.InvalidDateException;
import library.exception.InvalidRollNumberException;
import library.exception.LibraryException;
import library.exception.NullSelectionException;
import library.model.BookIssue;
import library.model.IssueRequest;
import library.service.IssueService;

/** Main window: the issue form on the left and the books issued in this session on the right. */
public class LibraryFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color NAVY = new Color(27, 43, 75);
    private static final Color AMBER = new Color(244, 180, 60);
    private static final Color PAGE = new Color(241, 243, 248);
    private static final Color LINE = new Color(205, 211, 222);
    private static final Color MUTED = new Color(92, 102, 122);

    private static final Font LABEL_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    private static final Font INPUT_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 14);

    private static final String NO_CATEGORY = "-- Select category --";
    private static final String[] CATEGORIES = {
        NO_CATEGORY, "Programming", "AI", "Databases", "Networking", "Software Engineering"
    };
    private static final String[] COLUMNS = {
        "Roll No", "Student", "Book", "Category", "Copies", "Return Date"
    };
    private static final int DEFAULT_LOAN_DAYS = 14;

    private final transient IssueService service;

    private final JTextField nameField = createTextField();
    private final JTextField rollField = createTextField();
    private final JTextField titleField = createTextField();
    private final JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
    private final JRadioButton newEdition = createRadio("New Edition");
    private final JRadioButton oldEdition = createRadio("Old Edition");
    private final ButtonGroup typeGroup = new ButtonGroup();
    private final JTextField copiesField = createTextField();
    private final JTextField issueDateField = createTextField();
    private final JTextField returnDateField = createTextField();
    private final JTextArea remarksArea = new JTextArea(3, 20);

    private final JButton issueButton = createButton("Issue Book", AMBER, NAVY);
    private final JButton resetButton = createButton("Reset", Color.WHITE, NAVY);
    private final JButton exitButton = createButton("Exit", Color.WHITE, new Color(176, 42, 48));

    private final JLabel statusLabel = new JLabel("Ready");
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    /** Finds the input box of a required field, so the cursor can move to it after an error. */
    private final transient Map<String, JComponent> requiredFields = new HashMap<>();

    public LibraryFrame(IssueService service) {
        super("Library Book Issue System");
        this.service = service;

        typeGroup.add(newEdition);
        typeGroup.add(oldEdition);
        requiredFields.put(IssueService.STUDENT_NAME, nameField);
        requiredFields.put(IssueService.ROLL_NUMBER, rollField);
        requiredFields.put(IssueService.BOOK_TITLE, titleField);
        requiredFields.put(IssueService.COPIES, copiesField);
        requiredFields.put(IssueService.ISSUE_DATE, issueDateField);
        requiredFields.put(IssueService.RETURN_DATE, returnDateField);

        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setBackground(PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        content.add(buildForm(), BorderLayout.WEST);
        content.add(buildRecords(), BorderLayout.CENTER);

        add(buildHeader(), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        issueButton.addActionListener(e -> issueBook());
        resetButton.addActionListener(e -> {
            resetForm();
            statusLabel.setText("Form cleared");
        });
        exitButton.addActionListener(e -> confirmExit());
        getRootPane().setDefaultButton(issueButton);

        resetForm();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setMinimumSize(new Dimension(1000, getHeight()));
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------- actions

    /** Sends the form to the backend and handles every exception it can throw. */
    private void issueBook() {
        issueButton.setEnabled(false);
        statusLabel.setText("Processing...");
        try {
            BookIssue issue = service.issueBook(readForm());
            addToTable(issue);
            showSuccess(issue);
            resetForm();
        } catch (EmptyFieldException e) {
            showError("Empty Field", e, requiredFields.get(e.getFieldName()));
        } catch (InvalidRollNumberException e) {
            showError("Invalid Roll Number", e, rollField);
        } catch (NullSelectionException e) {
            showError("Nothing Selected", e,
                    categoryBox.getSelectedIndex() <= 0 ? categoryBox : newEdition);
        } catch (NumberFormatException e) {
            showError("Invalid Number", e, copiesField);
        } catch (BookLimitException e) {
            showError("Book Limit", e, copiesField);
        } catch (InvalidDateException e) {
            showError("Invalid Date", e, requiredFields.get(e.getFieldName()));
        } catch (LibraryException e) {
            showError("Library Error", e, nameField);
        } finally {
            // Runs after success and after every error.
            issueButton.setEnabled(true);
            statusLabel.setText("Operation Completed");
        }
    }

    private IssueRequest readForm() {
        IssueRequest request = new IssueRequest();
        request.studentName = nameField.getText();
        request.rollNumber = rollField.getText();
        request.bookTitle = titleField.getText();
        request.category = categoryBox.getSelectedIndex() <= 0
                ? null : (String) categoryBox.getSelectedItem();
        if (newEdition.isSelected()) {
            request.bookType = newEdition.getText();
        } else if (oldEdition.isSelected()) {
            request.bookType = oldEdition.getText();
        }
        request.copies = copiesField.getText();
        request.issueDate = issueDateField.getText();
        request.returnDate = returnDateField.getText();
        request.remarks = remarksArea.getText();
        return request;
    }

    private void resetForm() {
        LocalDate today = LocalDate.now();
        nameField.setText("");
        rollField.setText("");
        titleField.setText("");
        categoryBox.setSelectedIndex(0);
        typeGroup.clearSelection();
        copiesField.setText("1");
        issueDateField.setText(today.format(IssueService.DATE_FORMAT));
        returnDateField.setText(today.plusDays(DEFAULT_LOAN_DAYS).format(IssueService.DATE_FORMAT));
        remarksArea.setText("");
        nameField.requestFocusInWindow();
    }

    private void addToTable(BookIssue issue) {
        tableModel.addRow(new Object[] {
            issue.getRollNumber(), issue.getStudentName(), issue.getBookTitle(),
            issue.getCategory(), issue.getCopies(),
            issue.getReturnDate().format(IssueService.DATE_FORMAT)
        });
    }

    private void showSuccess(BookIssue issue) {
        StringBuilder text = new StringBuilder("Book issued successfully.\n\n");
        text.append("Student: ").append(issue.getStudentName())
            .append(" (").append(issue.getRollNumber()).append(")\n");
        text.append("Book: ").append(issue.getBookTitle())
            .append(" (").append(issue.getCategory()).append(", ")
            .append(issue.getBookType()).append(")\n");
        text.append("Copies: ").append(issue.getCopies()).append("\n");
        text.append("Issue Date: ")
            .append(issue.getIssueDate().format(IssueService.DATE_FORMAT)).append("\n");
        text.append("Return Date: ")
            .append(issue.getReturnDate().format(IssueService.DATE_FORMAT));
        if (!issue.getRemarks().isEmpty()) {
            text.append("\nRemarks: ").append(issue.getRemarks());
        }
        JOptionPane.showMessageDialog(this, text.toString(), "Book Issued",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String title, Exception error, JComponent fieldToFix) {
        JOptionPane.showMessageDialog(this, error.getMessage(), title, JOptionPane.ERROR_MESSAGE);
        fieldToFix.requestFocusInWindow();
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to close the application?",
                "Exit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // ----------------------------------------------------------------- layout

    private JPanel buildHeader() {
        JLabel title = new JLabel("Library Book Issue System");
        title.setFont(new Font(Font.SERIF, Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Fill in the form to issue a book to a student");
        subtitle.setFont(INPUT_FONT);
        subtitle.setForeground(new Color(200, 209, 228));

        JPanel header = new JPanel(new BorderLayout(0, 2));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, AMBER),
                BorderFactory.createEmptyBorder(14, 22, 14, 22)));
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildForm() {
        categoryBox.setFont(INPUT_FONT);
        categoryBox.setBackground(Color.WHITE);
        categoryBox.setBorder(BorderFactory.createLineBorder(LINE));
        categoryBox.setPreferredSize(nameField.getPreferredSize());
        remarksArea.setFont(INPUT_FONT);
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);
        remarksArea.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        JScrollPane remarksScroll = new JScrollPane(remarksArea);
        remarksScroll.setBorder(BorderFactory.createLineBorder(LINE));
        remarksScroll.setMinimumSize(new Dimension(200, 66));

        JPanel types = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        types.setOpaque(false);
        types.add(newEdition);
        types.add(Box.createHorizontalStrut(14));
        types.add(oldEdition);

        JPanel form = createCard(new GridBagLayout());
        // Fields sit in two columns; wide fields take both columns.
        addField(form, IssueService.STUDENT_NAME + " *", nameField, 0, 0, 1);
        addField(form, IssueService.ROLL_NUMBER + " *", rollField, 1, 0, 1);
        addField(form, IssueService.BOOK_TITLE + " *", titleField, 0, 1, 2);
        addField(form, "Book Category *", categoryBox, 0, 2, 1);
        addField(form, "Book Type *", types, 1, 2, 1);
        addField(form, IssueService.ISSUE_DATE + " * (dd-MM-yyyy)", issueDateField, 0, 3, 1);
        addField(form, IssueService.RETURN_DATE + " * (dd-MM-yyyy)", returnDateField, 1, 3, 1);
        addField(form, IssueService.COPIES + " * (max " + IssueService.MAX_COPIES + ")",
                copiesField, 0, 4, 1);
        addField(form, "Remarks (optional)", remarksScroll, 0, 5, 2);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(issueButton);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(resetButton);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(exitButton);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 12;
        c.gridwidth = 2;
        c.weighty = 1;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(18, 6, 0, 6);
        form.add(buttons, c);
        return form;
    }

    private JPanel buildRecords() {
        JTable table = new JTable(tableModel);
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(12, 1));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(LABEL_FONT);
        table.getTableHeader().setBackground(PAGE);
        table.getTableHeader().setForeground(NAVY);
        table.getTableHeader().setReorderingAllowed(false);
        int[] widths = {65, 150, 180, 110, 60, 95};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.setPreferredSize(new Dimension(660, 300));

        JLabel heading = new JLabel("Issued Books");
        heading.setFont(new Font(Font.SERIF, Font.BOLD, 19));
        heading.setForeground(NAVY);

        JPanel records = createCard(new BorderLayout(0, 12));
        records.add(heading, BorderLayout.NORTH);
        records.add(scroll, BorderLayout.CENTER);
        return records;
    }

    private JPanel buildStatusBar() {
        statusLabel.setFont(LABEL_FONT);
        statusLabel.setForeground(NAVY);
        JLabel caption = new JLabel("Status:");
        caption.setFont(INPUT_FONT);
        caption.setForeground(MUTED);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 7));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, LINE),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        bar.add(caption);
        bar.add(statusLabel);
        return bar;
    }

    /** Places a label with its input underneath. Each form row uses two grid rows. */
    private static void addField(JPanel form, String text, JComponent input,
                                 int column, int row, int width) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(NAVY);
        label.setLabelFor(input);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridwidth = width;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = row * 2;
        c.insets = new Insets(row == 0 ? 0 : 12, 6, 4, 6);
        form.add(label, c);
        c.gridy = row * 2 + 1;
        c.insets = new Insets(0, 6, 0, 6);
        form.add(input, c);
    }

    private static JPanel createCard(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(18, 16, 18, 16)));
        return card;
    }

    private static JTextField createTextField() {
        JTextField field = new JTextField(16);
        field.setFont(INPUT_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return field;
    }

    private static JRadioButton createRadio(String text) {
        JRadioButton radio = new JRadioButton(text);
        radio.setFont(INPUT_FONT);
        radio.setOpaque(false);
        return radio;
    }

    private static JButton createButton(String text, Color background, Color foreground) {
        Border line = BorderFactory.createLineBorder(background == Color.WHITE ? LINE : background);
        JButton button = new JButton(text);
        button.setFont(LABEL_FONT);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setBorder(BorderFactory.createCompoundBorder(
                line, BorderFactory.createEmptyBorder(9, 20, 9, 20)));
        return button;
    }
}
