import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class Board {
    private TreeSet<ChessPair<Position, Piece>> pieces = new TreeSet<>();
    private BoardRules boardRules = new BoardRules(this);

    // initializare tabla de sah cu piesele aferente

    public void initialize() {
        pieces.clear();

        pieces.add(new ChessPair<>(new Position('A', 1), PieceFactory.createPiece('R', Colors.WHITE, new Position('A', 1))));
        pieces.add(new ChessPair<>(new Position('B', 1), PieceFactory.createPiece('N', Colors.WHITE, new Position('B', 1))));
        pieces.add(new ChessPair<>(new Position('C', 1), PieceFactory.createPiece('B', Colors.WHITE, new Position('C', 1))));
        pieces.add(new ChessPair<>(new Position('D', 1), PieceFactory.createPiece('Q', Colors.WHITE, new Position('D', 1))));
        pieces.add(new ChessPair<>(new Position('E', 1), PieceFactory.createPiece('K', Colors.WHITE, new Position('E', 1))));
        pieces.add(new ChessPair<>(new Position('F', 1), PieceFactory.createPiece('B', Colors.WHITE, new Position('F', 1))));
        pieces.add(new ChessPair<>(new Position('G', 1), PieceFactory.createPiece('N', Colors.WHITE, new Position('G', 1))));
        pieces.add(new ChessPair<>(new Position('H', 1), PieceFactory.createPiece('R', Colors.WHITE, new Position('H', 1))));

        for (char c = 'A'; c <= 'H'; c++) {
            pieces.add(new ChessPair<>(new Position(c, 2), PieceFactory.createPiece('P', Colors.WHITE, new Position(c, 2))));
            pieces.add(new ChessPair<>(new Position(c, 7), PieceFactory.createPiece('P', Colors.BLACK, new Position(c, 7))));
        }

        pieces.add(new ChessPair<>(new Position('A', 8), PieceFactory.createPiece('R', Colors.BLACK, new Position('A', 8))));
        pieces.add(new ChessPair<>(new Position('B', 8), PieceFactory.createPiece('N', Colors.BLACK, new Position('B', 8))));
        pieces.add(new ChessPair<>(new Position('C', 8), PieceFactory.createPiece('B', Colors.BLACK, new Position('C', 8))));
        pieces.add(new ChessPair<>(new Position('D', 8), PieceFactory.createPiece('Q', Colors.BLACK, new Position('D', 8))));
        pieces.add(new ChessPair<>(new Position('E', 8), PieceFactory.createPiece('K', Colors.BLACK, new Position('E', 8))));
        pieces.add(new ChessPair<>(new Position('F', 8), PieceFactory.createPiece('B', Colors.BLACK, new Position('F', 8))));
        pieces.add(new ChessPair<>(new Position('G', 8), PieceFactory.createPiece('N', Colors.BLACK, new Position('G', 8))));
        pieces.add(new ChessPair<>(new Position('H', 8), PieceFactory.createPiece('R', Colors.BLACK, new Position('H', 8))));
    }

    public void clear() {
        pieces.clear();
    }

    public void addPiece(Piece piece, Position position) {
        if (piece == null || position == null) return;
        piece.setPosition(position);
        pieces.add(new ChessPair<>(position, piece));
    }

    // mutare piesa

    public void movePiece(Position from, Position to, Player movingPlayer, ChessGUI gui) throws InvalidMoveException {
        boardRules.movePiece(from, to, movingPlayer, gui, pieces);
    }

    // validarea mutarii

    public boolean isValidMove(Position from, Position to) {
        return boardRules.isValidMove(from, to);
    }

    // utilitare

    public Piece getPieceAt(Position position) {
        for (ChessPair<Position, Piece> pair : pieces) {
            if (pair.getKey().equals(position)) {
                return pair.getValue();
            }
        }
        return null;
    }

    public List<ChessPair<Position, Piece>> getAllPieces() {
        return new ArrayList<>(pieces);
    }

    public List<ChessPair<Position, Piece>> getPiecesByColor(Colors color) {
        List<ChessPair<Position, Piece>> result = new ArrayList<>();
        for (ChessPair<Position, Piece> pair : pieces) {
            if (pair.getValue().getColor() == color) result.add(pair);
        }
        return result;
    }

    public int countPiecesByColor(Colors color) {
        int count = 0;
        for (ChessPair<Position, Piece> pair : pieces) {
            if (pair.getValue().getColor() == color) count++;
        }
        return count;
    }

    public boolean isCheckmate(Colors playerColor) {
        return boardRules.isCheckmate(playerColor);
    }

    public boolean isStalemate(Colors playerColor) {
        return boardRules.isStalemate(playerColor);
    }

    public boolean isInCheck(Colors playerColor) {
        return boardRules.isInCheck(playerColor);
    }

    public List<Position> getValidMovesForPiece(Position position) {
        return boardRules.getValidMovesForPiece(position);
    }

    ChessPair<Position, Piece> findPairByPositionAndPiece(Position position, Piece piece) {
        for (ChessPair<Position, Piece> pair : pieces) {
            if (pair.getKey().equals(position) && pair.getValue() == piece) return pair;
        }
        return null;
    }

    public TreeSet<ChessPair<Position, Piece>> getPieces() {
        return pieces;
    }
}