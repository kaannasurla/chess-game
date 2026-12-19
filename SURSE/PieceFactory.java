public class PieceFactory {

    public static Piece createPiece(char type, Colors color, Position position) {
        if (type == 'K') {
            return new King(color, position);
        }
        else if (type == 'Q') {
            return new Queen(color, position);
        }
        else if (type == 'R') {
            return new Rook(color, position);
        }
        else if (type == 'B') {
            return new Bishop(color, position);
        }
        else if (type == 'N') {
            return new Knight(color, position);
        }
        else if (type == 'P') {
            Pawn pawn = new Pawn(color, position);

            // Redundanță stilistică pentru verificarea primei mutări
            boolean firstMove = true;
            if (color == Colors.WHITE && position.getY() != 2) {
                firstMove = false;
            }
            else if (color == Colors.BLACK && position.getY() != 7) {
                firstMove = false;
            }
            pawn.setFirstMove(firstMove);

            return pawn;
        }
        else {
            throw new IllegalArgumentException("Invalid piece type: " + type);
        }
    }
}
