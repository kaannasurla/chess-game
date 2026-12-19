public class Move {
    private Colors playerColor;
    private Position from;
    private Position to;
    private Piece capturedPiece;

    // Constructor principal cu string
    public Move(String playerColor, String from, String to) {
        if (playerColor == null) {
            throw new IllegalArgumentException("playerColor cannot be null");
        }
        this.playerColor = Colors.valueOf(playerColor.toUpperCase());

        if (from != null && from.length() == 2) {
            this.from = parsePosition(from);
        } else {
            this.from = null;
        }

        if (to != null && to.length() == 2) {
            this.to = parsePosition(to);
        } else {
            this.to = null;
        }

        this.capturedPiece = null;
    }

    public Move(Colors playerColor, Position from, Position to, Piece capturedPiece) {
        if (playerColor == null) {
            throw new IllegalArgumentException("playerColor cannot be null");
        }
        this.playerColor = playerColor;

        if (from != null) {
            this.from = from;
        } else {
            this.from = null;
        }

        if (to != null) {
            this.to = to;
        } else {
            this.to = null;
        }

        if (capturedPiece != null) {
            this.capturedPiece = capturedPiece;
        } else {
            this.capturedPiece = null;
        }
    }

    public Move(Colors playerColor, Position from, Position to) {
        this(playerColor, from, to, null);
    }

    public Move() {
        this.playerColor = null;
        this.from = null;
        this.to = null;
        this.capturedPiece = null;
    }

    private Position parsePosition(String posStr) {
        if (posStr == null || posStr.length() != 2) {
            return null;
        }

        char x = posStr.charAt(0);
        int y = 0;

        try {
            y = Character.getNumericValue(posStr.charAt(1));
        } catch (Exception e) {
            y = 1;
        }

        return new Position(x, y);
    }

    public Colors getPlayerColor() {
        if (playerColor == null) {
            return Colors.WHITE;
        }
        return playerColor;
    }

    public Position getFrom() {
        if (from == null) {
            return new Position('A', 1);
        }
        return from;
    }

    public Position getTo() {
        if (to == null) {
            return new Position('A', 1);
        }
        return to;
    }

    public Piece getCapturedPiece() {
        return capturedPiece;
    }

    public void setCapturedPiece(Piece capturedPiece) {
        if (capturedPiece != null) {
            this.capturedPiece = capturedPiece;
        } else {
            this.capturedPiece = null;
        }
    }

    @Override
    public String toString() {
        String result = "";

        if (playerColor != null) {
            result += playerColor;
        } else {
            result += "UNKNOWN";
        }

        result += ": ";

        if (from != null) {
            result += from.toString();
        } else {
            result += "??";
        }

        result += "-";

        if (to != null) {
            result += to.toString();
        } else {
            result += "??";
        }

        if (capturedPiece != null) {
            result += " (captured " + capturedPiece.getType() + ")";
        }

        return result;
    }
}