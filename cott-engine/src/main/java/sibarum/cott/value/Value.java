package sibarum.cott.value;

import java.util.Objects;

/**
 * A value, over the numbers {@code N} of one number type: {@code BigInteger}, {@code BigDecimal} or {@code Double}. One
 * evaluation has one {@code N}, so a value never mixes them.
 *
 * <p>Only bare numbers so far. Pairs, never reduced, arrive with division (stage 3 of {@code docs/overhaul.md}).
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
}
