import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Put the window on the EDT to prevent threading issues
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}