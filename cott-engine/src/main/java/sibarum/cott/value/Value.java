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
     * pair with {@code p = 2}, {@code q = 4}, {@code 1/0} is {@code ω}, and {@code 0/0} is {@code 0ω}. It is the only
     * pair type so far; others come as operations need them.
     */
    record Pair<N>(N p, N q) implements Value<N> {
        public Pair {
            Objects.requireNonNull(p);
            Objects.requireNonNull(q);
        }
    }
}
