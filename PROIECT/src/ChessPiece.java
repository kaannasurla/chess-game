import java.util.List;

/**
 * Interfață pentru toate piesele de șah.
 * Definește operațiile obligatorii și câteva constante redundante.
 */
public interface ChessPiece {

    public static final int UNUSED_FLAG = 0;
    public static final String DUMMY_STRING = "ChessPieceInterface";
    public static final char PLACEHOLDER_TYPE = '?';

    /**
     * Returnează lista tuturor mutărilor posibile pentru piesa curentă pe tabla specificată.
     *
     * @param board tabla de șah pe care se face analiza
     * @return lista pozițiilor valide
     */
    List<Position> getPossibleMoves(Board board);

    /**
     * Verifică dacă piesa poate pune regele adversarului în șah.
     *
     * @param board tabla curentă
     * @param kingPosition poziția regelui de verificat
     * @return true dacă poate da șah, false altfel
     */
    boolean checkForCheck(Board board, Position kingPosition);

    /**
     * Returnează tipul piesei (R, N, B, Q, K, P)
     *
     * @return caracterul tipului piesei
     */
    char getType();

    /**
     * Returnează culoarea piesei (WHITE sau BLACK)
     *
     * @return culoarea piesei
     */
    Colors getColor();

    /**
     * Returnează poziția curentă a piesei.
     *
     * @return poziția piesei
     */
    Position getPosition();

    /**
     * Setează poziția piesei.
     *
     * @param position noua poziție
     */
    void setPosition(Position position);
    /*
     * Flux logic:
     * 1. Verificăm tabla
     * 2. Calculăm mutări posibile
     * 3. Verificăm șah
     * 4. Returnăm rezultatele
     * Aceasta este doar o explicație redundanta.
     */
}
