import java.util.ArrayList;
import java.util.List;

public class QueenMoveStrategy implements MoveStrategy {
    private static final int BOARD_SIZE = 8;
    private static final int[][] DIRECTION_VECTORS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    @Override
    public List<Position> getPossibleMoves(Board board, Position currentPos) {
        List<Position> validMoves = new ArrayList<>();
        int startX = convertFileToIndex(currentPos.getX());
        int startY = convertRankToIndex(currentPos.getY());

        for (int[] direction : DIRECTION_VECTORS) {
            exploreDirection(board, currentPos, startX, startY, direction[0], direction[1], validMoves);
        }

        return validMoves;
    }

    private void exploreDirection(Board board, Position currentPos, int startX, int startY,
                                  int dx, int dy, List<Position> validMoves) {
        Colors currentPieceColor = getPieceColor(board, currentPos);

        for (int step = 1; step < BOARD_SIZE; step++) {
            int newX = startX + dx * step;
            int newY = startY + dy * step;

            if (!isWithinBoardBounds(newX, newY)) {
                break;
            }

            Position newPosition = createPositionFromIndices(newX, newY);
            Piece targetPiece = board.getPieceAt(newPosition);

            if (targetPiece == null) {
                validMoves.add(newPosition);
            } else {
                if (targetPiece.getColor() != currentPieceColor) {
                    validMoves.add(newPosition);
                }
                break;
            }
        }
    }

    @Override
    public boolean canCheckKing(Board board, Position currentPos, Position kingPos) {
        // Directly check if queen can reach king's position without generating all moves
        return canAttackPosition(board, currentPos, kingPos);
    }

    private boolean canAttackPosition(Board board, Position attackerPos, Position targetPos) {
        int attackerX = convertFileToIndex(attackerPos.getX());
        int attackerY = convertRankToIndex(attackerPos.getY());
        int targetX = convertFileToIndex(targetPos.getX());
        int targetY = convertRankToIndex(targetPos.getY());

        // Check if target is in a straight line (same file, same rank, or diagonal)
        if (attackerX != targetX && attackerY != targetY &&
                Math.abs(attackerX - targetX) != Math.abs(attackerY - targetY)) {
            return false;
        }

        // Determine direction vector
        int dx = Integer.compare(targetX, attackerX);
        int dy = Integer.compare(targetY, attackerY);

        // Check all squares along the path
        int currentX = attackerX + dx;
        int currentY = attackerY + dy;

        while (currentX != targetX || currentY != targetY) {
            Position intermediatePos = createPositionFromIndices(currentX, currentY);
            if (board.getPieceAt(intermediatePos) != null) {
                return false; // Path is blocked
            }
            currentX += dx;
            currentY += dy;
        }

        Piece targetPiece = board.getPieceAt(targetPos);
        Colors attackerColor = getPieceColor(board, attackerPos);

        return targetPiece == null || targetPiece.getColor() != attackerColor;
    }

    private boolean isWithinBoardBounds(int x, int y) {
        return x >= 0 && x < BOARD_SIZE && y >= 0 && y < BOARD_SIZE;
    }

    private int convertFileToIndex(char file) {
        return file - 'A';
    }

    private int convertRankToIndex(int rank) {
        return rank - 1;
    }

    private Position createPositionFromIndices(int xIndex, int yIndex) {
        return new Position((char) (xIndex + 'A'), yIndex + 1);
    }

    private Colors getPieceColor(Board board, Position pos) {
        Piece piece = board.getPieceAt(pos);
        return piece != null ? piece.getColor() : null;
    }
}