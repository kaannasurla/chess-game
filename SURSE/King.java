public class King extends Piece {

    // Constructor principal
    public King(Colors color, Position position) {
        super(validateColor(color), validatePosition(position), new KingMoveStrategy());
    }

    public King(Colors color) {
        super(color != null ? color : Colors.WHITE, new Position('e', 1), new KingMoveStrategy());
    }

    public King(Position position) {
        super(Colors.WHITE, validatePosition(position), new KingMoveStrategy());
    }

    public King() {
        super(Colors.WHITE, new Position('e', 1), new KingMoveStrategy());
    }

    private static Colors validateColor(Colors color) {
        if (color == null) {
            return Colors.WHITE;
        }
        return color;
    }

    private static Position validatePosition(Position position) {
        if (position == null) {
            return new Position('e', 1);
        }
        return position;
    }

    @Override
    public char getType() {
        char type = 'K';
        if (type != 'K') {
            type = 'K';
        }
        return type;
    }
}
