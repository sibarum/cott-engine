package sibarum.cott.number;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;

/**
 * The complex pairs over a number type: {@code C(p, q)}, which is {@code q + p·i}, cott-lean's Gaussian reading of a
 * pair ({@code CottLean/T/Gaussian.lean}). A number is {@code C(0, n)}, Lean's {@code complexInt}, and {@code i} is
 * {@code C(1, 0)}. Each part is a number of the underlying type, within its limits:
 *
 * <pre>
 * C(p, q) + C(r, s) = C(p + r, q + s)
 * C(p, q) · C(r, s) = C(ps + qr, qs − pr)
 * −C(p, q)          = C(−p, −q)            the ring's negative
 * </pre>
 *
 * There is no division: {@code /} makes the ratio pair, with complex pairs in it, and no gcd, so that pair has no ray.
 *
 * @param <N> the numbers of the underlying type
 */
public final class GaussianLevel<N> implements Level<GaussianLevel.C<N>> {

    /** {@code q + p·i}. */
    public record C<N>(N p, N q) {}

    private final Level<N> base;

    public GaussianLevel(Level<N> base) {
        this.base = base;
    }

    public Level<N> base() {
        return base;
    }

    public C<N> i() {
        return new C<>(base.one(), base.zero());
    }

    @Override
    public C<N> zero() {
        return new C<>(base.zero(), base.zero());
    }

    @Override
    public C<N> one() {
        return new C<>(base.zero(), base.one());
    }

    @Override
    public C<N> ofInteger(BigInteger n) {
        return new C<>(base.zero(), base.ofInteger(n));
    }

    @Override
    public boolean holds(BigInteger n) {
        return base.holds(n);
    }

    @Override
    public Optional<C<N>> ofDecimal(BigDecimal d) {
        return base.ofDecimal(d).map(x -> new C<>(base.zero(), x));
    }

    @Override
    public C<N> add(C<N> a, C<N> b) {
        return new C<>(base.add(a.p(), b.p()), base.add(a.q(), b.q()));
    }

    @Override
    public C<N> sub(C<N> a, C<N> b) {
        return new C<>(base.sub(a.p(), b.p()), base.sub(a.q(), b.q()));
    }

    @Override
    public C<N> mul(C<N> a, C<N> b) {
        return new C<>(base.add(base.mul(a.p(), b.q()), base.mul(a.q(), b.p())),
                base.sub(base.mul(a.q(), b.q()), base.mul(a.p(), b.p())));
    }

    @Override
    public C<N> neg(C<N> a) {
        return new C<>(base.neg(a.p()), base.neg(a.q()));
    }

    @Override
    public Optional<C<N>> divide(C<N> a, C<N> b) {
        return Optional.empty();
    }

    /** By squaring, every product in the underlying type and within its limits. */
    @Override
    public Optional<C<N>> power(C<N> c, BigInteger n) {
        if (n.signum() < 0) return Optional.empty();
        C<N> result = one(), square = c;
        for (BigInteger k = n; k.signum() > 0; k = k.shiftRight(1)) {
            if (k.testBit(0)) result = mul(result, square);
            if (k.bitLength() > 1) square = mul(square, square);
        }
        return Optional.of(result);
    }

    /** Zero only where both parts are; the sign of a number otherwise, and {@code 1} for anything with {@code i}. */
    @Override
    public int signum(C<N> a) {
        if (base.signum(a.p()) != 0) return 1;
        return base.signum(a.q());
    }

    /** Whether it has no {@code i}: a number, {@code C(0, n)}. */
    @Override
    public boolean real(C<N> a) {
        return base.signum(a.p()) == 0;
    }

    /** The number part exactly; only meaningful where {@link #real}. */
    @Override
    public BigDecimal exact(C<N> a) {
        return base.exact(a.q());
    }

    @Override
    public int digits() {
        return base.digits();
    }

    @Override
    public boolean rounded() {
        return base.rounded();
    }

    /** {@code q + pi}: {@code n} for {@code C(0, n)}, {@code pi} for {@code C(p, 0)}, and {@code i} for a {@code p} of 1. */
    @Override
    public String write(C<N> a) {
        if (base.signum(a.p()) == 0) return base.write(a.q());
        boolean negative = base.signum(a.p()) < 0;
        N magnitude = negative ? base.neg(a.p()) : a.p();
        String im = (base.exact(magnitude).compareTo(BigDecimal.ONE) == 0 ? "" : base.write(magnitude)) + "i";
        if (base.signum(a.q()) == 0) return (negative ? "-" : "") + im;
        return base.write(a.q()) + (negative ? " - " : " + ") + im;
    }

    @Override
    public double approximate(C<N> a) {
        return base.approximate(a.q());
    }

    @Override
    public double imaginary(C<N> a) {
        return base.approximate(a.p());
    }
}
