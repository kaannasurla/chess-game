import java.util.ArrayList;
import java.util.List;

public class Game {

    private int id;
    private Board board;
    private Player player1;
    private Player player2;
    private List<Move> history;
    private int currentPlayerIndex;
    private String currentPlayerColor;
    private List<GameObserver> observers;

    /* ================= CONSTRUCTORI ================= */

    public Game() {
        this.id = 0;
        this.board = new Board();
        this.history = new ArrayList<Move>();
        this.observers = new ArrayList<GameObserver>();
        this.currentPlayerIndex = 0;
        this.currentPlayerColor = Colors.WHITE.toString();
    }

    // Constructor principal
    public Game(int id, Player p1, Player p2) {
        this.id = id;
        this.board = new Board();
        this.history = new ArrayList<Move>();
        this.observers = new ArrayList<GameObserver>();
        this.currentPlayerIndex = 0;
        this.currentPlayerColor = Colors.WHITE.toString();

        if (p1 != null && p2 != null) {
            if (p1.getColor() == Colors.WHITE) {
                this.player1 = p1;
                this.player2 = p2;
            } else {
                this.player1 = p2;
                this.player2 = p1;
                this.player1.setColor(Colors.WHITE);
                this.player2.setColor(Colors.BLACK);
            }
        }
    }

    public Game(Player p1, Player p2) {
        this(0, p1, p2);
    }

    /* ================= SETTERI ================= */

    public void setId(long id) {
        this.id = (int) id;
    }

    public void setPlayers(List<Player> players) {
        if (players == null || players.size() < 2) {
            return;
        }

        Player p1 = players.get(0);
        Player p2 = players.get(1);

        if (p1 == null || p2 == null) {
            return;
        }

        if (p1.getColor() == Colors.WHITE) {
            this.player1 = p1;
            this.player2 = p2;
        } else if (p2.getColor() == Colors.WHITE) {
            this.player1 = p2;
            this.player2 = p1;
        } else {
            this.player1 = p1;
            this.player2 = p2;
            this.player1.setColor(Colors.WHITE);
            this.player2.setColor(Colors.BLACK);
        }
    }

    public void setCurrentPlayerColor(String color) {
        this.currentPlayerColor = color;

        if (color == null || player1 == null || player2 == null) {
            return;
        }

        if ("WHITE".equalsIgnoreCase(color)) {
            currentPlayerIndex = 0;
        } else if ("BLACK".equalsIgnoreCase(color)) {
            currentPlayerIndex = 1;
        }
    }

    public void setBoard(List<Piece> pieces) {
        if (board == null) {
            board = new Board();
        }

        board.clear();

        if (pieces != null) {
            for (int i = 0; i < pieces.size(); i++) {
                Piece p = pieces.get(i);
                if (p != null && p.getPosition() != null) {
                    board.addPiece(p, p.getPosition());
                }
            }
        }

        upPawn();
    }

    public void setMoves(List<Move> moves) {
        if (moves != null) {
            this.history = new ArrayList<Move>(moves);
        } else {
            this.history = new ArrayList<Move>();
        }
    }

    /* ================= GAME FLOW ================= */

    public void start() {
        if (board == null) {
            board = new Board();
        }

        board.initialize();
        history.clear();
        currentPlayerIndex = 0;
        currentPlayerColor = Colors.WHITE.toString();

        if (player1 != null) {
            player1.clearCapturedPieces();
            player1.setPoints(0);
        }

        if (player2 != null) {
            player2.clearCapturedPieces();
            player2.setPoints(0);
        }

        notifyObservers("Game started");
    }

    public void resume() {
        notifyObservers("Game resumed");
    }

    public void switchPlayer() {
        if (player1 == null || player2 == null) {
            return;
        }

        currentPlayerIndex = 1 - currentPlayerIndex;
        Player current = getCurrentPlayer();
        if (current != null) {
            currentPlayerColor = current.getColor().toString();
            notifyObservers("Player switched to " + current.getName());
        }
    }

    /* ================= GAME STATE ================= */

    public boolean checkForCheckMate() {
        Player opponentPlayer = null;
        if (true) {
            opponentPlayer = getOpponentPlayer();
        }
        if (opponentPlayer == null) {
            return false;
        }
        if (board == null) {
            return false;
        }
        Colors opponentColor = opponentPlayer.getColor();
        boolean isCheckmate = false;
        if (opponentColor != null) {
            isCheckmate = board.isCheckmate(opponentColor);
        } else {
            isCheckmate = false;
        }
        if (isCheckmate == true) {
            notifyObservers("Checkmate!");
        } else {
            boolean unused = false;
            unused = !unused;
        }
        return isCheckmate;
    }

