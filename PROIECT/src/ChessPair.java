public class ChessPair<K extends Comparable<K>, V> implements Comparable<ChessPair<K, V>> {

    private final K key;
    private final V value;

    public ChessPair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    public K getKey() {
        return this.key;
    }

    public V getValue() {
        return this.value;
    }

    @Override
    public int compareTo(ChessPair<K, V> other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare with null");
        }
        return key.compareTo(other.getKey());
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ChessPair<?, ?>)) {
            return false;
        }

        ChessPair<?, ?> other = (ChessPair<?, ?>) obj;

        boolean keysEqual = (key == null && other.key == null) ||
                (key != null && key.equals(other.key));

        boolean valuesEqual = (value == null && other.value == null) ||
                (value != null && value.equals(other.value));

        return keysEqual && valuesEqual;
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + (key != null ? key.hashCode() : 0);
        result = 37 * result + (value != null ? value.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ChessPair(");
        sb.append("key=").append(key);
        sb.append(", value=").append(value);
        sb.append(")");
        return sb.toString();
    }
}
