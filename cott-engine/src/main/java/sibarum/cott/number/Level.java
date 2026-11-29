package sibarum.cott.number;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;

/**
 * The numbers of a {@link NumberType}, at the bottom of every value, and how {@code +}, {@code −}, {@code ·},
 * {@code /} and {@code ^} act on them.
 *
 * <p>An operation a level does not have is not an error. {@link #divide} and the powers answer empty, and the value
 * meets the traction algebra whose reading is that operation, as {@code a / b} over the integers is {@code Q(a, b)}.
 *
 * @param <V> the values of this level
 */
public interface Level<V> {

    V zero();

    V one();

    V ofInteger(BigInteger n);

    /** Whether this level holds the whole number {@code n} exactly, within its size limit and without rounding. */
    default boolean holds(BigInteger n) {
        try {
            ofInteger(n);
            return true;
        } catch (LimitExceeded tooLarge) {
            return false;
        }
    }

    /** A decimal literal, or empty where this level does not take one. */
    Optional<V> ofDecimal(BigDecimal d);

    V add(V a, V b);

    /** {@code a − b}. It is {@code a + (−b)} unless the level's own subtraction differs. */
    default V sub(V a, V b) {
        return add(a, neg(b));
    }

    V mul(V a, V b);

    V neg(V a);

    /** {@code a / b}, or empty where this level cannot divide {@code a} by {@code b}. */
    Optional<V> divide(V a, V b);

    /** {@code base ^ n} for a whole {@code n}, or empty where this level has no such power. */
    Optional<V> power(V base, BigInteger n);

    /** {@code base ^ exponent} for an exponent of this level, or empty where this level has no such power. */
    default Optional<V> pow(V base, V exponent) {
        return Optional.empty();
    }

    /** -1, 0 or 1, as the value is below, at or above zero. */
    int signum(V a);

    /** The square root of {@code a} where it is a value of this level exactly, otherwise empty. */
    default Optional<V> sqrtExact(V a) {
        return Optional.empty();
    }

    /** The value exactly, as a decimal, for digits that a pair of values divides out to. */
    BigDecimal exact(V a);

    /**
     * The greatest common divisor of {@code a} and {@code b}, not negative, or empty where this level has none. It is
     * what a quotient by the multiples of a pair (its ray) divides out.
     */
    default Optional<V> gcd(V a, V b) {
        return Optional.empty();
    }

    /** {@code a} with {@code d} divided out, where {@code d} divides it exactly, as a {@link #gcd} does. */
    default V divideOut(V a, V d) {
        throw new UnsupportedOperationException("this level has no gcd to divide out");
    }

    /** Significant digits for a decimal that a pair divides out to. */
    default int digits() {
        return 16;
    }

    /** The value as the calculator writes it. */
    String write(V a);

    /** The nearest double, for drawing and for comparing at a glance. */
    double approximate(V a);

    /** Whether the value is a number on the line, with no {@code i}; every value of a number type is. */
    default boolean real(V a) {
        return true;
    }

    /** The {@code i} part's nearest double; {@code 0} for a number type's own values. */
    default double imaginary(V a) {
        return 0;
    }

    /**
     * Whether a value this level gave may not be the one written or computed: a Decimal past its limit, and every
     * double. An Integer is never rounded; past its limit it is refused.
     */
    default boolean rounded() {
        return false;
    }
}
