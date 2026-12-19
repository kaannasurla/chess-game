import java.util.ArrayList;
import java.util.List;

public class PawnMoveStrategy implements MoveStrategy {
    private static final int BOARD_SIZE = 8;
    private static final int WHITE_DIRECTION = 1;    // White pawns move upward (increasing rank)
    private static final int BLACK_DIRECTION = -1;   // Black pawns move downward (decreasing rank)

    @Override
    public List<Position> getPossibleMoves(Board board, Position currentPos) {
        List<Position> validMoves = new ArrayList<>();
        Piece piece = board.getPieceAt(currentPos);

        // Early return if not a pawn
        if (!(piece instanceof Pawn)) {
            return validMoves;
        }

        Pawn pawn = (Pawn) piece;
        Colors pawnColor = pawn.getColor();
        int currentFileIndex = convertFileToIndex(currentPos.getX());
        int currentRankIndex = convertRankToIndex(currentPos.getY());
        int moveDirection = getMoveDirection(pawnColor);

        // Add forward moves
        addForwardMoves(board, currentFileIndex, currentRankIndex, moveDirection, pawn, validMoves);

        // Add capture moves
        addCaptureMoves(board, currentFileIndex, currentRankIndex, moveDirection, pawnColor, validMoves);

        return validMoves;
    }

    private void addForwardMoves(Board board, int currentFile, int currentRank,
                                 int direction, Pawn pawn, List<Position> validMoves) {

        int nextRank = currentRank + direction;

        // Check basic forward move (one square)
        if (isWithinBoardBounds(currentFile, nextRank)) {
            Position forwardPos = createPositionFromIndices(currentFile, nextRank);

            if (board.getPieceAt(forwardPos) == null) {
                validMoves.add(forwardPos);

                // Check double forward move (first move only)
                if (pawn.isFirstMove()) {
                    int doubleStepRank = currentRank + 2 * direction;
                    if (isWithinBoardBounds(currentFile, doubleStepRank)) {
                        Position doubleStepPos = createPositionFromIndices(currentFile, doubleStepRank);
                        if (board.getPieceAt(doubleStepPos) == null) {
                            validMoves.add(doubleStepPos);
                        }
                    }
                }
            }
        }
    }

    private void addCaptureMoves(Board board, int currentFile, int currentRank,
                                 int direction, Colors pawnColor, List<Position> validMoves) {

        int captureRank = currentRank + direction;
        int[] captureFileOffsets = {-1, 1};

        for (int fileOffset : captureFileOffsets) {
            int captureFile = currentFile + fileOffset;
            if (isWithinBoardBounds(captureFile, captureRank)) {
                Position capturePos = createPositionFromIndices(captureFile, captureRank);
                Piece targetPiece = board.getPieceAt(capturePos);
                if (targetPiece != null && targetPiece.getColor() != pawnColor) {
                    validMoves.add(capturePos);
                }
            }
        }
    }

    @Override
    public boolean canCheckKing(Board board, Position pawnPos, Position kingPos) {
        Piece piece = board.getPieceAt(pawnPos);
        if (!(piece instanceof Pawn)) {
            return false;
        }

        Pawn pawn = (Pawn) piece;
        Colors pawnColor = pawn.getColor();
        int pawnFile = convertFileToIndex(pawnPos.getX());
        int pawnRank = convertRankToIndex(pawnPos.getY());
        int kingFile = convertFileToIndex(kingPos.getX());
        int kingRank = convertRankToIndex(kingPos.getY());
        int moveDirection = getMoveDirection(pawnColor);

        return isPawnCaptureThreat(pawnFile, pawnRank, kingFile, kingRank, moveDirection);
    }

    private boolean isPawnCaptureThreat(int pawnFile, int pawnRank, int kingFile,
                                        int kingRank, int pawnDirection) {

        int expectedCaptureRank = pawnRank + pawnDirection;

        if (kingRank != expectedCaptureRank) {
            return false;
        }

        int fileDistance = Math.abs(pawnFile - kingFile);
        return fileDistance == 1;
    }

    private int getMoveDirection(Colors pawnColor) {
        return (pawnColor == Colors.WHITE) ? WHITE_DIRECTION : BLACK_DIRECTION;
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