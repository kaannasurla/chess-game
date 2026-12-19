import java.util.ArrayList;
import java.util.List;

public class BishopMoveStrategy implements MoveStrategy {
    private static final int BOARD_SIZE = 8;
    private static final int MAX_DIAGONAL_STEPS = 7; // Maximum squares along a diagonal

    private static final int[][] DIAGONAL_VECTORS = {
            {-1, -1},
            {-1,  1},
            { 1, -1},
            { 1,  1}
    };

    @Override
    public List<Position> getPossibleMoves(Board board, Position currentPos) {
        List<Position> validMoves = new ArrayList<>();
        int startFileIndex = convertFileToIndex(currentPos.getX());
        int startRankIndex = convertRankToIndex(currentPos.getY());
        Colors bishopColor = getPieceColor(board, currentPos);
        for (int[] diagonal : DIAGONAL_VECTORS) {
            exploreDiagonal(board, startFileIndex, startRankIndex,
                    diagonal[0], diagonal[1], bishopColor, validMoves);
        }
        return validMoves;
    }

    private void exploreDiagonal(Board board, int startFile, int startRank,
                                 int fileDelta, int rankDelta, Colors bishopColor,
                                 List<Position> validMoves) {
        for (int step = 1; step <= MAX_DIAGONAL_STEPS; step++) {
            int targetFile = startFile + fileDelta * step;
            int targetRank = startRank + rankDelta * step;
            if (!isWithinBoardBounds(targetFile, targetRank)) {
                break;
            }
            Position targetPosition = createPositionFromIndices(targetFile, targetRank);
            Piece targetPiece = board.getPieceAt(targetPosition);
            if (targetPiece == null) {
                validMoves.add(targetPosition);
            } else {
                if (targetPiece.getColor() != bishopColor) {
                    validMoves.add(targetPosition);
                }
                break;
            }
        }
    }

    @Override
    public boolean canCheckKing(Board board, Position bishopPos, Position kingPos) {
        return canAttackPositionDiagonally(board, bishopPos, kingPos);
    }

    private boolean canAttackPositionDiagonally(Board board, Position bishopPos, Position targetPos) {
        int bishopFile = convertFileToIndex(bishopPos.getX());
        int bishopRank = convertRankToIndex(bishopPos.getY());
        int targetFile = convertFileToIndex(targetPos.getX());
        int targetRank = convertRankToIndex(targetPos.getY());
        int fileDifference = Math.abs(bishopFile - targetFile);
        int rankDifference = Math.abs(bishopRank - targetRank);
        if (fileDifference != rankDifference || fileDifference == 0) {
            return false;
        }
        int fileDelta = Integer.compare(targetFile, bishopFile);
        int rankDelta = Integer.compare(targetRank, bishopRank);
        int currentFile = bishopFile + fileDelta;
        int currentRank = bishopRank + rankDelta;

        while (currentFile != targetFile && currentRank != targetRank) {
            Position intermediatePos = createPositionFromIndices(currentFile, currentRank);
            if (board.getPieceAt(intermediatePos) != null) {
                return false;
            }
            currentFile += fileDelta;
            currentRank += rankDelta;
        }
        Piece targetPiece = board.getPieceAt(targetPos);
        Colors bishopColor = getPieceColor(board, bishopPos);
        return targetPiece != null && targetPiece.getColor() != bishopColor;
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