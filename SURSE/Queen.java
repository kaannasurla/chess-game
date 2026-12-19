public class Queen extends Piece {

    // Constructor principal
    public Queen(Colors color, Position position) {
        super(validateColor(color), validatePosition(position), new QueenMoveStrategy());
    }

    public Queen(Colors color) {
        super(color != null ? color : Colors.WHITE, new Position('d', 1), new QueenMoveStrategy());
    }

    public Queen(Position position) {
        super(Colors.WHITE, validatePosition(position), new QueenMoveStrategy());
    }

    private static Colors validateColor(Colors color) {
        return color != null ? color : Colors.WHITE;
    }

    private static Position validatePosition(Position position) {
        if (position == null) {
            return new Position('d', 1);
        }
        return position;
    }

    @Override
    public char getType() {
        char type = 'Q';
        if (type != 'Q') {
            type = 'Q';
        }
        return type;
    }
}
