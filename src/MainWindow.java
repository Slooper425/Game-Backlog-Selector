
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
    private JComboBox<Game.Category> categorySelector;
    private JButton changeCategoryButton;
    private JComboBox<String> filterSelector;

    private DefaultListModel<Game> gameListModel;
    // Stores only the games currently visible in the interface.
    private DefaultListModel<Game> filteredGameListModel;
    private JList<Game> gameList;

    private JCheckBox backlogCheckBox;
    private JCheckBox playingCheckBox;
    private JCheckBox completedCheckBox;

    public MainWindow() {
        setTitle("Backlog Roulette");
        setSize(750, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Backlog Roulette", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        gameListModel = new DefaultListModel<>();
        filteredGameListModel = new DefaultListModel<>();
        gameList = new JList<>(filteredGameListModel);
        // Use custom ListCellRenderer to be able to display the game category next to the game
        gameList.setCellRenderer(new GameListRenderer());

        loadGames();

        gameList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // The scroll pane prevents a large backlog from extending beyond the window.
        JScrollPane scrollPane = new JScrollPane(gameList);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));

        gameInput = new JTextField(25);
        gameInput.setToolTipText("Enter a game title...");

        categorySelector = new JComboBox<>(Game.Category.values());
        // default the category to BACKLOG
        categorySelector.setSelectedItem(Game.Category.BACKLOG);

        filterSelector = new JComboBox<>(new String[] {
            "All Games",
            "Backlog",
            "Playing",
            "Completed"
        });

        filterSelector.addActionListener(e -> filterGames());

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

            gameListModel.addElement(new Game(gameTitle, (Game.Category) categorySelector.getSelectedItem()));
            filterGames();
            saveGames();

            gameInput.setText("");
        });

        removeButton = new JButton("Remove Selected");

        removeButton.addActionListener(e -> {
            // Selected value instead of index to ensure go from the filtered list to the main one
            Game selectedGame = gameList.getSelectedValue();

            if (selectedGame == null) {
                return;
            }

            gameListModel.removeElement(selectedGame);

            filterGames();
            saveGames();
        });

        changeCategoryButton = new JButton("Change Category");

        changeCategoryButton.addActionListener(e -> {
            int selectedIndex = gameList.getSelectedIndex();

            // A category can only be changed when a game is selected.
            if (selectedIndex == -1) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please select a game first.",
                    "No Game Selected",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Game selectedGame = gameListModel.getElementAt(selectedIndex);

            // Let the user choose the game's new category.
            Game.Category newCategory = (Game.Category) JOptionPane.showInputDialog(
                this,
                "Choose a new category for " + selectedGame.getTitle() + ":",
                "Change Game Category",
                JOptionPane.QUESTION_MESSAGE,
                null,
                Game.Category.values(),
                selectedGame.getCategory()
            );

            // A null result means the user closed or cancelled the dialog.
            if (newCategory == null) {
                return;
            }

            selectedGame.setCategory(newCategory);
            
            filterGames();  
            saveGames();
        });

        inputPanel.add(gameInput);
        inputPanel.add(categorySelector);
        inputPanel.add(addButton);
        inputPanel.add(removeButton);
        inputPanel.add(changeCategoryButton);

        randomButton = new JButton("Select Random Game");

        randomButton.addActionListener(e -> selectRandomGame());

        backlogCheckBox = new JCheckBox("Backlog", true);
        playingCheckBox = new JCheckBox("Playing", true);
        completedCheckBox = new JCheckBox("Completed", true);
        
        JPanel randomizerPanel = new JPanel();
        randomizerPanel.add(new JLabel("Include in random selection:"));
        randomizerPanel.add(backlogCheckBox);
        randomizerPanel.add(playingCheckBox);
        randomizerPanel.add(completedCheckBox);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        filterPanel.add(new JLabel("Filter by category:"));
        filterPanel.add(filterSelector);
        
        // Use listPanel to organize the panels properly and keep the filter above the list
        JPanel listPanel = new JPanel(new BorderLayout(5, 5));

        listPanel.add(filterPanel, BorderLayout.NORTH);
        listPanel.add(scrollPane, BorderLayout.CENTER);

        // Use content panel as the overall organizer for the full window
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));

        contentPanel.add(inputPanel, BorderLayout.NORTH);
        contentPanel.add(listPanel, BorderLayout.CENTER);
        contentPanel.add(randomizerPanel, BorderLayout.SOUTH);

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(randomButton, BorderLayout.SOUTH);
        
        // Filter games after everything initializes to ensure proper ordering
        filterGames();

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

    private void filterGames() {
        filteredGameListModel.clear();

        String selectedFilter = (String) filterSelector.getSelectedItem();

        for (int i = 0; i < gameListModel.getSize(); i++) {
            Game game = gameListModel.getElementAt(i);

            // Show every game when the All Games option is selected.
            if (selectedFilter.equals("All Games")) {
                filteredGameListModel.addElement(game);
            }

            // Otherwise, only show games matching the selected category.
            else if (game.getCategory().toString().equals(selectedFilter)) {
                filteredGameListModel.addElement(game);
            }
        }
    }

    private void selectRandomGame() {
        List<Game> eligibleGames = new ArrayList<>();

        for (int i = 0; i < gameListModel.getSize(); i++) {
            Game game = gameListModel.getElementAt(i);

            if (game.getCategory() == Game.Category.BACKLOG
                    && backlogCheckBox.isSelected()) {
                eligibleGames.add(game);
            } else if (game.getCategory() == Game.Category.PLAYING
                    && playingCheckBox.isSelected()) {
                eligibleGames.add(game);
            } else if (game.getCategory() == Game.Category.COMPLETED
                    && completedCheckBox.isSelected()) {
                eligibleGames.add(game);
            }
        }

        if (eligibleGames.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No games match your selected categories!",
                    "No Eligible Games",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Random random = new Random();
        Game selectedGame = eligibleGames.get(random.nextInt(eligibleGames.size()));

        JOptionPane.showMessageDialog(
                this,
                "Your random game is: " + selectedGame.getTitle(),
                "Backlog Roulette",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
