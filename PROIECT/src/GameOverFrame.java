import javax.swing.*;
import java.awt.*;

public class GameOverFrame extends JFrame {
    private Main app;
    private Game game;
    private ChessGUI gui;

    // ===== Dark Mode Palette =====
    private static final Color DARK_BG = new Color(18, 18, 22);
    private static final Color CARD_BG = new Color(32, 32, 38);
    private static final Color BORDER_COLOR = new Color(60, 60, 70);

    private static final Color TEXT_PRIMARY = new Color(235, 235, 240);
    private static final Color TEXT_SECONDARY = new Color(170, 170, 180);

    private static final Color ACCENT_GOLD = new Color(212, 175, 55);
    private static final Color ACCENT_RED = new Color(220, 70, 70);
    private static final Color ACCENT_GREEN = new Color(80, 200, 120);
    private static final Color ACCENT_BLUE = new Color(90, 140, 230);

    public GameOverFrame(Main app, Game game, String result,
                         int bonusPoints, int capturePoints, ChessGUI gui) {

        this.app = app;
        this.game = game;
        this.gui = gui;

        setTitle("Game Over");
        setSize(600, 670);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(DARK_BG);

        int totalPoints = capturePoints + bonusPoints;
        initComponents(result, bonusPoints, capturePoints, totalPoints);
    }

    private void initComponents(String result, int bonusPoints,
                                int capturePoints, int totalPoints) {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(DARK_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // ===== HEADER =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_BG);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));

        JLabel resultLabel = new JLabel("", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));

        Icon headerIcon;

        if (result.toLowerCase().contains("victory") || result.toLowerCase().contains("win")) {
            resultLabel.setText("VICTORY");
            resultLabel.setForeground(ACCENT_GOLD);
            headerIcon = UIManager.getIcon("OptionPane.informationIcon");
        } else if (result.toLowerCase().contains("defeat")) {
            resultLabel.setText("DEFEAT");
            resultLabel.setForeground(ACCENT_RED);
            headerIcon = UIManager.getIcon("OptionPane.errorIcon");
        } else if (result.toLowerCase().contains("resign")) {
            resultLabel.setText("RESIGNED");
            resultLabel.setForeground(TEXT_PRIMARY);
            headerIcon = UIManager.getIcon("OptionPane.warningIcon");
        } else {
            resultLabel.setText("DRAW");
            resultLabel.setForeground(TEXT_PRIMARY);
            headerIcon = UIManager.getIcon("OptionPane.questionIcon");
        }

        resultLabel.setIcon(headerIcon);
        resultLabel.setIconTextGap(15);

        headerPanel.add(resultLabel, BorderLayout.CENTER);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ===== DETAILS CARD =====
        JPanel detailsCard = new JPanel();
        detailsCard.setLayout(new BoxLayout(detailsCard, BoxLayout.Y_AXIS));
        detailsCard.setBackground(CARD_BG);
        detailsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));

        Player p1 = game.getPlayer1();
        Player p2 = game.getPlayer2();

        addTitle(detailsCard, "Game Statistics", ACCENT_GOLD);

        addDetailRow(detailsCard, "Players", p1.getName() + " vs " + p2.getName());
        addDetailRow(detailsCard, "Moves played",
                String.valueOf(game.getHistory().size()));

        addSeparator(detailsCard);

        addTitle(detailsCard, "Points", ACCENT_GREEN);

        addDetailRow(detailsCard, "Captures",
                formatPoints(capturePoints),
                capturePoints >= 0 ? ACCENT_GREEN : ACCENT_RED);

        addDetailRow(detailsCard, "Game bonus",
                formatPoints(bonusPoints),
                bonusPoints >= 0 ? ACCENT_GREEN : ACCENT_RED);

        addSeparator(detailsCard);

        JLabel total = new JLabel("Total Points: " + formatPoints(totalPoints));
        total.setFont(new Font("Segoe UI", Font.BOLD, 22));
        total.setForeground(totalPoints >= 0 ? ACCENT_GOLD : ACCENT_RED);
        total.setAlignmentX(Component.CENTER_ALIGNMENT);

        detailsCard.add(total);

        if (app.getCurrentUser() != null) {
            addSeparator(detailsCard);
            addDetailRow(detailsCard,
                    "Your total score",
                    String.valueOf(app.getCurrentUser().getPoints()),
                    ACCENT_GOLD);
        }

        mainPanel.add(detailsCard, BorderLayout.CENTER);

        // ===== BUTTONS =====
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        buttonPanel.setBackground(DARK_BG);

        JButton newGame = createButton("Play again",
                UIManager.getIcon("FileView.fileIcon"),
                ACCENT_BLUE);


        newGame.addActionListener(e -> {
            dispose();
            gui.showNewGameScreen();
        });

        JButton menu = createButton("Main Menu",
                UIManager.getIcon("FileView.directoryIcon"),
                BORDER_COLOR);


        menu.addActionListener(e -> {
            dispose();
            gui.showMainMenu();
        });

        JButton exit = createButton("Exit game",
                UIManager.getIcon("InternalFrame.closeIcon"),
                ACCENT_RED);


        exit.addActionListener(e -> gui.exit());

        buttonPanel.add(newGame);
        buttonPanel.add(menu);
        buttonPanel.add(exit);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    // ===== Helpers =====

    private void addTitle(JPanel panel, String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(12));
    }

    private void addSeparator(JPanel panel) {
        panel.add(Box.createVerticalStrut(15));
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR);
        panel.add(sep);
        panel.add(Box.createVerticalStrut(15));
    }

    private void addDetailRow(JPanel parent, String label, String value) {
        addDetailRow(parent, label, value, TEXT_SECONDARY);
    }

    private void addDetailRow(JPanel parent, String label,
                              String value, Color valueColor) {

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setBackground(CARD_BG);

        JLabel l = new JLabel(label + ": ");
        l.setForeground(TEXT_SECONDARY);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel v = new JLabel(value);
        v.setForeground(valueColor);
        v.setFont(new Font("Segoe UI", Font.BOLD, 14));

        row.add(l);
        row.add(v);

        parent.add(row);
        parent.add(Box.createVerticalStrut(8));
    }

    private JButton createButton(String text, Icon icon, Color bg) {
        JButton b = new JButton(text, icon);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(TEXT_PRIMARY);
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

    private String formatPoints(int p) {
        return (p >= 0 ? "+" : "") + p;
    }
}
