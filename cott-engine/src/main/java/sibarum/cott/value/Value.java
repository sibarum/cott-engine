package sibarum.cott.value;

import java.math.BigInteger;
import java.util.List;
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
     *
     * <p>{@code zeroRatio} marks cott-lean's {@code B} reached as {@code E(q, 0) / E(p, 0)}, two multiples of {@code 0}
     * ({@code E_eq_B_mul}): its scale is {@code ln q : ln p}, and the point {@code E(q, 0) + i·E(p, 0)} it came from
     * has a direction ({@code zeroRatio_arg}). Anything done to it makes an ordinary {@code L}.
     */
    record Log<N>(Coordinate scale, Coordinate turn, boolean zeroRatio) implements Value<N> {
        public Log {
            Objects.requireNonNull(scale);
            Objects.requireNonNull(turn);
        }

        public Log(Coordinate scale, Coordinate turn) {
            this(scale, turn, false);
        }
    }

    /**
     * A coefficient and an order of zero, cott-lean's {@code Z(c, (a, b))} ({@code CottLean/T/ZeroScale.lean},
     * {@code T/ZeroOver.lean}): the value {@code c·0^(a/b)}. The coefficient is a number or a ratio pair of the number
     * type ({@code ZOver}); the order is an unquotiented pair of integers, so {@code (2, 4)} is not {@code (1, 2)}, and
     * {@code b} may be {@code 0}: {@code 0^ω} is the order {@code (1, 0)}, {@code 0^Ω} the order {@code (0, 0)}.
     */
    record ZeroOrder<N>(Value<N> coefficient, BigInteger a, BigInteger b) implements Value<N> {
        public ZeroOrder {
            Objects.requireNonNull(coefficient);
            Objects.requireNonNull(a);
            Objects.requireNonNull(b);
            if (!(coefficient instanceof Num<N> || coefficient instanceof Pair<N>))
                throw new IllegalArgumentException("a coefficient is a number or a ratio pair");
        }
    }

    /**
     * The logarithm in base {@code 0} of a zero order, cott-lean's {@code E = log₀ Z} ({@code CottLean/T/ZeroAlgebra.lean}):
     * {@code E(p, q) = q + log₀ p = q − 0·ln p}, kept as written and held by the value {@code of} whose logarithm it is.
     * A number or a ratio pair is {@code of} at the order {@code 0/1}. {@code Z}'s product is its {@code +}.
     */
    record ZeroLog<N>(ZeroOrder<N> of) implements Value<N> {
        public ZeroLog {
            Objects.requireNonNull(of);
        }
    }

    /**
     * A sum of zero orders, two or more, every term kept: no order is dropped, since dropping one is a quotient. Terms
     * whose orders are the same pair have been added, so each order is here once, and they stay in the order they
     * were written. A number or a ratio pair is a term at the order {@code 0/1}.
     */
    record ZeroSum<N>(List<ZeroOrder<N>> terms) implements Value<N> {
        public ZeroSum {
            terms = List.copyOf(terms);
            if (terms.size() < 2) throw new IllegalArgumentException("a sum has two terms or more");
        }
    }

    /** One coordinate of a {@link Log}: the ratio {@code top : bottom}, unreduced, {@code bottom} possibly {@code 0}. */
    record Coordinate(LogTerm top, LogTerm bottom) {
        public static Coordinate of(long top, long bottom) {
            return new Coordinate(LogTerm.constant(top), LogTerm.constant(bottom));
        }
    }
}