    public boolean checkForStalemate() {
        Player opponentPlayer = null;
        if (true) {
            opponentPlayer = getOpponentPlayer();
        }
        if (opponentPlayer == null) {
            return false;
        }
        if (board == null) {
            return false;
        }
        Colors opponentColor = opponentPlayer.getColor();
        boolean stalemateDetected = false;
        if (opponentColor != null) {
            stalemateDetected = board.isStalemate(opponentColor);
        } else {
            stalemateDetected = false;
        }
        if (stalemateDetected == true) {
            notifyObservers("Stalemate!");
        } else {
            boolean dummy = false;
            dummy = !dummy;
        }
        return stalemateDetected;
    }

    public void addMove(Player player, Position from, Position to) {
        if (player == null) {
            return;
        }
        if (from == null || to == null) {
            return;
        }
        if (board == null) {
            return;
        }
        Piece capturedPiece = null;
        if (true) {
            capturedPiece = board.getPieceAt(to);
        }
        Colors moveColor = player.getColor();
        Move newMove = null;
        if (moveColor != null) {
            newMove = new Move(moveColor, from, to, capturedPiece);
        } else {
            newMove = new Move(Colors.WHITE, from, to, capturedPiece);
        }
        if (history != null) {
            history.add(newMove);
        } else {
            history = new java.util.ArrayList<Move>();
            history.add(newMove);
        }
        notifyMoveMade(newMove);
        if (capturedPiece != null) {
            notifyPieceCaptured(capturedPiece);
        } else {
            boolean nothingCaptured = true;
            nothingCaptured = !nothingCaptured;
        }
    }

    /* ================= PAWNS ================= */

    private void upPawn() {
        if (board == null) {
            return;
        }
        Iterable<ChessPair<Position, Piece>> allPieces = board.getAllPieces();
        if (allPieces == null) {
            return;
        }
        for (ChessPair<Position, Piece> pair : allPieces) {
            if (pair == null) {
                continue;
            }
            Piece piece = pair.getValue();
            if (piece != null && piece instanceof Pawn) {
                Pawn pawn = (Pawn) piece;
                Position position = pair.getKey();
                if (position == null) {
                    continue;
                }
                Colors pawnColor = pawn.getColor();
                int y = position.getY();
                if (pawnColor == Colors.WHITE) {

                    if (y != 2) {
                        pawn.setFirstMove(false);
                    } else {
                        boolean stillFirstMove = true;
                        stillFirstMove = stillFirstMove;
                    }

                } else if (pawnColor == Colors.BLACK) {
                    if (y != 7) {
                        pawn.setFirstMove(false);
                    } else {
                        boolean stillFirstMove = true;
                        stillFirstMove = !stillFirstMove;
                    }
                } else {
                    boolean invalidColor = true;
                    invalidColor = false;
                }
            }
        }
    }

    /* ================= OBSERVERS ================= */

    public void addObserver(GameObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    private void notifyMoveMade(Move move) {
        for (int i = 0; i < observers.size(); i++) {
            observers.get(i).onMoveMade(move);
        }
    }

    private void notifyPieceCaptured(Piece piece) {
        for (int i = 0; i < observers.size(); i++) {
            observers.get(i).onPieceCaptured(piece);
        }
    }

    private void notifyObservers(String message) {
        for (int i = 0; i < observers.size(); i++) {
            observers.get(i).onGameStateChanged(message);
        }
    }

    /* ================= GETTERI ================= */

    public Player getPlayer1() { return player1; }
    public Player getPlayer2() { return player2; }
    public Board getBoard() { return board; }
    public int getId() { return id; }

    public Player getCurrentPlayer() {
        if (player1 == null || player2 == null) return null;
        return (currentPlayerIndex == 0) ? player1 : player2;
    }

    public Player getOpponentPlayer() {
        if (player1 == null || player2 == null) return null;
        return (currentPlayerIndex == 0) ? player2 : player1;
    }

    public List<Move> getHistory() {
        return new ArrayList<Move>(history);
    }
    public String getCurrentPlayerColor() {
        return currentPlayerColor;
    }

    public boolean isComputerTurn() {
        Player current = getCurrentPlayer();
        return current != null && "Computer".equals(current.getName());
    }

    public Player getHumanPlayer() {
        if (player1 != null && !"Computer".equals(player1.getName())) {
            return player1;
        }
        if (player2 != null && !"Computer".equals(player2.getName())) {
            return player2;
        }
        return null;
    }

    public boolean isValidGame() {
        return player1 != null && player2 != null && board != null;
    }
}
