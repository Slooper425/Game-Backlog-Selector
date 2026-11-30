import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class MainWindow extends JFrame {
    private JTextField gameInput;
    private JButton addButton;
    private JButton randomButton;
    private JButton removeButton;

    // Displayed game list
    private DefaultListModel<String> gameListModel;
    private JList<String> gameList;

    // Internal game list
    private ArrayList<String> games = new ArrayList<>();

    public MainWindow() {
        setTitle("Backlog Roulette");
        setSize(650, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Backlog Roulette", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        gameListModel = new DefaultListModel<>();
        gameList = new JList<>(gameListModel);

        // Allow only one game to be selected at a time.
        gameList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(gameList);

        // FlowLayout to prevent boxes from stretching to fill the entire panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));

        gameInput = new JTextField(25);
        gameInput.setToolTipText("Enter a game title...");

        addButton = new JButton("Add");

        addButton.addActionListener(e -> {
            String gameTitle = gameInput.getText().trim();

            // Ignore empty and duplicate entries
            if (gameTitle.isEmpty() || games.contains(gameTitle)) {
                return;
            }

            games.add(gameTitle);
            gameListModel.addElement(gameTitle);

            // Clear the field after a successful addition to make input quicker
            gameInput.setText("");
        });

        removeButton = new JButton("Remove Selected");

        removeButton.addActionListener(e -> {
            int selectedIndex = gameList.getSelectedIndex();

            // Do nothing if the user hasn't selected a game.
            if (selectedIndex == -1) {
                return;
            }

            games.remove(selectedIndex);
            gameListModel.remove(selectedIndex);
        });

        inputPanel.add(gameInput);
        inputPanel.add(addButton);
        inputPanel.add(removeButton);

        randomButton = new JButton("Select Random Game");

        randomButton.addActionListener(e -> {
            // Prevent random selection when the backlog is empty.
            if (games.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Your backlog is empty! Add some games first.",
                    "No Games Available",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            Random random = new Random();
            int randomIndex = random.nextInt(games.size());

            String selectedGame = games.get(randomIndex);

            JOptionPane.showMessageDialog(
                this,
                "Your next game is:\n\n" + selectedGame,
                "Backlog Roulette",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        // Groups the input controls and backlog together in the center of the window.
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));

        contentPanel.add(inputPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(randomButton, BorderLayout.SOUTH);

        add(mainPanel);
    }
}