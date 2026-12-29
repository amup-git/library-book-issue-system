# Library Book Issue System

A Java Swing application where a student can issue a library book. It extends the earlier Home Task by adding exception handling to the backend.

**Course:** Software Construction & Development (SESD3242), Assignment 3
**Student:** Muhammad Ali Uppal (L1F22BSSE0265)

![Main window](screenshots/01_main_window.png)

## How to run

You need JDK 8 or later. In Git Bash, from the project folder:

```bash
javac -d out $(find src -name "*.java")
java -cp out library.Main
```

## Project structure

| Folder | Purpose |
|---|---|
| `src/library/gui` | The window, form and message dialogs |
| `src/library/service` | Backend: validation and issuing |
| `src/library/model` | Form input and the issue record |
| `src/library/exception` | User-defined exceptions |
| `screenshots` | GUI screenshots |
| `report` | Assignment report (Word) |

## Exceptions handled

| Exception | When it is thrown |
|---|---|
| `EmptyFieldException` | A required field is empty |
| `InvalidRollNumberException` | Roll number has alphabets or is not 3 to 10 digits |
| `NullSelectionException` | No book category or book type is selected |
| `NumberFormatException` | Copies is not a whole number |
| `BookLimitException` | Copies is not between 1 and 3 |
| `InvalidDateException` | Return date is earlier than issue date, or a date is not valid |

All of these except `NumberFormatException` are user-defined and extend the abstract class `LibraryException`.

The backend throws the exceptions with `throw`. The GUI catches them, shows the message with `JOptionPane`, and uses `finally` to enable the Issue Book button again and display "Operation Completed" in the status bar.

Issued books are kept in memory, so the table is empty again when the application restarts.
