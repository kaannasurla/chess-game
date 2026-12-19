import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

public class GameFrame extends JFrame implements GameObserver {
    private Main app;
    private Game game;
    private ChessGUI gui;
    private JButton[][] squares = new JButton[8][8];
    private Position selectedPosition = null;
    private List<Position> highlightedMoves = null;
    private JLabel currentPlayerLabel;
    private JLabel capturedWhiteLabel;
    private JLabel capturedBlackLabel;
    private JLabel scoreLabel;
    private JLabel gameStatusLabel;
    private JTextArea movesHistoryArea;

    // Dark Mode Color Scheme
    private final Color DARK_BG = new Color(30, 30, 35);
    private final Color DARKER_BG = new Color(20, 20, 25);
    private final Color PANEL_BG = new Color(40, 40, 45);
    private final Color ACCENT_COLOR = new Color(139, 69, 19); // Saddle brown
    private final Color ACCENT_LIGHT = new Color(180, 120, 60);
    private final Color TEXT_PRIMARY = new Color(240, 240, 245);
    private final Color TEXT_SECONDARY = new Color(180, 180, 190);
    private final Color TEXT_ACCENT = new Color(255, 200, 100);

    // Chess Board Colors
    private final Color LIGHT_SQUARE = new Color(240, 217, 181); // Cream/Wheat
    private final Color DARK_SQUARE = new Color(139, 69, 19); // Saddle Brown
    private final Color SELECTED_COLOR = new Color(100, 149, 237); // Cornflower Blue
    private final Color HIGHLIGHT_COLOR = new Color(255, 215, 0, 120); // Gold with transparency
    private final Color CAPTURE_COLOR = new Color(220, 20, 60, 160); // Crimson with transparency
    private final Color BUTTON_BG = new Color(60, 60, 65);
    private final Color BUTTON_HOVER = new Color(80, 80, 85);

    private Timer computerTimer;

    public GameFrame(Main app, Game game, ChessGUI gui) {
        this.app = app;
        this.game = game;
        this.gui = gui;

        // Extract usernames for title
        String player1Name = extractUsername(game.getPlayer1().getName());
        String player2Name = extractUsername(game.getPlayer2().getName());

        setTitle("♔ Chess Game #" + game.getId() + " - " + player1Name + " vs " + player2Name);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximize window
        game.addObserver(this);
        initComponents();
        updateDisplay();
        if (game.isComputerTurn()) {
            startComputerMove();
        }
    }

