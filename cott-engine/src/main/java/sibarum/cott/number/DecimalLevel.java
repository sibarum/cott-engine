package sibarum.cott.number;


import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * {@link NumberType#DECIMAL}: {@link BigDecimal}, kept to a number of significant digits. {@code +}, {@code −} and
 * {@code ·} are exact until a result has more digits than the limit, and {@code /} is exact where the quotient
 * ends; past that each result is rounded half to even. The level remembers whether any result of the evaluation
 * was rounded, so an answer that is only near its value can say so.
 */
public final class DecimalLevel implements Level<BigDecimal> {

    private final MathContext context;
    private boolean rounded;

    public DecimalLevel(int digits) {
        this.context = new MathContext(digits, RoundingMode.HALF_EVEN);
    }

    /** Whether any value this level gave was rounded to the limit. */
    @Override
    public boolean rounded() {
        return rounded;
    }

    @Override
    public double approximate(BigDecimal a) {
        return a.doubleValue();
    }

    @Override
    public BigDecimal zero() {
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal one() {
        return BigDecimal.ONE;
    }

    @Override
    public BigDecimal ofInteger(BigInteger n) {
        return limited(new BigDecimal(n));
    }

    /** Within the digits, so held without rounding; asking does not count as rounding. */
    @Override
    public boolean holds(BigInteger n) {
        return new BigDecimal(n).precision() <= context.getPrecision();
    }

    @Override
    public Optional<BigDecimal> ofDecimal(BigDecimal d) {
        return Optional.of(limited(d));
    }

    @Override
    public BigDecimal add(BigDecimal a, BigDecimal b) {
        return limited(a.add(b));
    }

    @Override
    public BigDecimal sub(BigDecimal a, BigDecimal b) {
        return limited(a.subtract(b));
    }

    @Override
    public BigDecimal mul(BigDecimal a, BigDecimal b) {
        return limited(a.multiply(b));
    }

    @Override
    public BigDecimal neg(BigDecimal a) {
        return a.negate();
    }

    /** Empty when {@code b} is zero: there the value meets {@code Q}, as over the integers. */
    @Override
    public Optional<BigDecimal> divide(BigDecimal a, BigDecimal b) {
        if (b.signum() == 0) return Optional.empty();
        try {
            return Optional.of(limited(a.divide(b)));
        } catch (ArithmeticException noEnd) {
            rounded = true;
            return Optional.of(a.divide(b, context));
        }
    }

    /** A whole exponent; any other is empty. */
    @Override
    public Optional<BigDecimal> pow(BigDecimal base, BigDecimal exponent) {
        try {
            return power(base, exponent.toBigIntegerExact());
        } catch (ArithmeticException notWhole) {
            return Optional.empty();
        }
    }

    /**
     * By squaring, each product kept to the limit. A negative exponent is the reciprocal of the power, and is empty
     * for a zero base.
     */
    @Override
    public Optional<BigDecimal> power(BigDecimal base, BigInteger n) {
        BigDecimal result = BigDecimal.ONE, square = base;
        try {
            for (BigInteger k = n.abs(); k.signum() > 0; k = k.shiftRight(1)) {
                if (k.testBit(0)) result = mul(result, square);
                if (k.bitLength() > 1) square = mul(square, square);
            }
        } catch (ArithmeticException outOfRange) {
            throw new LimitExceeded("a power of " + write(base) + " is out of a decimal's range");
        }
        return n.signum() < 0 ? divide(BigDecimal.ONE, result) : Optional.of(result);
    }

    /** Positional from {@code 10^-6} up to {@code 10^21}, and as {@code 1.5·10^-7} outside that, as a double is written. */
    @Override
    public int signum(BigDecimal a) {
        return a.signum();
    }

    /** Exact where the digits are a square at an even scale: the root of {@code 2.25} is {@code 1.5}. */
    @Override
    public Optional<BigDecimal> sqrtExact(BigDecimal a) {
        if (a.signum() < 0) return Optional.empty();
        BigInteger u = a.unscaledValue();
        int scale = a.scale();
        if (Math.floorMod(scale, 2) == 1) {
            u = u.multiply(BigInteger.TEN);
            scale++;
        }
        BigInteger s = u.sqrt();
        return s.multiply(s).equals(u) ? Optional.of(new BigDecimal(s, scale / 2)) : Optional.empty();
    }

    @Override
    public BigDecimal exact(BigDecimal a) {
        return a;
    }

    /** The Decimal's own limit: a pair's decimal is given to as many digits as its numbers hold. */
    @Override
    public int digits() {
        return context.getPrecision();
    }

    /** At the finer of the two scales, so the gcd of {@code 0.5} and {@code 2} is {@code 0.5}. */
    @Override
    public Optional<BigDecimal> gcd(BigDecimal a, BigDecimal b) {
        int scale = Math.max(0, Math.max(a.scale(), b.scale()));
        BigInteger g = a.setScale(scale).unscaledValue().gcd(b.setScale(scale).unscaledValue());
        return Optional.of(new BigDecimal(g, scale));
    }

    /** A whole number, written without a scale: {@code 2 / 0.5} is {@code 4}. */
    @Override
    public BigDecimal divideOut(BigDecimal a, BigDecimal d) {
        BigDecimal q = a.divide(d).stripTrailingZeros();
        return q.scale() < 0 ? q.setScale(0) : q;
    }

    @Override
    public String write(BigDecimal a) {
        if (a.signum() == 0) return a.scale() <= 0 ? "0" : a.toPlainString();
        int exponent = a.precision() - a.scale() - 1;
        if (exponent >= -6 && exponent < 21) return a.toPlainString();
        String digits = a.unscaledValue().abs().toString();
        String mantissa = digits.length() == 1 ? digits : digits.charAt(0) + "." + digits.substring(1);
        return (a.signum() < 0 ? "-" : "") + mantissa + "·10^" + exponent;
    }

    private BigDecimal limited(BigDecimal exact) {
        if (exact.precision() <= context.getPrecision()) return exact;
        BigDecimal r = exact.round(context);
        if (r.compareTo(exact) != 0) rounded = true;
        return r;
    }
}
