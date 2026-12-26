package voteready;

import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import voteready.exception.DataLoadException;
import voteready.ui.AppContext;
import voteready.ui.MainFrame;
import voteready.ui.kit.Theme;

/** Starts VoteReady. */
public class Main {
    public static void main(String[] args) {
        System.out.println(AppInfo.TITLE);
        System.out.println("Developed by: " + String.join(", ", AppInfo.TEAM));
        Path folder = Paths.get(System.getProperty("voteready.home",
                Paths.get(System.getProperty("user.home"), ".voteready").toString()));
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                new MainFrame(new AppContext(folder)).setVisible(true);
            } catch (DataLoadException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "VoteReady cannot start",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
