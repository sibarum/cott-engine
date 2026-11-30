package sibarum.cott.value;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * An exact rational in lowest terms, {@code den > 0}: a real number inside a logarithm's coordinates. cott-lean's
 * coordinates are reals ({@code Ratio := ℝ × ℝ}), so {@code 1/2} here is the number one half, with no pair to keep
 * unreduced. The unreduced pairs are the coordinates themselves.
 */
public record Rational(BigInteger num, BigInteger den) {

    public static final Rational ZERO = new Rational(BigInteger.ZERO, BigInteger.ONE);
    public static final Rational ONE = new Rational(BigInteger.ONE, BigInteger.ONE);

    public Rational {
        if (den.signum() == 0) throw new ArithmeticException("a rational over 0");
        if (den.signum() < 0) {
            num = num.negate();
            den = den.negate();
        }
        BigInteger g = num.gcd(den);
        if (g.signum() != 0 && !g.equals(BigInteger.ONE)) {
            num = num.divide(g);
            den = den.divide(g);
        }
    }

    public static Rational of(long num, long den) {
        return new Rational(BigInteger.valueOf(num), BigInteger.valueOf(den));
    }

    public static Rational of(BigInteger n) {
        return new Rational(n, BigInteger.ONE);
    }

    /** A decimal exactly. */
    public static Rational of(BigDecimal d) {
        return d.scale() <= 0 ? of(d.toBigIntegerExact())
                : new Rational(d.unscaledValue(), BigInteger.TEN.pow(d.scale()));
    }

    public Rational add(Rational o) {
        return new Rational(num.multiply(o.den).add(o.num.multiply(den)), den.multiply(o.den));
    }

    public Rational mul(Rational o) {
        return new Rational(num.multiply(o.num), den.multiply(o.den));
    }

    public Rational div(Rational o) {
        return new Rational(num.multiply(o.den), den.multiply(o.num));
    }

    public Rational neg() {
        return new Rational(num.negate(), den);
    }

    public int signum() {
        return num.signum();
    }

    public boolean whole() {
        return den.equals(BigInteger.ONE);
    }

    /** The decimal it is, when it ends: a denominator of only 2s and 5s. Empty otherwise. */
    public java.util.Optional<BigDecimal> terminating() {
        BigInteger d = den;
        int twos = d.getLowestSetBit();
        d = d.shiftRight(twos);
        BigInteger five = BigInteger.valueOf(5);
        while (d.mod(five).signum() == 0) {
            d = d.divide(five);
        }
        if (!d.equals(BigInteger.ONE)) return java.util.Optional.empty();
        return java.util.Optional.of(new BigDecimal(num).divide(new BigDecimal(den)));
    }

    public double toDouble() {
        return new BigDecimal(num).divide(new BigDecimal(den), java.math.MathContext.DECIMAL64).doubleValue();
    }
}
