import java.util.ArrayList;
import java.util.List;

public class KingMoveStrategy implements MoveStrategy {
    private static final int BOARD_SIZE = 8;

    // All 8 possible king movement directions
    private static final int[][] KING_MOVEMENT_VECTORS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    @Override
    public List<Position> getPossibleMoves(Board board, Position currentPos) {
        List<Position> validMoves = new ArrayList<>();
        int currentFileIndex = convertFileToIndex(currentPos.getX());
        int currentRankIndex = convertRankToIndex(currentPos.getY());
        Colors kingColor = getPieceColor(board, currentPos);
        for (int[] moveVector : KING_MOVEMENT_VECTORS) {
            evaluateKingMove(board, currentFileIndex, currentRankIndex,
                    moveVector[0], moveVector[1], kingColor, validMoves);
        }

        return validMoves;
    }

    private void evaluateKingMove(Board board, int currentFile, int currentRank,
                                  int fileDelta, int rankDelta, Colors kingColor,
                                  List<Position> validMoves) {

        int targetFile = currentFile + fileDelta;
        int targetRank = currentRank + rankDelta;

        if (!isWithinBoardBounds(targetFile, targetRank)) {
            return;
        }

        Position targetPosition = createPositionFromIndices(targetFile, targetRank);
        Piece targetPiece = board.getPieceAt(targetPosition);

        if (targetPiece == null || targetPiece.getColor() != kingColor) {
            validMoves.add(targetPosition);
        }
    }

    @Override
    public boolean canCheckKing(Board board, Position currentPos, Position kingPos) {
        // Kings cannot check other kings in standard chess
        // This is a strategic design decision - kings maintain distance
        return false;
    }

    public boolean isAdjacentToKing(Position kingPos, Position otherKingPos) {
        int king1File = convertFileToIndex(kingPos.getX());
        int king1Rank = convertRankToIndex(kingPos.getY());
        int king2File = convertFileToIndex(otherKingPos.getX());
        int king2Rank = convertRankToIndex(otherKingPos.getY());
        int fileDistance = Math.abs(king1File - king2File);
        int rankDistance = Math.abs(king1Rank - king2Rank);
        return fileDistance <= 1 && rankDistance <= 1 && !(fileDistance == 0 && rankDistance == 0);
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