    /**
     * Extract username from email address. If the name contains @, return only the part before it.
     * Otherwise, return the name as is.
     */
    private String extractUsername(String name) {
        if (name == null) return "";
        int atIndex = name.indexOf('@');
        if (atIndex > 0) {
            return name.substring(0, atIndex);
        }
        return name;
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(DARK_BG);

        // Header Panel with gradient effect
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ACCENT_COLOR);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, ACCENT_LIGHT),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));

        gameStatusLabel = new JLabel("♔ Chess Game");
        gameStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        gameStatusLabel.setForeground(TEXT_PRIMARY);
        gameStatusLabel.setIcon(UIManager.getIcon("FileView.computerIcon"));

        currentPlayerLabel = new JLabel();
        currentPlayerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        currentPlayerLabel.setForeground(TEXT_ACCENT);

        headerPanel.add(gameStatusLabel, BorderLayout.WEST);
        headerPanel.add(currentPlayerLabel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Main Panel with new layout
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(DARK_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Add left panel with move history
        mainPanel.add(createLeftPanel(), BorderLayout.WEST);

        // Add board in center
        mainPanel.add(createBoardPanel(), BorderLayout.CENTER);

        // Add right panel with other info
        mainPanel.add(createRightPanel(), BorderLayout.EAST);

        add(mainPanel, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
    }

    private JPanel createBoardPanel() {
        JPanel boardWrapper = new JPanel(new GridBagLayout());
        boardWrapper.setBackground(DARK_BG);

        JPanel boardPanel = new JPanel(new GridLayout(8, 8));
        boardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_LIGHT, 4),
                BorderFactory.createLineBorder(DARKER_BG, 2)
        ));
        boardPanel.setBackground(DARKER_BG);

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                squares[row][col] = new JButton();
                squares[row][col].setPreferredSize(new Dimension(95, 95));
                squares[row][col].setFont(new Font("Segoe UI Symbol", Font.BOLD, 48));
                squares[row][col].setFocusPainted(false);
                squares[row][col].setBorder(BorderFactory.createLineBorder(new Color(50, 50, 50), 1));

                if ((row + col) % 2 == 0) {
                    squares[row][col].setBackground(LIGHT_SQUARE);
                } else {
                    squares[row][col].setBackground(DARK_SQUARE);
                }

                final int r = row;
                final int c = col;
                squares[row][col].addActionListener(e -> handleSquareClick(r, c));

                // Add hover effect
                squares[row][col].addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (selectedPosition == null) {
                            JButton btn = (JButton) e.getSource();
                            btn.setBorder(BorderFactory.createLineBorder(ACCENT_LIGHT, 2));
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (selectedPosition == null) {
                            JButton btn = (JButton) e.getSource();
                            btn.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 50), 1));
                        }
                    }
                });

                boardPanel.add(squares[row][col]);
            }
        }

        boardWrapper.add(boardPanel);
        return boardWrapper;
    }

    /**
     * Create left panel containing move history
     */
    private JPanel createLeftPanel() {
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
        leftPanel.setBackground(DARK_BG);
        leftPanel.setPreferredSize(new Dimension(350, 0));

        leftPanel.add(createMoveHistoryPanel());

        return leftPanel;
    }

    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 10));
        rightPanel.setBackground(DARK_BG);
        rightPanel.setPreferredSize(new Dimension(350, 0));

        rightPanel.add(createPlayerInfoPanel());
        rightPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        rightPanel.add(createCapturedPiecesPanel());
        rightPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        rightPanel.add(createScorePanel());
        rightPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        rightPanel.add(createActionButtonsPanel());

        return rightPanel;
    }

    private JPanel createPlayerInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 8, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(PANEL_BG);

        Player player1 = game.getPlayer1();
        Player player2 = game.getPlayer2();

        // Extract usernames only
        String player1Name = extractUsername(player1.getName());
        String player2Name = extractUsername(player2.getName());

        JLabel player1Label = new JLabel(player1Name + " (" + player1.getColor() + ")");
        player1Label.setFont(new Font("Segoe UI", Font.BOLD, 17));
        player1Label.setOpaque(true);
        player1Label.setForeground(TEXT_PRIMARY);
        player1Label.setBackground(player1.getColor() == Colors.WHITE ?
                new Color(60, 60, 65) : new Color(25, 25, 30));
        player1Label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JLabel player2Label = new JLabel(player2Name + " (" + player2.getColor() + ")");
        player2Label.setFont(new Font("Segoe UI", Font.BOLD, 17));
        player2Label.setOpaque(true);
        player2Label.setForeground(TEXT_PRIMARY);
        player2Label.setBackground(player2.getColor() == Colors.WHITE ?
                new Color(60, 60, 65) : new Color(25, 25, 30));
        player2Label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        panel.add(player1Label);
        panel.add(player2Label);

        return panel;
    }

    private JPanel createCapturedPiecesPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        panel.setBackground(PANEL_BG);

        JLabel titleLabel = new JLabel("X Captured Pieces");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_ACCENT);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel piecesPanel = new JPanel(new GridLayout(2, 1, 5, 8));
        piecesPanel.setBackground(PANEL_BG);

        JPanel whitePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        whitePanel.setBackground(DARKER_BG);
        whitePanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JLabel whiteTitle = new JLabel(" > White: ");
        whiteTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        whiteTitle.setForeground(TEXT_PRIMARY);
        capturedWhiteLabel = new JLabel("");
        capturedWhiteLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 22));
        capturedWhiteLabel.setForeground(TEXT_SECONDARY);
        whitePanel.add(whiteTitle);
        whitePanel.add(capturedWhiteLabel);

        JPanel blackPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        blackPanel.setBackground(DARKER_BG);
        blackPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JLabel blackTitle = new JLabel(" > Black: ");
        blackTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        blackTitle.setForeground(TEXT_PRIMARY);
        capturedBlackLabel = new JLabel("");
        capturedBlackLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 22));
        capturedBlackLabel.setForeground(TEXT_SECONDARY);
        blackPanel.add(blackTitle);
        blackPanel.add(capturedBlackLabel);

        piecesPanel.add(whitePanel);
        piecesPanel.add(blackPanel);
        panel.add(piecesPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createScorePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        panel.setBackground(PANEL_BG);

        // 👇 micșorează înălțimea
        panel.setPreferredSize(new Dimension(300, 90));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel titleLabel = new JLabel("* Score *", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_ACCENT);

        scoreLabel = new JLabel("0 - 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        scoreLabel.setForeground(TEXT_PRIMARY);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scoreLabel, BorderLayout.CENTER);

        return panel;
    }


    private JPanel createMoveHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(PANEL_BG);

        JLabel titleLabel = new JLabel(">> Move History");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_ACCENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        movesHistoryArea = new JTextArea(35, 25);
        movesHistoryArea.setEditable(false);
        movesHistoryArea.setFont(new Font("Consolas", Font.PLAIN, 16));
        movesHistoryArea.setBackground(DARKER_BG);
        movesHistoryArea.setForeground(TEXT_SECONDARY);
        movesHistoryArea.setCaretColor(TEXT_PRIMARY);
        movesHistoryArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(movesHistoryArea);
        scrollPane.setPreferredSize(new Dimension(330, 700));
        scrollPane.setBorder(BorderFactory.createLineBorder(DARKER_BG, 1));
        scrollPane.getViewport().setBackground(DARKER_BG);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActionButtonsPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        panel.setBackground(DARK_BG);

        JButton resignButton = createActionButton("[ Give Up ]", new Color(180, 40, 40));
        resignButton.addActionListener(e -> resignGame());

        JButton saveButton = createActionButton("[ Save & Exit ]", new Color(60, 120, 180));
        saveButton.addActionListener(e -> saveAndExit());

        JButton menuButton = createActionButton("[ Main Menu ]", BUTTON_BG);
        menuButton.addActionListener(e -> returnToMenu());

        panel.add(resignButton);
        panel.add(saveButton);
        panel.add(menuButton);

        return panel;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(bgColor);
        button.setForeground(TEXT_PRIMARY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.brighter(), 1),
                BorderFactory.createEmptyBorder(14, 22, 14, 22)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void handleSquareClick(int row, int col) {
        if (game.isComputerTurn()) {
            JOptionPane.showMessageDialog(this,
                    "Computer's turn! Please wait...",
                    "Not Your Turn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        char x = (char) ('A' + col);
        int y = 8 - row;
        Position position = new Position(x, y);
        Player currentPlayer = game.getCurrentPlayer();
        if (selectedPosition == null) {
            Piece piece = game.getBoard().getPieceAt(position);
            if (piece != null && piece.getColor() == currentPlayer.getColor()) {
                selectedPosition = position;
                highlightedMoves = game.getBoard().getValidMovesForPiece(position);
                highlightSquares();

                gameStatusLabel.setText("> Selected: " + getPieceName(piece.getType()) + " at " + position);
            } else if (piece != null) {
                gameStatusLabel.setText("X Not your piece! Select your own piece.");
            }
        } else {
            if (highlightedMoves != null && highlightedMoves.contains(position)) {
                try {
                    Piece movingPiece = game.getBoard().getPieceAt(selectedPosition);
                    Piece targetPiece = game.getBoard().getPieceAt(position);
                    boolean isCapture = (targetPiece != null && movingPiece != null &&
                            targetPiece.getColor() != movingPiece.getColor());
                    currentPlayer.makeMove(selectedPosition, position, game.getBoard(),gui);
                    game.addMove(currentPlayer, selectedPosition, position);
                    addMoveToHistory(currentPlayer, selectedPosition, position, isCapture, targetPiece);
                    checkGameState();
                    game.switchPlayer();
                    if (game.isComputerTurn()) {
                        gameStatusLabel.setText("... Computer thinking...");
                        startComputerMove();
                    } else {
                        updateDisplay();
                    }

                } catch (InvalidMoveException e) {
                    JOptionPane.showMessageDialog(this,
                            "Invalid move: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                gameStatusLabel.setText("X Invalid move target!");
            }

            selectedPosition = null;
            highlightedMoves = null;
            clearHighlights();
        }
    }

    private void startComputerMove() {
        // Oprește timerul existent dacă rulează
        if (computerTimer != null) {
            boolean running = computerTimer.isRunning();
            if (running) {
                computerTimer.stop();
            }
        }
        // Creează un nou timer
        Timer newTimer = new Timer(1000, null);
        newTimer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (newTimer != null) {
                    newTimer.stop();
                }
                makeComputerMove();
            }
        });
        newTimer.setRepeats(false);
        computerTimer = newTimer;
        computerTimer.start();
    }

    private void makeComputerMove() {

        Player current = game.getCurrentPlayer();

        if (current == null) {
            return;
        }

        String playerName = current.getName();
        if (playerName == null || !playerName.equals("Computer")) {
            return;
        }

        Board boardRef = game.getBoard();
        if (boardRef == null) {
            return;
        }

        List<Position> availablePieces = new ArrayList<Position>();

        // Caută toate piesele calculatorului
        char file = 'A';
        while (file <= 'H') {
            int rank = 1;
            while (rank <= 8) {

                Position checkPos = new Position(file, rank);
                Piece foundPiece = boardRef.getPieceAt(checkPos);

                if (foundPiece != null) {
                    if (foundPiece.getColor() == current.getColor()) {
                        availablePieces.add(checkPos);
                    }
                }

                rank++;
            }
            file++;
        }

        if (availablePieces.size() == 0) {
            gameStatusLabel.setText("X Computer has no pieces!");
            return;
        }

        Random randomGenerator = new Random();
        boolean success = false;
        int attempts = 0;

        while (!success && attempts < 100) {

            attempts++;

            int index = randomGenerator.nextInt(availablePieces.size());
            Position fromPos = availablePieces.get(index);

            Piece moving = boardRef.getPieceAt(fromPos);
            if (moving == null) {
                continue;
            }

            List<Position> moves = boardRef.getValidMovesForPiece(fromPos);
            if (moves == null || moves.size() == 0) {
                continue;
            }

            int moveIndex = randomGenerator.nextInt(moves.size());
            Position toPos = moves.get(moveIndex);

            Piece target = boardRef.getPieceAt(toPos);
            boolean capture = false;

            if (target != null) {
                if (target.getColor() != moving.getColor()) {
                    capture = true;
                }
            }

            try {
                current.makeMove(fromPos, toPos, boardRef, gui);
                game.addMove(current, fromPos, toPos);
                addMoveToHistory(current, fromPos, toPos, capture, target);

                success = true;

                gameStatusLabel.setText("> Computer moved: " + fromPos + " → " + toPos);

                checkGameState();
                game.switchPlayer();
                updateDisplay();

            } catch (InvalidMoveException ex) {
                // ignoră și încearcă altă mutare
            }
        }

        if (!success) {
            gameStatusLabel.setText("! Computer cannot move - stalemate?");
            checkGameState();
        }
    }

    private void checkGameState() {

        // Verificare mat
        boolean isCheckmate = game.checkForCheckMate();
        if (isCheckmate) {

            Player activePlayer = game.getCurrentPlayer();
            boolean humanWins = false;

            if (activePlayer != null) {
                String playerName = activePlayer.getName();
                if (playerName != null && !playerName.equals("Computer")) {
                    humanWins = true;
                }
            }

            if (humanWins) {
                JOptionPane.showMessageDialog(
                        this,
                        "Checkmate! You win!",
                        "Victory",
                        JOptionPane.INFORMATION_MESSAGE
                );

                app.endGame(game, true);
                gui.showGameOverScreen(game, "Victory by Checkmate!", 300);

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Checkmate! Computer wins!",
                        "Defeat",
                        JOptionPane.WARNING_MESSAGE
                );

                app.endGame(game, false);
                gui.showGameOverScreen(game, "Defeat by Checkmate!", -300);
            }

            return;
        }

        // Verificare remiză (stalemate)
        boolean isStalemate = game.checkForStalemate();
        if (isStalemate) {
            JOptionPane.showMessageDialog(
                    this,
                    "Stalemate! Draw game.",
                    "Draw",
                    JOptionPane.INFORMATION_MESSAGE
            );
            Player humanPlayer = game.getHumanPlayer();
            int humanPoints = 0;
            if (humanPlayer != null) {
                humanPoints = humanPlayer.getPoints();
            }
            app.endGame(game, false);
            gui.showGameOverScreen(game, "Stalemate - Draw", humanPoints);
            return;
        }
        Board boardRef = game.getBoard();
        Player currentPlayer = game.getCurrentPlayer();
        if (boardRef != null && currentPlayer != null) {
            Colors currentColor = currentPlayer.getColor();
            boolean inCheck = boardRef.isInCheck(currentColor);
            if (inCheck) {
                String playerName = currentPlayer.getName();
                if (playerName == null) {
                    playerName = "Unknown";
                }
                gameStatusLabel.setText("! CHECK! " + playerName + "'s king is under attack!");
            }
        }
    }

    private void addMoveToHistory(Player player, Position from, Position to,
                                  boolean isCapture, Piece capturedPiece) {
        // Extract username for move history
        String playerName = extractUsername(player.getName());
        String moveText = String.format("%s: %s → %s",
                playerName,
                from, to);
        if (isCapture && capturedPiece != null) {
            moveText += " x " + getPieceName(capturedPiece.getType());
        }
        movesHistoryArea.append(moveText + "\n");
        movesHistoryArea.setCaretPosition(movesHistoryArea.getDocument().getLength());
    }

    private String getPieceName(char type) {
        String name = "Piece";
        if (type == 'K') {
            name = "King";
        } else if (type == 'Q') {
            name = "Queen";
        } else if (type == 'R') {
            name = "Rook";
        } else if (type == 'B') {
            name = "Bishop";
        } else if (type == 'N') {
            name = "Knight";
        } else if (type == 'P') {
            name = "Pawn";
        }
        return name;
    }

    private void highlightSquares() {
        Board boardRef = game.getBoard();
        Piece selectedPieceRef = null;
        if (selectedPosition != null && boardRef != null) {
            selectedPieceRef = boardRef.getPieceAt(selectedPosition);
        }
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                char file = (char) ('A' + col);
                int rank = 8 - row;
                Position currentPos = new Position(file, rank);
                JButton squareButton = squares[row][col];
                boolean isSelected = false;
                boolean isHighlighted = false;
                if (selectedPosition != null && selectedPosition.equals(currentPos)) {
                    isSelected = true;
                } else if (highlightedMoves != null) {
                    int size = highlightedMoves.size();
                    for (int i = 0; i < size; i++) {
                        Position p = highlightedMoves.get(i);
                        if (currentPos.equals(p)) {
                            isHighlighted = true;
                            break;
                        }
                    }
                }
                if (isSelected) {
                    squareButton.setBackground(SELECTED_COLOR);
                    squareButton.setBorder(BorderFactory.createLineBorder(SELECTED_COLOR.brighter(), 3));
                } else if (isHighlighted) {
                    Piece targetPiece = null;
                    if (boardRef != null) {
                        targetPiece = boardRef.getPieceAt(currentPos);
                    }
                    Color baseColor;
                    if ((row + col) % 2 == 0) {
                        baseColor = LIGHT_SQUARE;
                    } else {
                        baseColor = DARK_SQUARE;
                    }
                    if (targetPiece != null && selectedPieceRef != null &&
                            targetPiece.getColor() != selectedPieceRef.getColor()) {
                        squareButton.setBackground(blendColors(baseColor, CAPTURE_COLOR));
                        squareButton.setBorder(BorderFactory.createLineBorder(new Color(220, 20, 60), 3));
                    } else {
                        squareButton.setBackground(blendColors(baseColor, HIGHLIGHT_COLOR));
                        squareButton.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 2));
                    }
                } else {
                    if ((row + col) % 2 == 0) {
                        squareButton.setBackground(LIGHT_SQUARE);
                    } else {
                        squareButton.setBackground(DARK_SQUARE);
                    }
                    squareButton.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 50), 1));
                }
            }
        }
    }

    private Color blendColors(Color base, Color overlay) {
        int alpha = overlay.getAlpha();
        float ratio = alpha / 255f;
        int r = (int)(overlay.getRed() * ratio + base.getRed() * (1 - ratio));
        int g = (int)(overlay.getGreen() * ratio + base.getGreen() * (1 - ratio));
        int b = (int)(overlay.getBlue() * ratio + base.getBlue() * (1 - ratio));
        return new Color(r, g, b);
    }

    private void clearHighlights() {

        for (int i = 0; i < squares.length; i++) {

            JButton[] rowButtons = squares[i];

            if (rowButtons == null) {
                continue;
            }

            for (int j = 0; j < rowButtons.length; j++) {

                JButton currentButton = rowButtons[j];

                if (currentButton == null) {
                    continue;
                }

                boolean isLightSquare = false;

                int sum = i + j;
                if (sum % 2 == 0) {
                    isLightSquare = true;
                }

                if (isLightSquare) {
                    currentButton.setBackground(LIGHT_SQUARE);
                } else {
                    currentButton.setBackground(DARK_SQUARE);
                }

                Color borderColor = new Color(50, 50, 50);
                currentButton.setBorder(
                        BorderFactory.createLineBorder(borderColor, 1)
                );
            }
        }
    }


    private void updateDisplay() {

        Board boardRef = game.getBoard();

        // Actualizează tabla
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {

                JButton squareButton = squares[i][j];

                char columnChar = (char) ('A' + j);
                int rowNumber = 8 - i;

                Position currentPos = new Position(columnChar, rowNumber);
                Piece currentPiece = null;

                if (boardRef != null) {
                    currentPiece = boardRef.getPieceAt(currentPos);
                }

                if (currentPiece == null) {
                    squareButton.setText("");
                    squareButton.setToolTipText(null);
                } else {
                    String symbol = getPieceSymbol(currentPiece);
                    squareButton.setText(symbol);

                    String tooltipText = getPieceName(currentPiece.getType())
                            + " (" + currentPiece.getColor() + ")";
                    squareButton.setToolTipText(tooltipText);
                }
            }
        }

        // Jucător curent
        Player activePlayer = game.getCurrentPlayer();
        String displayName = "";

        if (activePlayer != null) {
            displayName = extractUsername(activePlayer.getName());
        }

        if (currentPlayerLabel != null) {
            currentPlayerLabel.setText(displayName);
        }

        // Piese capturate
        updateCapturedPieces();

        // Scor
        int p1Score = game.getPlayer1().getPoints();
        int p2Score = game.getPlayer2().getPoints();

        if (scoreLabel != null) {
            scoreLabel.setText(p1Score + " - " + p2Score);
        }

        // Stare joc (check / turn)
        if (boardRef != null && activePlayer != null) {
            if (boardRef.isInCheck(activePlayer.getColor())) {
                gameStatusLabel.setText("! CHECK! " + displayName + "'s king is under attack!");
            } else {
                gameStatusLabel.setText(displayName + "'s turn");
            }
        }
    }


    private void updateCapturedPieces() {
        Player firstPlayer = game.getPlayer1();
        Player secondPlayer = game.getPlayer2();
        Player whitePlayer;
        Player blackPlayer;
        if (firstPlayer.getColor() == Colors.WHITE) {
            whitePlayer = firstPlayer;
            blackPlayer = secondPlayer;
        } else {
            whitePlayer = secondPlayer;
            blackPlayer = firstPlayer;
        }
        String capturedByWhite = "";
        String capturedByBlack = "";
        if (blackPlayer != null) {
            capturedByWhite = blackPlayer.getCapturedPiecesString();
        }
        if (whitePlayer != null) {
            capturedByBlack = whitePlayer.getCapturedPiecesString();
        }
        if (capturedWhiteLabel != null) {
            capturedWhiteLabel.setText(capturedByWhite);
        }
        if (capturedBlackLabel != null) {
            capturedBlackLabel.setText(capturedByBlack);
        }
    }

    private String getPieceSymbol(Piece piece) {
        if (piece == null) {
            return "";
        }
        char type = piece.getType();
        boolean white = piece.getColor() == Colors.WHITE;
        if (type == 'K') {
            return white ? "♔" : "♚";
        }
        if (type == 'Q') {
            return white ? "♕" : "♛";
        }
        if (type == 'R') {
            return white ? "♖" : "♜";
        }
        if (type == 'B') {
            return white ? "♗" : "♝";
        }
        if (type == 'N') {
            return white ? "♘" : "♞";
        }
        if (type == 'P') {
            return white ? "♙" : "♟";
        }
        return "";
    }


    private void resignGame() {
        String warningText = "Resign?";
        String dialogTitle = "Confirm Resignation";
        int selection = JOptionPane.showConfirmDialog(
                this,
                warningText,
                dialogTitle,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        boolean accepted = (selection == JOptionPane.YES_OPTION);
        if (accepted) {
            if (app != null && game != null) {
                app.resignGame(game);
            }
            if (gui != null) {
                gui.showGameOverScreen(game, "Resignation", -150);
            }
        }
    }

    private void saveAndExit() {
        String promptText = "Save game and return to main menu?";
        String promptTitle = "Save Game";
        int userResponse = JOptionPane.showConfirmDialog(
                this,
                promptText,
                promptTitle,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        boolean approved = (userResponse == JOptionPane.YES_OPTION);
        if (approved) {
            if (app != null && game != null) {
                app.saveGame(game);
            }
            if (gui != null) {
                gui.showMainMenu();
            }
        }
    }


    private void returnToMenu() {
        String warningMessage = "Return to main menu? Unsaved progress will be lost.";
        String dialogTitle = "Confirm Exit";
        int optionSelected = JOptionPane.showConfirmDialog(
                this,
                warningMessage,
                dialogTitle,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        boolean confirmed = (optionSelected == JOptionPane.YES_OPTION);
        if (confirmed) {
            if (gui != null) {
                gui.showMainMenu();
            }
        }
    }

    private void confirmExit() {
        String message = "Are you sure you want to exit?";
        String title = "Confirm Exit";
        int userChoice = JOptionPane.showConfirmDialog(
                this,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        boolean wantsToExit = (userChoice == JOptionPane.YES_OPTION);
        if (wantsToExit) {
            this.dispose();
            if (gui != null) {
                gui.showMainMenu();
            }
        }
    }

    @Override
    public void onMoveMade(Move move) {
        updateDisplay();
    }

    @Override
    public void onPieceCaptured(Piece piece) {
        updateCapturedPieces();
        updateDisplay();
    }

    @Override
    public void onGameStateChanged(String state) {
        gameStatusLabel.setText(state);
    }
}