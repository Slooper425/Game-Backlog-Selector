import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {

    // Interface components
    private JTextField gameInput;
    private JButton addButton;
    private JButton randomButton;

    public MainWindow() {
        setTitle("Backlog Roulette");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        
        JLabel titleLabel = new JLabel("Backlog Roulette", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        // FlowLayout to prevent boxes from stretching to fill the entire panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));

        gameInput = new JTextField(25);
        gameInput.setToolTipText("Enter a game title...");

        addButton = new JButton("Add");

        inputPanel.add(gameInput, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.EAST);

        randomButton = new JButton("Select Random Game");

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(randomButton, BorderLayout.SOUTH);

        add(mainPanel);
    }
}