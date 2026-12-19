import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainMenuFrame extends JFrame {
    private Main app;
    private ChessGUI gui;

    public MainMenuFrame(Main app, ChessGUI gui) {
        this.app = app;
        this.gui = gui;

        setTitle("Chess Master");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Main panel with chess background and gradient
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                // Draw gradient background
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(25, 25, 35),
                        0, getHeight(), new Color(45, 45, 60)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Draw chessboard on top
                drawChessBoard(g);
            }
        };
        mainPanel.setBackground(new Color(32, 32, 32));

        // Top bar panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Left side - Chess Master title with chess symbol
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        // Chess symbol (using Unicode character)
        JLabel chessSymbol = new JLabel("♔");
        chessSymbol.setFont(new Font("Serif", Font.BOLD, 48));
        chessSymbol.setForeground(new Color(255, 215, 0));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Chess Master");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        titleLabel.setForeground(new Color(255, 255, 255));

        JLabel subtitleLabel = new JLabel("Main Menu");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(180, 180, 180));

        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        leftPanel.add(chessSymbol);
        leftPanel.add(titlePanel);

        // Right side - User info
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        // User icon (using Unicode character)
        JLabel userIcon = new JLabel("👤");
        userIcon.setFont(new Font("Serif", Font.PLAIN, 32));

        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setLayout(new BoxLayout(userInfoPanel, BoxLayout.Y_AXIS));
        userInfoPanel.setOpaque(false);

        String email = app.getCurrentUser().getEmail();
        String username = email.substring(0, email.indexOf("@"));

        JLabel usernameLabel = new JLabel(username);
        usernameLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        usernameLabel.setForeground(new Color(255, 255, 255));
        usernameLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);


        userInfoPanel.add(usernameLabel);

        rightPanel.add(userInfoPanel);
        rightPanel.add(userIcon);

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(rightPanel, BorderLayout.EAST);

        // Center panel with stats and buttons
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Stats Panel (Points and Active Games)
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        statsPanel.setOpaque(false);

        // Points Rectangle
        JPanel pointsPanel = createStatPanel("★", app.getCurrentUser().getPoints() + " Points");

        // Active Games Rectangle
        JPanel gamesPanel = createStatPanel("♟", app.getCurrentUser().getActiveGames().size() + " Active Games");

        statsPanel.add(pointsPanel);
        statsPanel.add(gamesPanel);

        gbc.gridwidth = 1;
        centerPanel.add(statsPanel, gbc);

        // Add spacing before buttons
        gbc.gridy++;
        gbc.insets = new Insets(20, 10, 8, 10);

        // New Game Button
        JButton newGameButton = createMenuButton("New Game", "Start a new game against computer");
        newGameButton.addActionListener(e -> {
            gui.showNewGameScreen();
            dispose();
        });
        centerPanel.add(newGameButton, gbc);

        // Continue Game Button
        gbc.gridy++;
        gbc.insets = new Insets(8, 10, 8, 10);
        JButton continueGameButton = createMenuButton("Continue Game", "Resume a game in progress");
        continueGameButton.addActionListener(e -> {
            if (app.getCurrentUser().getActiveGames().isEmpty()) {
                JOptionPane.showMessageDialog(MainMenuFrame.this,
                        "No saved games found!\nStart a new game first.",
                        "No Games",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                gui.showContinueGameScreen();
                dispose();
            }
        });
        centerPanel.add(continueGameButton, gbc);

        // Statistics Button
        gbc.gridy++;
        JButton statsButton = createMenuButton("Statistics", "View your game statistics");
        statsButton.addActionListener(e -> showStatistics());
        centerPanel.add(statsButton, gbc);

        // Logout Button
        gbc.gridy++;
        JButton logoutButton = createMenuButton("Logout", "Return to login screen");
        logoutButton.addActionListener(e -> {
            app.logout();
            gui.showLoginScreen();
            dispose();
        });
        centerPanel.add(logoutButton, gbc);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void drawChessBoard(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int squareSize = 65;
        int boardSize = 8 * squareSize;
        int startX = (getWidth() - boardSize) / 2;
        int startY = (getHeight() - boardSize) / 2 + 20;

        // Draw semi-transparent chessboard
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if ((row + col) % 2 == 0) {
                    g2d.setColor(new Color(240, 217, 181, 100));
                } else {
                    g2d.setColor(new Color(181, 136, 99, 100));
                }
                g2d.fillRect(startX + col * squareSize, startY + row * squareSize, squareSize, squareSize);
            }
        }

        // Draw border
        g2d.setColor(new Color(100, 100, 100, 150));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRect(startX, startY, boardSize, boardSize);
    }

    private JButton createMenuButton(String text, String subtitle) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2d.setColor(new Color(40, 40, 50));
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(55, 55, 70));
                } else {
                    g2d.setColor(new Color(50, 50, 65));
                }

                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Draw main text - aligned to left
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
                FontMetrics fm = g2d.getFontMetrics();
                int textX = 30;
                int textY = (getHeight() / 2) - 5;
                g2d.drawString(text, textX, textY);

                // Draw subtitle - aligned to left
                g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
                fm = g2d.getFontMetrics();
                int subtitleX = 30;
                int subtitleY = (getHeight() / 2) + 15;
                g2d.setColor(new Color(180, 180, 200));
                g2d.drawString(subtitle, subtitleX, subtitleY);

                // Draw arrow symbol on the right
                g2d.setColor(new Color(180, 180, 200));
                g2d.setFont(new Font("SansSerif", Font.BOLD, 24));
                String arrow = ">";
                fm = g2d.getFontMetrics();
                int arrowX = getWidth() - fm.stringWidth(arrow) - 30;
                int arrowY = getHeight() / 2 + 8;
                g2d.drawString(arrow, arrowX, arrowY);
            }
        };

        button.setPreferredSize(new Dimension(480, 80));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void showStatistics() {
        User user = app.getCurrentUser();
        String message = "User Statistics:\n\n" +
                "Email: " + user.getEmail() + "\n" +
                "Total Points: " + user.getPoints() + "\n" +
                "Active Games: " + user.getActiveGames().size() + "\n" +
                "Games History: " + user.getGameIds().size() + " games played";
        JOptionPane.showMessageDialog(this, message, "Statistics", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createStatPanel(String symbol, String text) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(50, 50, 65));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(220, 55));

        JLabel symbolLabel = new JLabel(symbol);
        symbolLabel.setFont(new Font("Serif", Font.BOLD, 24));
        symbolLabel.setForeground(new Color(255, 215, 0));

        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        textLabel.setForeground(Color.WHITE);

        panel.add(symbolLabel);
        panel.add(textLabel);

        return panel;
    }
}