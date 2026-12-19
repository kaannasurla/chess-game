import java.util.ArrayList;
import java.util.List;

public class RookMoveStrategy implements MoveStrategy {
    private static final int BOARD_SIZE = 8;
    private static final int MAX_MOVES = 7; // Maximum squares a rook can move in one direction

    // Directions: right, left, down, up
    private static final int[][] DIRECTION_VECTORS = {
            {0, 1},
            {0, -1},
            {1, 0},
            {-1, 0}
    };

    @Override
    public List<Position> getPossibleMoves(Board board, Position currentPos) {
        List<Position> validMoves = new ArrayList<>();
        int startFileIndex = convertFileToIndex(currentPos.getX());
        int startRankIndex = convertRankToIndex(currentPos.getY());
        Colors rookColor = getPieceColor(board, currentPos);

        for (int[] direction : DIRECTION_VECTORS) {
            exploreStraightLine(board, startFileIndex, startRankIndex,
                    direction[0], direction[1], rookColor, validMoves);
        }

        return validMoves;
    }

    private void exploreStraightLine(Board board, int startFile, int startRank,
                                     int fileDelta, int rankDelta,
                                     Colors rookColor, List<Position> validMoves) {

        for (int step = 1; step <= MAX_MOVES; step++) {
            int newFile = startFile + fileDelta * step;
            int newRank = startRank + rankDelta * step;

            if (!isWithinBoardBounds(newFile, newRank)) {
                break;
            }

            Position newPosition = createPositionFromIndices(newFile, newRank);
            Piece targetPiece = board.getPieceAt(newPosition);

            if (targetPiece == null) {
                // Empty square - rook can move here
                validMoves.add(newPosition);
            } else {
                // Occupied square
                if (targetPiece.getColor() != rookColor) {
                    // Enemy piece - rook can capture
                    validMoves.add(newPosition);
                }
                // Stop exploring this direction (rook cannot jump over pieces)
                break;
            }
        }
    }

    @Override
    public boolean canCheckKing(Board board, Position rookPos, Position kingPos) {
        // Direct check without generating all possible moves
        return canAttackPosition(board, rookPos, kingPos);
    }

    private boolean canAttackPosition(Board board, Position rookPos, Position targetPos) {
        int rookFile = convertFileToIndex(rookPos.getX());
        int rookRank = convertRankToIndex(rookPos.getY());
        int targetFile = convertFileToIndex(targetPos.getX());
        int targetRank = convertRankToIndex(targetPos.getY());

        // Rook moves only in straight lines - same file OR same rank
        boolean isStraightLine = (rookFile == targetFile) || (rookRank == targetRank);

        if (!isStraightLine) {
            return false; // King is not in a straight line from the rook
        }

        // Determine direction of movement
        int fileDelta = Integer.compare(targetFile, rookFile);
        int rankDelta = Integer.compare(targetRank, rookRank);

        // Check all squares along the path
        int currentFile = rookFile + fileDelta;
        int currentRank = rookRank + rankDelta;

        while (currentFile != targetFile || currentRank != targetRank) {
            Position intermediatePos = createPositionFromIndices(currentFile, currentRank);
            if (board.getPieceAt(intermediatePos) != null) {
                return false; // Path is blocked
            }
            currentFile += fileDelta;
            currentRank += rankDelta;
        }

        // Check if final square contains enemy king
        Piece targetPiece = board.getPieceAt(targetPos);
        Colors rookColor = getPieceColor(board, rookPos);

        return targetPiece != null && targetPiece.getColor() != rookColor;
    }

    private boolean isWithinBoardBounds(int fileIndex, int rankIndex) {
        return fileIndex >= 0 && fileIndex < BOARD_SIZE &&
                rankIndex >= 0 && rankIndex < BOARD_SIZE;
    }

    private int convertFileToIndex(char file) {
        return file - 'A';
    }

    private int convertRankToIndex(int rank) {
        return rank - 1;
    }

    private Position createPositionFromIndices(int fileIndex, int rankIndex) {
        return new Position((char) (fileIndex + 'A'), rankIndex + 1);
    }

    private Colors getPieceColor(Board board, Position pos) {
        Piece piece = board.getPieceAt(pos);
        return piece != null ? piece.getColor() : null;
    }
}