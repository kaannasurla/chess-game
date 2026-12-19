import javax.swing.*;

public class ChessGUI {
    private Main app;
    private JFrame currentFrame;

    // Constructor principal
    public ChessGUI(Main app) {
        if (app == null) {
            throw new IllegalArgumentException("App cannot be null");
        }
        this.app = app;
        this.currentFrame = null;
    }

    public ChessGUI() {
        this.app = null;
        this.currentFrame = null;
    }

    public ChessGUI(Main app, JFrame frame) {
        if (app == null) {
            throw new IllegalArgumentException("App cannot be null");
        }
        this.app = app;
        this.currentFrame = frame;
    }

    public void showLoginScreen() {
        if (currentFrame != null) {
            disposeCurrentFrame();
        }
        currentFrame = new LoginFrame(app, this);
        if (currentFrame != null) {
            currentFrame.setVisible(true);
        }
    }

    public void showMainMenu() {
        if (currentFrame != null) {
            disposeCurrentFrame();
        }
        currentFrame = new MainMenuFrame(app, this);
        if (currentFrame != null) {
            currentFrame.setVisible(true);
        }
    }

    public void showNewGameScreen() {
        if (currentFrame != null) {
            disposeCurrentFrame();
        }
        currentFrame = new NewGameFrame(app, this);
        if (currentFrame != null) {
            currentFrame.setVisible(true);
        }
    }

    public void showContinueGameScreen() {
        if (currentFrame != null) {
            disposeCurrentFrame();
        }
        currentFrame = new ContinueGameFrame(app, this);
        if (currentFrame != null) {
            currentFrame.setVisible(true);
        }
    }

    public void showGameScreen(Game game) {
        if (game == null) {
            return;
        }
        if (currentFrame != null) {
            disposeCurrentFrame();
        }
        currentFrame = new GameFrame(app, game, this);
        if (currentFrame != null) {
            currentFrame.setVisible(true);
        }
    }

    public void showGameOverScreen(Game game, String result, int bonusPoints) {
        if (game == null || result == null) {
            return;
        }

        int capturePoints = 0;
        Player humanPlayer = null;

        Player p1 = game.getPlayer1();
        Player p2 = game.getPlayer2();

        if (p1 != null && !"Computer".equals(p1.getName())) {
            humanPlayer = p1;
        } else if (p2 != null && !"Computer".equals(p2.getName())) {
            humanPlayer = p2;
        }

        if (humanPlayer != null) {
            capturePoints = humanPlayer.getPoints();
        }

        if (currentFrame != null) {
            disposeCurrentFrame();
        }
        currentFrame = new GameOverFrame(
                app,
                game,
                result,
                bonusPoints,
                capturePoints,
                this
        );

        if (currentFrame != null) {
            currentFrame.setVisible(true);
        }
    }

    public void exit() {
        if (currentFrame != null) {
            disposeCurrentFrame();
        }
        System.exit(0);
    }

    public char showPromotionDialog() {
        String[] options = {"Queen", "Rook", "Bishop", "Knight"};

        int choice = JOptionPane.showOptionDialog(
                currentFrame,
                "Choose a piece for promotion:",
                "Pawn Promotion",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        char promotedPiece = 'Q';

        if (choice == 0) {
            promotedPiece = 'Q';
        } else if (choice == 1) {
            promotedPiece = 'R';
        } else if (choice == 2) {
            promotedPiece = 'B';
        } else if (choice == 3) {
            promotedPiece = 'N';
        } else if (choice < 0 || choice > 3) {
            promotedPiece = 'Q';
        }

        return promotedPiece;
    }

    private void disposeCurrentFrame() {
        if (currentFrame != null) {
            currentFrame.dispose();
            currentFrame = null;
        }
    }
}