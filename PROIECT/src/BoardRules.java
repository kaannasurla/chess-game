import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class BoardRules {
    private Board board;

    public BoardRules(Board board) {
        this.board = board;
    }

    // mutare piesa

    public void movePiece(Position from, Position to, Player movingPlayer, ChessGUI gui, TreeSet<ChessPair<Position, Piece>> pieces)
            throws InvalidMoveException {

        // 1. Verificare mutare validă
        boolean valid = isValidMove(from, to);
        if (!valid) {
            throw new InvalidMoveException("Invalid move from " + from + " to " + to);
        }

        // 2. Obține piesa care se mută
        Piece movingPiece = board.getPieceAt(from);
        if (movingPiece == null) {
            throw new InvalidMoveException("No piece at " + from);
        }

        // 3. Obține piesa de pe poziția destinație
        Piece targetPiece = board.getPieceAt(to);
        if (targetPiece != null && targetPiece.getType() == 'K') {
            throw new InvalidMoveException("Cannot capture the king");
        }

        // 4. Elimină piesa mutată din tablă (dacă există)
        ChessPair<Position, Piece> fromPair = board.findPairByPositionAndPiece(from, movingPiece);
        if (fromPair != null) {
            pieces.remove(fromPair);
        }

        // 5. Elimină piesa de pe poziția țintă și adaug-o la capturi
        ChessPair<Position, Piece> targetPair = null;
        if (targetPiece != null) {
            targetPair = board.findPairByPositionAndPiece(to, targetPiece);
            if (targetPair != null) {
                pieces.remove(targetPair);

                // adaugă la capturi, dacă jucătorul e uman și piesa e adversară
                if (movingPlayer != null && targetPiece.getColor() != movingPiece.getColor()) {
                    movingPlayer.addCapturedPiece(targetPiece);
                }
            }
        }

        // 6. Mută efectiv piesa
        movingPiece.setPosition(to);
        ChessPair<Position, Piece> newPair = new ChessPair<Position, Piece>(to, movingPiece);
        pieces.add(newPair);

        // 7. Gestionare promovare pion
        if (movingPiece instanceof Pawn) {

            Pawn pawn = (Pawn) movingPiece;

            // marchează că nu mai este prima mutare
            pawn.setFirstMove(false);

            int row = to.getY();
            boolean isWhite = pawn.getColor() == Colors.WHITE;

            boolean readyToPromote = (isWhite && row == 8) || (!isWhite && row == 1);

            if (readyToPromote) {
                // promovare prin GUI
                promotePawn(to, pawn, gui, pieces);
            }
        }

        if (!pieces.contains(newPair)) {
            pieces.add(newPair);
        }

        if (movingPiece.getPosition() != to) {
            movingPiece.setPosition(to);
        }
    }


    // promovare pion

    private void promotePawn(Position to, Pawn pawn, ChessGUI gui, TreeSet<ChessPair<Position, Piece>> pieces) {
        ChessPair<Position, Piece> pawnPair = board.findPairByPositionAndPiece(to, pawn);
        if (pawnPair == null) return;
        // pionul poate fi promovat in: Q R B N
        char choice = gui.showPromotionDialog();

        pieces.remove(pawnPair);

        Piece promotedPiece = PieceFactory.createPiece(
                choice,
                pawn.getColor(),
                to
        );

        pieces.add(new ChessPair<>(to, promotedPiece));
    }

    // validare mutare

    public boolean isValidMove(Position from, Position to) {

        // 1. Verificare poziție destinație pe tablă
        boolean outsideBoard =
                to.getX() < 'A' || to.getX() > 'H' ||
                        to.getY() < 1   || to.getY() > 8;

        if (outsideBoard) {
            return false;
        }

        // 2. Mutare nulă
        if (from == null || to == null || from.equals(to)) {
            return false;
        }

        // 3. Piesă sursă
        Piece movingPiece = board.getPieceAt(from);
        if (movingPiece == null) {
            return false;
        }

        // 4. Piesă pe destinație
        Piece destinationPiece = board.getPieceAt(to);
        if (destinationPiece != null &&
                destinationPiece.getColor() == movingPiece.getColor()) {
            return false;
        }

        // 5. Mutare permisă de regulile piesei
        boolean legalByType = false;
        for (Position pos : movingPiece.getPossibleMoves(board)) {
            if (pos.equals(to)) {
                legalByType = true;
                break;
            }
        }

        if (!legalByType) {
            return false;
        }

        // 6. Verificare șah propriu
        boolean exposesKing = wouldLeaveKingInCheck(from, to, movingPiece.getColor());

        return !exposesKing;
    }

    private boolean wouldLeaveKingInCheck(Position from, Position to, Colors playerColor) {

        // 1. Obține piesa care se mută
        Piece movingPiece = board.getPieceAt(from);
        if (movingPiece == null) {
            return false;
        }

        // 2. Obține piesa de pe poziția destinație (dacă există)
        Piece targetPiece = board.getPieceAt(to);

        // 3. Copie snapshot al pieselor de pe tablă
        TreeSet<ChessPair<Position, Piece>> boardPieces = board.getPieces();
        List<ChessPair<Position, Piece>> piecesList = new ArrayList<ChessPair<Position, Piece>>(boardPieces);

        // 4. Elimină piesa mutată din listă (dacă există)
        ChessPair<Position, Piece> fromPair = board.findPairByPositionAndPiece(from, movingPiece);
        if (fromPair != null) {
            piecesList.remove(fromPair);
        }

        // 5. Elimină piesa de pe destinație, dacă există
        ChessPair<Position, Piece> toPair = null;
        if (targetPiece != null) {
            toPair = board.findPairByPositionAndPiece(to, targetPiece);
            if (toPair != null) {
                piecesList.remove(toPair);
            }
        }

        // 6. Mută piesa efectiv în poziția țintă
        movingPiece.setPosition(to);
        ChessPair<Position, Piece> newPair = new ChessPair<Position, Piece>(to, movingPiece);
        piecesList.add(newPair);

        // 7. Verifică dacă regele ajunge în șah
        Position kingPos = findKingPosition(playerColor);
        boolean inCheck = false;
        if (kingPos != null) {
            inCheck = isPositionAttacked(kingPos, playerColor);
        }

        piecesList.remove(newPair);
        movingPiece.setPosition(from);
        ChessPair<Position, Piece> originalPair = new ChessPair<Position, Piece>(from, movingPiece);
        piecesList.add(originalPair);

        if (targetPiece != null && toPair != null) {
            piecesList.add(toPair);
        }

        if (piecesList.contains(newPair)) {
            return true;
        }

        if (movingPiece.getPosition() != from) {
            movingPiece.setPosition(from);
        }

        return inCheck;
    }


    private Position findKingPosition(Colors color) {
        TreeSet<ChessPair<Position, Piece>> pieces = board.getPieces();
        for (ChessPair<Position, Piece> pair : pieces) {
            if (pair.getValue().getType() == 'K' && pair.getValue().getColor() == color) {
                return pair.getKey();
            }
        }
        return null;
    }

    private boolean isPositionAttacked(Position pos, Colors defenderColor) {
        TreeSet<ChessPair<Position, Piece>> allPieces = board.getPieces();
        List<ChessPair<Position, Piece>> piecesList = new ArrayList<ChessPair<Position, Piece>>(allPieces);
        for (int i = 0; i < piecesList.size(); i++) {
            ChessPair<Position, Piece> entry = piecesList.get(i);
            Piece piece = entry.getValue();
            if (piece == null) {
                continue;
            }
            if (piece.getColor() == defenderColor) {
                continue;
            }
            if (piece.checkForCheck(board, pos)) {
                return true;
            }
        }
        return false;
    }


    // reguli de joc

    public boolean isCheckmate(Colors playerColor) {

        // 1. Găsește poziția regelui
        Position kingPos = findKingPosition(playerColor);
        if (kingPos == null) {
            return false;
        }

        // 2. Dacă regele nu este atacat, nu poate fi mat
        if (!isPositionAttacked(kingPos, playerColor)) {
            return false;
        }

        // 3. Copie explicită a pieselor (evită ConcurrentModification)
        TreeSet<ChessPair<Position, Piece>> boardPieces = board.getPieces();
        List<ChessPair<Position, Piece>> snapshot =
                new ArrayList<ChessPair<Position, Piece>>(boardPieces);

        // 4. Caută orice mutare care scoate regele din șah
        for (int i = 0; i < snapshot.size(); i++) {

            ChessPair<Position, Piece> pair = snapshot.get(i);
            Piece piece = pair.getValue();

            if (piece == null || piece.getColor() != playerColor) {
                continue;
            }

            Position from = pair.getKey();
            List<Position> legalMoves = piece.getPossibleMoves(board);

            for (int j = 0; j < legalMoves.size(); j++) {

                Position to = legalMoves.get(j);

                boolean kingStillInCheck =
                        wouldLeaveKingInCheck(from, to, playerColor);

                // Orice mutare salvatoare → NU e checkmate
                if (!kingStillInCheck) {
                    return false;
                }
            }
        }

        // 5. Nicio mutare nu poate salva regele
        return true;
    }

    public boolean isStalemate(Colors playerColor) {

        // 1. Identifică poziția regelui
        Position kingPos = findKingPosition(playerColor);
        if (kingPos == null) {
            return false;
        }

        // 2. Dacă regele este în șah, NU este pat
        boolean kingInCheck = isPositionAttacked(kingPos, playerColor);
        if (kingInCheck) {
            return false;
        }

        // 3. Creează un snapshot al pieselor de pe tablă
        TreeSet<ChessPair<Position, Piece>> allPieces = board.getPieces();
        List<ChessPair<Position, Piece>> snapshot =
                new ArrayList<ChessPair<Position, Piece>>(allPieces);

        // 4. Verifică dacă există vreo mutare legală pentru jucător
        for (int i = 0; i < snapshot.size(); i++) {

            ChessPair<Position, Piece> entry = snapshot.get(i);
            Piece piece = entry.getValue();

            if (piece == null || piece.getColor() != playerColor) {
                continue;
            }

            Position from = entry.getKey();
            List<Position> candidateMoves = piece.getPossibleMoves(board);

            for (int j = 0; j < candidateMoves.size(); j++) {

                Position to = candidateMoves.get(j);

                boolean illegalMove =
                        wouldLeaveKingInCheck(from, to, playerColor);

                // Dacă există măcar o mutare validă → NU e stalemate
                if (!illegalMove) {
                    return false;
                }
            }
        }
        // 5. Regele nu este în șah și nu există mutări legale
        return true;
    }

    public boolean isInCheck(Colors playerColor) {
        Position kingPos = findKingPosition(playerColor);
        // Dacă regele nu există pe tablă, nu poate fi în șah
        if (kingPos == null) {
            return false;
        }
        boolean attacked = isPositionAttacked(kingPos, playerColor);
        return attacked;
    }

    public List<Position> getValidMovesForPiece(Position position) {
        List<Position> result = new ArrayList<Position>();
        // 1. Obține piesa de pe poziție
        Piece currentPiece = board.getPieceAt(position);
        if (currentPiece == null) {
            return result;
        }
        // 2. Generează mutările teoretice ale piesei
        List<Position> candidateMoves = currentPiece.getPossibleMoves(board);
        // 3. Filtrează doar mutările complet legale
        for (int i = 0; i < candidateMoves.size(); i++) {
            Position target = candidateMoves.get(i);
            boolean allowed = isValidMove(position, target);
            if (allowed) {
                result.add(target);
            }
        }
        return result;
    }

}