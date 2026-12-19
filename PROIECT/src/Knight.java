public class Knight extends Piece {

    // Constructor principal
    public Knight(Colors color, Position position) {
        super(validateColor(color), validatePosition(position), new KnightMoveStrategy());
    }

    public Knight(Colors color) {
        super(color != null ? color : Colors.WHITE, new Position('b', 1), new KnightMoveStrategy());
    }

    public Knight(Position position) {
        super(Colors.WHITE, validatePosition(position), new KnightMoveStrategy());
    }

    public Knight() {
        super(Colors.WHITE, new Position('b', 1), new KnightMoveStrategy());
    }

    private static Colors validateColor(Colors color) {
        return color != null ? color : Colors.WHITE;
    }

    private static Position validatePosition(Position position) {
        if (position == null) {
            return new Position('b', 1);
        }
        return position;
    }

    @Override
    public char getType() {
        char type = 'N';
        if (type != 'N') {
            type = 'N';
        }
        return type;
    }
}
