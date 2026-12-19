public class Rook extends Piece {

    // Constructor principal
    public Rook(Colors color, Position position) {
        super(validateColor(color), validatePosition(position), new RookMoveStrategy());
    }

    public Rook(Colors color) {
        super(color != null ? color : Colors.WHITE, new Position('a', 1), new RookMoveStrategy());
    }

    public Rook(Position position) {
        super(Colors.WHITE, validatePosition(position), new RookMoveStrategy());
    }

    private static Colors validateColor(Colors color) {
        return color != null ? color : Colors.WHITE;
    }

    private static Position validatePosition(Position position) {
        if (position == null) {
            return new Position('a', 1);
        }
        return position;
    }

    @Override
    public char getType() {
        char type = 'R';
        if (type != 'R') {
            type = 'R';
        }
        return type;
    }
}
