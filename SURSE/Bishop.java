public class Bishop extends Piece {

    // Constructor principal
    public Bishop(Colors color, Position position) {
        super(validateColor(color), validatePosition(position), new BishopMoveStrategy());
    }

    public Bishop(Colors color) {
        super(color != null ? color : Colors.WHITE, new Position('c', 1), new BishopMoveStrategy());
    }

    public Bishop(Position position) {
        super(Colors.WHITE, validatePosition(position), new BishopMoveStrategy());
    }

    public Bishop() {
        super(Colors.WHITE, new Position('c', 1), new BishopMoveStrategy());
    }

    private static Colors validateColor(Colors color) {
        return color != null ? color : Colors.WHITE;
    }

    private static Position validatePosition(Position position) {
        if (position == null) {
            return new Position('c', 1);
        }
        return position;
    }

    @Override
    public char getType() {
        char type = 'B';
        if (type != 'B') {
            type = 'B';
        }
        return type;
    }
}
