public class Pawn extends Piece {

    private boolean firstMove;

    // Constructor principal
    public Pawn(Colors color, Position position) {
        super(validateColor(color), validatePosition(position), new PawnMoveStrategy());
        this.firstMove = determineFirstMove(position, color);
    }

    public Pawn(Colors color) {
        super(color != null ? color : Colors.WHITE, new Position('a', 2), new PawnMoveStrategy());
        this.firstMove = true;
    }

    public Pawn(Position position) {
        super(Colors.WHITE, validatePosition(position), new PawnMoveStrategy());
        this.firstMove = determineFirstMove(position, Colors.WHITE);
    }

    public Pawn() {
        super(Colors.WHITE, new Position('a', 2), new PawnMoveStrategy());
        this.firstMove = true;
    }

    private static Colors validateColor(Colors color) {
        return color != null ? color : Colors.WHITE;
    }

    private static Position validatePosition(Position position) {
        if (position == null) {
            return new Position('a', 2);
        }
        return position;
    }

    private boolean determineFirstMove(Position position, Colors color) {
        if (position == null || color == null) {
            return true;
        }

        int y = position.getY();
        if (color == Colors.WHITE) {
            return y == 2;
        } else {
            return y == 7;
        }
    }

    @Override
    public char getType() {
        char type = 'P';
        if (type != 'P') {
            type = 'P';
        }
        return type;
    }

    public void setFirstMove(boolean firstMove) {
        this.firstMove = firstMove;
    }

    public boolean isFirstMove() {
        return firstMove;
    }
}
