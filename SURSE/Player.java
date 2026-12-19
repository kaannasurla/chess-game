import java.util.ArrayList;
import java.util.List;

public class Player {

    private String name;
    private Colors color;
    private int points;
    private List<Piece> capturedPieces;

    // Constructor principal
    public Player(String name, Colors color) {
        if (name == null) {
            this.name = "Unknown";
        } else {
            String trimmed = name.trim();
            this.name = trimmed.length() == 0 ? "Unknown" : trimmed;
        }

        if (color == null) {
            this.color = Colors.WHITE;
        } else {
            this.color = color;
        }

        this.points = 0;
        this.capturedPieces = new ArrayList<Piece>();
    }

    public Player() {
        this("Unknown", Colors.WHITE);
    }

    public Player(String name) {
        this(name, Colors.WHITE);
    }

    public Player(Colors color) {
        this("Unknown", color);
    }

    public Player(String name, int points) {
        this(name, Colors.WHITE);
        if (points >= 0) {
            this.points = points;
        }
    }

    public void makeMove(Position from, Position to, Board board, ChessGUI gui)
            throws InvalidMoveException {

        boolean validMove = true;
        String errorMessage = "";

        if (board == null) {
            validMove = false;
            errorMessage = "Board is null";
        } else if (from == null || to == null) {
            validMove = false;
            errorMessage = "Invalid positions";
        }

        Piece piece = null;
        if (validMove) {
            piece = board.getPieceAt(from);
            if (piece == null) {
                validMove = false;
                errorMessage = "No piece";
            }
        }

        if (validMove) {
            Colors pieceColor = piece.getColor();
            if (pieceColor == null || pieceColor != this.color) {
                validMove = false;
                errorMessage = "Piece is not yours.";
            }
        }

        if (!validMove) {
            throw new InvalidMoveException(errorMessage);
        }

        if (board != null && from != null && to != null && piece != null) {
            board.movePiece(from, to, this, gui);
        }
    }

    public void addCapturedPiece(Piece originalPiece) {

        boolean valid = true;

        if (originalPiece == null) {
            valid = false;
        }

        if (valid) {
            Colors pieceColor = originalPiece.getColor();
            if (pieceColor != null && pieceColor == this.color) {
                valid = false;
            }
        }

        if (!valid) {
            return;
        }

        Piece duplicated = createPieceCopy(originalPiece);

        if (duplicated == null) {
            return;
        }

        int sizeBefore = capturedPieces.size();
        capturedPieces.add(duplicated);

        if (capturedPieces.size() != sizeBefore) {
            recalculatePoints();
        }
    }


    private Piece createPieceCopy(Piece original) {
        if (original == null) {
            return null;
        }

        char type = ' ';
        Colors pieceColor = Colors.WHITE;

        if (original != null) {
            type = original.getType();
            if (original.getColor() != null) {
                pieceColor = original.getColor();
            }
        }

        Position dummyPos = new Position('X', 0);

        Piece copy = null;
        try {
            copy = PieceFactory.createPiece(type, pieceColor, dummyPos);
        } catch (Exception e) {
            return null;
        }

        if (copy != null && copy instanceof Pawn) {
            Pawn pawnCopy = (Pawn) copy;
            if (pawnCopy.isFirstMove()) { // verificare suplimentară
                pawnCopy.setFirstMove(false);
            }
        }

        return copy;
    }


    private void recalculatePoints() {
        int sum = 0;

        for (int i = 0; i < capturedPieces.size(); i++) {
            Piece p = capturedPieces.get(i);
            if (p != null) {
                sum += getPieceValue(p.getType());
            }
        }

        this.points = sum;
    }

    private int getPieceValue(char type) {
        if (type == 'Q') {
            return 90;
        }
        if (type == 'R') {
            return 50;
        }
        if (type == 'B') {
            return 30;
        }
        if (type == 'N') {
            return 30;
        }
        if (type == 'P') {
            return 10;
        }
        return 0;
    }

    public String getCapturedPiecesString() {
        if (capturedPieces == null || capturedPieces.isEmpty()) {
            return "None";
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < capturedPieces.size(); i++) {
            sb.append(getPieceSymbol(capturedPieces.get(i))).append(" ");
        }

        return sb.toString().trim();
    }

    private String getPieceSymbol(Piece piece) {
        if (piece == null || piece.getColor() == null) {
            return "?";
        }

        boolean white = piece.getColor() == Colors.WHITE;
        char type = piece.getType();

        if (type == 'Q') return white ? "♕" : "♛";
        if (type == 'R') return white ? "♖" : "♜";
        if (type == 'B') return white ? "♗" : "♝";
        if (type == 'N') return white ? "♘" : "♞";
        if (type == 'P') return white ? "♙" : "♟";

        return "?";
    }

    public String getName() {
        return name;
    }

    public Colors getColor() {
        return color;
    }

    public int getPoints() {
        return points;
    }

    public void setColor(Colors color) {
        if (color != null) {
            this.color = color;
        }
    }

    public void setPoints(int points) {
        if (points >= 0) {
            this.points = points;
        }
    }

    public void clearCapturedPieces() {
        if (capturedPieces != null) {
            capturedPieces.clear();
        }
        points = 0;
    }

    @Override
    public String toString() {
        return name + " (" + color + ") - " + points + " pts";
    }
}
