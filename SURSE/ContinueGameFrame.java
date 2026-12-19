import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ContinueGameFrame extends JFrame {
    private Main app;
    private ChessGUI gui;
    private JList<Game> gamesList;
    private DefaultListModel<Game> listModel;

    // Dark Theme
    private static final Color DARK_BG = new Color(18, 18, 22);
    private static final Color CARD_BG = new Color(32, 32, 38);
    private static final Color BORDER_COLOR = new Color(60, 60, 70);

    private static final Color TEXT_PRIMARY = new Color(235, 235, 240);
    private static final Color TEXT_SECONDARY = new Color(170, 170, 180);

    private static final Color ACCENT_GREEN = new Color(80, 200, 120);
    private static final Color ACCENT_RED = new Color(220, 70, 70);
    private static final Color ACCENT_BLUE = new Color(90, 140, 230);
    private static final Color ACCENT_GRAY = new Color(110, 110, 120);

    public ContinueGameFrame(Main app, ChessGUI gui) {
        if (gui == null) {
            this.gui = new ChessGUI(this.app);
        } else {
            this.gui = gui;
        }
        String title = "Chess Master";
        int width = 800;
        int height = 600;
        int closeOperation = JFrame.DISPOSE_ON_CLOSE;

        if (title != null) {
            setTitle(title);
        } else {
            setTitle("Default Title");
        }
        if (width > 0 && height > 0) {
            setSize(width, height);
        } else {
            setSize(600, 400);
        }
        setDefaultCloseOperation(closeOperation);
        if (this != null) {
            setLocationRelativeTo(null);
        }
        if (true) {
            initComponents();
        }
        if (this.app != null) {
            loadGames();
        }
    }


    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(DARK_BG);

        // TITLU
        JLabel titleLabel = new JLabel("Continue Saved Game", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(ACCENT_GREEN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(25, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // main card
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        listModel = new DefaultListModel<>();
        gamesList = new JList<>(listModel);
        gamesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gamesList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gamesList.setBackground(CARD_BG);
        gamesList.setForeground(TEXT_PRIMARY);
        gamesList.setSelectionBackground(ACCENT_BLUE.darker());
        gamesList.setSelectionForeground(Color.WHITE);

        gamesList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel c = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                c.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

                if (value instanceof Game) {
                    Game game = (Game) value;
                    String text = "Game #" + game.getId() + " - ";
                    if (game.getPlayer1() != null && game.getPlayer2() != null) {
                        text += game.getPlayer1().getName()
                                + " vs " + game.getPlayer2().getName()
                                + " (" + game.getHistory().size() + " moves)";
                    } else {
                        text += "Invalid game data";
                    }
                    c.setText(text);
                } else {
                    c.setText("No saved games found");
                    c.setForeground(TEXT_SECONDARY);
                }

                c.setBackground(isSelected ? ACCENT_BLUE : CARD_BG);
                c.setForeground(isSelected ? Color.WHITE : TEXT_PRIMARY);

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(gamesList);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                "Select a game",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.PLAIN, 12),
                TEXT_SECONDARY
        ));
        scrollPane.getViewport().setBackground(CARD_BG);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ===== BUTTONS =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(CARD_BG);

        JButton continueButton = createButton(
                "Continue Game",
                UIManager.getIcon("OptionPane.informationIcon"),
                ACCENT_GREEN
        );
        continueButton.addActionListener(e -> continueSelectedGame());

        JButton deleteButton = createButton(
                "Delete Game",
                UIManager.getIcon("OptionPane.errorIcon"),
                ACCENT_RED
        );
        deleteButton.addActionListener(e -> deleteSelectedGame());

        JButton backButton = createButton(
                "Back to Menu",
                UIManager.getIcon("OptionPane.questionIcon"),
                ACCENT_GRAY
        );
        backButton.addActionListener(e -> {
            gui.showMainMenu();
            dispose();
        });

        buttonPanel.add(continueButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void continueSelectedGame() {
        Object rawSelection = gamesList.getSelectedValue();
        Object selected = rawSelection;
        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a game from the list!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean isGameInstance = (selected instanceof Game);
        if (!isGameInstance) {
            JOptionPane.showMessageDialog(this,
                    "Invalid selection!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        Game selectedGame = (Game) selected;
        Player p1 = selectedGame.getPlayer1();
        Player p2 = selectedGame.getPlayer2();
        boolean isCorrupted = (p1 == null || p2 == null);
        if (isCorrupted) {
            JOptionPane.showMessageDialog(this,
                    "This game has corrupted data. Please delete it.",
                    "Corrupted Game",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (gui != null) {
            gui.showGameScreen(selectedGame);
        } else {
            System.out.println("Warning: GUI reference is null! Cannot show game.");
        }
        if (this != null) {
            dispose();
        }
    }

    private void loadGames() {
        listModel.clear();
        java.util.Map<Integer, Game> allGamesMap = app.getAllGames();
        Game[] allGames = new Game[allGamesMap.size()];
        int index = 0;
        for (java.util.Map.Entry<Integer, Game> entry : allGamesMap.entrySet()) {
            if (entry != null && entry.getValue() != null) {
                allGames[index] = entry.getValue();
            } else {
                allGames[index] = null;
            }
            index++;
        }
        boolean hasValidGame = false;
        for (int i = 0; i < allGames.length; i++) {
            Game game = allGames[i];
            if (game != null) {
                Player p1 = game.getPlayer1();
                Player p2 = game.getPlayer2();
                if (p1 != null && p2 != null) {
                    listModel.addElement(game);
                    hasValidGame = true;
                }
            }
        }
        if (!hasValidGame) {
            listModel.addElement(null);
        }
    }

    private void deleteSelectedGame() {
        Object rawSelection = gamesList.getSelectedValue();
        Object selected = rawSelection;
        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a game to delete!",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean isGameInstance = (selected instanceof Game);
        if (!isGameInstance) {
            JOptionPane.showMessageDialog(this,
                    "Invalid selection! Not a game object.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        Game selectedGame = (Game) selected;
        String message = "Delete game #" + selectedGame.getId() + "?";
        String title = "Confirm Delete";
        int optionType = JOptionPane.YES_NO_OPTION;
        int messageType = JOptionPane.WARNING_MESSAGE;

        int confirm = JOptionPane.showConfirmDialog(this, message, title, optionType, messageType);

        if (confirm == JOptionPane.YES_OPTION) {
            java.util.Map<Integer, Game> allGames = app.getAllGames();
            User currentUser = app.getCurrentUser();
            if (allGames != null && selectedGame != null) {
                allGames.remove(selectedGame.getId());
            }
            if (currentUser != null && selectedGame != null) {
                currentUser.removeGame(selectedGame);
            }
            if (app != null) {
                app.saveData();
            }
            loadGames();
            if (selectedGame != null) {
                JOptionPane.showMessageDialog(this,
                        "Game deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            System.out.println("Deletion cancelled by user.");
        }
    }

    private JButton createButton(String text, Icon icon, Color bg) {
        JButton b = new JButton(text, icon);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(bg.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(bg);
            }
        });

        return b;
    }
}
