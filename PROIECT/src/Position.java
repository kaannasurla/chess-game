public class Position implements Comparable<Position> {

    private final char x;
    private final int y;

    public Position(char x, int y) {
        this.x = x;
        this.y = y;
    }

    public char getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    @Override
    public int compareTo(Position other) {
        // Comparație pe y mai întâi, apoi pe x
        int yDiff = this.y - other.y;
        if (yDiff != 0) {
            return yDiff;
        }
        return this.x - other.x;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Position)) {
            return false;
        }

        Position other = (Position) obj;
        return (this.x == other.getX()) && (this.y == other.getY());
    }

    @Override
    public int hashCode() {
        // Adăugat hashCode pentru consistență cu equals
        return 31 * Character.hashCode(x) + Integer.hashCode(y);
    }

    @Override
    public String toString() {
        // Folosim StringBuilder pentru a schimba stilul
        StringBuilder sb = new StringBuilder();
        sb.append(x);
        sb.append(y);
        return sb.toString();
    }
}
