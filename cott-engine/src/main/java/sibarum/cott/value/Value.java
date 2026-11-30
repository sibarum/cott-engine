package sibarum.cott.value;

import java.util.Objects;

/**
 * A value, over the numbers {@code N} of one number type: {@code BigInteger}, {@code BigDecimal} or {@code Double}. One
 * evaluation has one {@code N}, so a value never mixes them.
 *
 * @param <N> the numbers of the number type
 */
public sealed interface Value<N> {

    /** A number of the number type. */
    record Num<N>(N n) implements Value<N> {
        public Num {
            Objects.requireNonNull(n);
        }
    }

    /**
     * The ratio pair: {@code p} over {@code q}, as cott-lean's {@code T(p, q)}, and never reduced. {@code 2/4} is this
     * pair with {@code p = 2}, {@code q = 4}, {@code 1/0} is {@code ω}, and {@code 0/0} is {@code 0ω}.
     */
    record Pair<N>(N p, N q) implements Value<N> {
        public Pair {
            Objects.requireNonNull(p);
            Objects.requireNonNull(q);
        }
    }

    /**
     * A logarithm, cott-lean's {@code L} as a pair of ratios ({@code CottLean/T/LogPair.lean}, {@code T/Bases.lean}):
     * the scale {@code log N} and the turn, each over its base's unit and never reduced. Its coordinates are reals kept
     * as written, so it holds no number of the number type.
     */
    record Log<N>(Coordinate scale, Coordinate turn) implements Value<N> {
        public Log {
            Objects.requireNonNull(scale);
            Objects.requireNonNull(turn);
        }
    }

    /** One coordinate of a {@link Log}: the ratio {@code top : bottom}, unreduced, {@code bottom} possibly {@code 0}. */
    record Coordinate(LogTerm top, LogTerm bottom) {
        public static Coordinate of(long top, long bottom) {
            return new Coordinate(LogTerm.constant(top), LogTerm.constant(bottom));
        }
    }
}
