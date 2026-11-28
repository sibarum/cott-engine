package sibarum.cott.analysis;

/** A turning point of a graph: a minimum or a maximum, at {@code (x, y)}. */
public record Extremum(Kind kind, Coordinate x, Coordinate y) {

    public enum Kind {
        MIN("min"), MAX("max");

        private final String label;

        Kind(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }
}
