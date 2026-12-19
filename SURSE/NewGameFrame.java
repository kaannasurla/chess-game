import javax.swing.*;
import java.awt.*;

public class NewGameFrame extends JFrame {
    private Main app;
    private ChessGUI gui;
    private JTextField playerNameField;
    private JComboBox<String> colorCombo;

    private static final Color DARK_BG = new Color(30, 30, 35);
    private static final Color CARD_BG = new Color(40, 40, 45);
    private static final Color BORDER_COLOR = new Color(70, 70, 75);

    private static final Color TEXT_PRIMARY = new Color(240, 240, 245);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 190);

    private static final Color ACCENT_BROWN = new Color(139, 69, 19); // Saddle Brown
    private static final Color ACCENT_LIGHT = new Color(180, 120, 60);
    private static final Color ACCENT_GRAY = new Color(90, 90, 95);

    public NewGameFrame(Main app, ChessGUI gui) {
        this.app = app;
        this.gui = gui;

        setTitle("Chess - New Game");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private String extractUsername(String email) {
        if (email == null) return "";
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            return email.substring(0, atIndex);
        }
        return email;
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(DARK_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // ===== TITLE =====
        JLabel titleLabel = new JLabel("Start New Game", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(ACCENT_LIGHT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // ===== FORM CARD =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_BROWN, 3),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Player Name Label
        JLabel nameLabel = new JLabel("Player Name:");
        nameLabel.setForeground(TEXT_SECONDARY);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        formPanel.add(nameLabel, gbc);

        // Player Name Field - Extract username only
        String username = extractUsername(app.getCurrentUser().getEmail());
        playerNameField = new JTextField(username);
        styleTextField(playerNameField);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.7;
        formPanel.add(playerNameField, gbc);

        // Color Label
        JLabel colorLabel = new JLabel("Your Color:");
        colorLabel.setForeground(TEXT_SECONDARY);
        colorLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(colorLabel, gbc);

        // Color Combo
        colorCombo = new JComboBox<>(new String[]{"White", "Black"});
        styleComboBox(colorCombo);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.7;
        formPanel.add(colorCombo, gbc);

        // Button Panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton backButton = createButton("< Back", ACCENT_GRAY);
        backButton.addActionListener(e -> gui.showMainMenu());

        JButton startButton = createButton("Start Game >", ACCENT_BROWN);
        startButton.addActionListener(e -> startGame());

        buttonPanel.add(backButton);
        buttonPanel.add(startButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(20, 10, 10, 10);
        formPanel.add(buttonPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // ===== INFO =====
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(DARK_BG);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JLabel infoLabel = new JLabel("White moves first - Computer will play as opponent", SwingConstants.CENTER);
        infoLabel.setForeground(TEXT_SECONDARY);
        infoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));

        infoPanel.add(infoLabel, BorderLayout.CENTER);
        mainPanel.add(infoPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void startGame() {
        String rawName = playerNameField.getText();
        String playerName = null;
        if (rawName != null) {
            playerName = rawName.trim();
        }
        if (playerName == null || playerName.isEmpty()) {
            String email = null;
            if (app != null && app.getCurrentUser() != null) {
                email = app.getCurrentUser().getEmail();
            }
            if (email != null && !email.isEmpty()) {
                playerName = extractUsername(email);
            } else {
                playerName = "Player";
            }
        }
        Colors playerColor = Colors.WHITE;
        if (colorCombo != null) {
            int index = colorCombo.getSelectedIndex();
            if (index == 0) {
                playerColor = Colors.WHITE;
            } else if (index == 1) {
                playerColor = Colors.BLACK;
            } else {
                playerColor = Colors.WHITE;
            }
        }
        Game game = null;
        if (app != null) {
            game = app.createNewGame(playerName, playerColor);
        }
        if (game != null) {
            if (gui != null) {
                gui.showGameScreen(game);
            }
        } else {
            System.out.println("Warning: Game creation failed!");
        }
    }

    // ===== Styling Helpers =====

    private void styleTextField(JTextField field) {
        field.setBackground(new Color(50, 50, 55));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    }

    private void styleComboBox(JComboBox<?> box) {
        box.setBackground(new Color(50, 50, 55));
        box.setForeground(TEXT_PRIMARY);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        box.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    }

    private JButton createButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setForeground(TEXT_PRIMARY);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.brighter(), 2),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));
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