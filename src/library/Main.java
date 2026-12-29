package library;

import javax.swing.SwingUtilities;

import library.gui.LibraryFrame;
import library.service.IssueService;

/** Starts the Library Book Issue System. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryFrame(new IssueService()).setVisible(true));
    }
}
