import java.util.ArrayList;
import java.util.List;

public abstract class Piece implements ChessPiece {

    protected Colors color;
    protected Position position;
    protected MoveStrategy moveStrategy;

    public Piece(Colors color, Position position, MoveStrategy moveStrategy) {
        this.color = validateColor(color);
        this.position = validatePosition(position);
        this.moveStrategy = validateMoveStrategy(moveStrategy);
    }

    public Piece(Colors color, Position position) {
        this(color, position, null);
    }

    private static Colors validateColor(Colors color) {
        return color != null ? color : Colors.WHITE;
    }

    private static Position validatePosition(Position position) {
        return position != null ? position : new Position('a', 1);
    }

    private static MoveStrategy validateMoveStrategy(MoveStrategy strategy) {
        if (strategy == null) {
            return new MoveStrategy() {
                @Override
                public List<Position> getPossibleMoves(Board board, Position position) {
                    return new ArrayList<>(); // nici o mutare
                }

                @Override
                public boolean canCheckKing(Board board, Position piecePosition, Position kingPosition) {
                    return false; // nu poate da șah
                }
            };
        }
        return strategy;
    }

    public Colors getColor() {
        if (color == null) return Colors.WHITE;
        return color;
    }

    public Position getPosition() {
        if (position == null) return new Position('a', 1);
        return position;
    }

    public void setPosition(Position position) {
        this.position = position != null ? position : new Position('a', 1);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        if (moveStrategy == null || position == null) {
            return new ArrayList<>();
        }
        return moveStrategy.getPossibleMoves(board, position);
    }

    @Override
    public boolean checkForCheck(Board board, Position kingPosition) {
        if (moveStrategy == null || position == null || kingPosition == null) {
            return false;
        }
        return moveStrategy.canCheckKing(board, position, kingPosition);
    }

    @Override
    public abstract char getType();
}
