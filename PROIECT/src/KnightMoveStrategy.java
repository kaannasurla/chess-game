import java.util.ArrayList;
import java.util.List;

public class KnightMoveStrategy implements MoveStrategy {
    private static final int BOARD_SIZE = 8;

    private static final int[][] KNIGHT_MOVE_PATTERNS = {
            {-2, -1}, {-2,  1},
            {-1, -2}, {-1,  2},
            { 1, -2}, { 1,  2},
            { 2, -1}, { 2,  1}
    };

    @Override
    public List<Position> getPossibleMoves(Board board, Position currentPos) {
        List<Position> validMoves = new ArrayList<>();
        int currentFileIndex = convertFileToIndex(currentPos.getX());
        int currentRankIndex = convertRankToIndex(currentPos.getY());
        Colors knightColor = getPieceColor(board, currentPos);
        for (int[] movePattern : KNIGHT_MOVE_PATTERNS) {
            evaluateKnightMove(board, currentFileIndex, currentRankIndex,
                    movePattern[0], movePattern[1], knightColor, validMoves);
        }
        return validMoves;
    }

    private void evaluateKnightMove(Board board, int currentFile, int currentRank,
                                    int fileOffset, int rankOffset, Colors knightColor,
                                    List<Position> validMoves) {
        int targetFile = currentFile + fileOffset;
        int targetRank = currentRank + rankOffset;
        if (!isWithinBoardBounds(targetFile, targetRank)) {
            return;
        }
        Position targetPosition = createPositionFromIndices(targetFile, targetRank);
        Piece targetPiece = board.getPieceAt(targetPosition);
        if (targetPiece == null || targetPiece.getColor() != knightColor) {
            validMoves.add(targetPosition);
        }
    }

    @Override
    public boolean canCheckKing(Board board, Position knightPos, Position kingPos) {
        return isKnightAttackPosition(knightPos, kingPos) &&
                canAttackTarget(board, knightPos, kingPos);
    }

    private boolean isKnightAttackPosition(Position knightPos, Position targetPos) {
        int knightFile = convertFileToIndex(knightPos.getX());
        int knightRank = convertRankToIndex(knightPos.getY());
        int targetFile = convertFileToIndex(targetPos.getX());
        int targetRank = convertRankToIndex(targetPos.getY());

        int fileDifference = Math.abs(knightFile - targetFile);
        int rankDifference = Math.abs(knightRank - targetRank);

        return (fileDifference == 2 && rankDifference == 1) ||
                (fileDifference == 1 && rankDifference == 2);
    }

    private boolean canAttackTarget(Board board, Position attackerPos, Position targetPos) {
        Piece targetPiece = board.getPieceAt(targetPos);
        Colors attackerColor = getPieceColor(board, attackerPos);

        return targetPiece == null || targetPiece.getColor() != attackerColor;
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