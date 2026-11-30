
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainWindow extends JFrame {

    private JTextField gameInput;
    private JButton addButton;
    private JButton removeButton;
    private JButton randomButton;

    private DefaultListModel<Game> gameListModel;
    private JList<Game> gameList;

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

        loadGames();

        gameList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // The scroll pane prevents a large backlog from extending beyond the window.
        JScrollPane scrollPane = new JScrollPane(gameList);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));

        gameInput = new JTextField(25);
        gameInput.setToolTipText("Enter a game title...");

        addButton = new JButton("Add");

        addButton.addActionListener(e -> {
            String gameTitle = gameInput.getText().trim();

            // Ignore empty input so the backlog doesn't contain blank entries
            if (gameTitle.isEmpty()) {
                return;
            }

            // Check whether the game is already in the backlog
            for (int i = 0; i < gameListModel.getSize(); i++) {
                Game existingGame = gameListModel.getElementAt(i);

                // Ignore capitalization differences when checking for duplicates.
                if (existingGame.getTitle().equalsIgnoreCase(gameTitle)) {
                    JOptionPane.showMessageDialog(
                        this,
                        "This game is already in your backlog!",
                        "Duplicate Game",
                        JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }
            }

            gameListModel.addElement(new Game(gameTitle, Game.Category.BACKLOG));
            saveGames();

            gameInput.setText("");
        });

        removeButton = new JButton("Remove Selected");

        removeButton.addActionListener(e -> {
            int selectedIndex = gameList.getSelectedIndex();

            // Do nothing if the user hasn't selected a game.
            if (selectedIndex == -1) {
                return;
            }

            gameListModel.remove(selectedIndex);
            saveGames();
        });

        inputPanel.add(gameInput);
        inputPanel.add(addButton);
        inputPanel.add(removeButton);

        randomButton = new JButton("Select Random Game");

        randomButton.addActionListener(e -> {
            // Prevent random selection when the backlog is empty.
            if (gameListModel.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Your backlog is empty! Add some games first.",
                    "No Games Available",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            int randomIndex = new Random().nextInt(gameListModel.getSize());

            Game selectedGame = gameListModel.getElementAt(randomIndex);

            JOptionPane.showMessageDialog(
                this,
                "Your next game is:\n\n" + selectedGame,
                "Backlog Roulette",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));

        contentPanel.add(inputPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(randomButton, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadGames() {
        try {
            List<Game> savedGames = GameStorage.loadGames();

            for (Game game : savedGames) {

                // Ignore invalid entries
                if (game != null &&
                    game.getTitle() != null &&
                    !game.getTitle().isBlank() &&
                    game.getCategory() != null) {

                    gameListModel.addElement(game);
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load your saved games:\n" + e.getMessage(),
                "Loading Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void saveGames() {
        List<Game> games = new ArrayList<>();

        // Copy the games from the Swing model into a regular Java list.
        for (int i = 0; i < gameListModel.getSize(); i++) {
            games.add(gameListModel.getElementAt(i));
        }

        try {
            GameStorage.saveGames(games);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not save your games:\n" + e.getMessage(),
                "Saving Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
