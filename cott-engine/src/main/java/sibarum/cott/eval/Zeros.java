package sibarum.cott.eval;

import sibarum.cott.number.LimitExceeded;
import sibarum.cott.number.Level;
import sibarum.cott.value.Value;
import sibarum.cott.value.Value.ZeroOrder;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;

/**
 * A coefficient and an order of zero, {@code c·0^(a/b)}, as cott-lean's {@code Z} defines it
 * ({@code CottLean/T/ZeroScale.lean}, {@code T/ZeroOver.lean}):
 *
 * <pre>
 * 0^(a/b)            = Z(1, (a, b))                       zeroPow, the exponent pair kept as the order, ω and Ω included
 * ω^(a/b)            = Z(1, (−a, b))                      monoPow on ω = Z(1, (−1, 1)): 0^(−1, 2) = ω^(1, 2)
 * Z(c, q) · Z(d, r)  = Z(c·d, q + r)                      the product; orders add with fraction +, (a, b) + (c, d) = (ad + cb, bd)
 * k · Z(c, q)        = Z(k·c, q)                          k is Z(k, 0), Z.ofInt
 * −Z(c, q)           = Z(−c, q)                           −0 = (−1)·0, Z.negZero_eq
 * Z(c, q)^n          = Z(c^n, n·q)                        Z.pow_def, for a whole n ≥ 0
 * Z(1, (a, b))^(r/s) = Z(1, (a·r, b·s))                   monoPow, coefficient 1 only
 * </pre>
 *
 * A coefficient multiplies in the engine's own arithmetic: two numbers as numbers, and otherwise as ratio pairs.
 * Nothing else has a rule: a sum, a quotient, a coefficient other than {@code 1} to a pair power, and a zero order as an
 * exponent, a turn or a logarithm's argument are left as written ({@link Unevaluated}).
 */
final class Zeros {

    private Zeros() {}

    /** Whether a value is or holds a zero order, so the rules here apply. */
    static <N> boolean involved(Value<N> a, Value<N> b) {
        return a instanceof ZeroOrder<N> || b instanceof ZeroOrder<N>;
    }

    /**
     * {@code base ^ exponent}, where a rule here applies: {@code 0} or {@code ω} to a pair, or a zero order to a whole
     * number or a pair. Empty where the power is the ratio pair's own ({@link Power}).
     */
    static <N> Optional<Value<N>> power(Value<N> base, Value<N> exponent, Context<N> cx) {
        Level<N> l = cx.level();
        if (exponent instanceof ZeroOrder<N>) throw new Unevaluated();
        return switch (base) {
            case Value.Num<N>(N z) when exponent instanceof Value.Pair<N> pair && l.real(z) && l.signum(z) == 0 -> {
                BigInteger[] r = order(pair, l);
                yield Optional.of(new ZeroOrder<>(new Value.Num<>(l.one()), r[0], r[1]));
            }
            case Value.Pair<N>(N p, N q) when exponent instanceof Value.Pair<N> pair && isOmega(p, q, l) -> {
                BigInteger[] r = order(pair, l);
                yield Optional.of(new ZeroOrder<>(new Value.Num<>(l.one()), r[0].negate(), r[1]));
            }
            case ZeroOrder<N> z -> Optional.of(switch (exponent) {
                case Value.Num<N>(N n) -> whole(z, n, l);
                case Value.Pair<N> pair -> {
                    if (!(z.coefficient() instanceof Value.Num<N>(N c)) || !l.real(c) || l.exact(c).compareTo(BigDecimal.ONE) != 0)
                        throw new Unevaluated();
                    BigInteger[] r = order(pair, l);
                    yield new ZeroOrder<>(z.coefficient(), z.a().multiply(r[0]), z.b().multiply(r[1]));
                }
                default -> throw new Unevaluated();
            });
            default -> Optional.empty();
        };
    }

    /** {@code Z(c, q)^n = Z(c^n, n·q)}, with {@code n·(a, b) = (n·a·b^(n−1), b^n)} for {@code n ≥ 1}. */
    private static <N> ZeroOrder<N> whole(ZeroOrder<N> z, N exponent, Level<N> l) {
        if (!l.real(exponent)) throw new Unevaluated();
        BigInteger n;
        try {
            n = l.exact(exponent).toBigIntegerExact();
        } catch (ArithmeticException notWhole) {
            throw new Unevaluated();
        }
        if (n.signum() < 0) throw new Unevaluated();
        if (n.signum() == 0) return new ZeroOrder<>(new Value.Num<>(l.one()), BigInteger.ZERO, BigInteger.ONE);
        if (n.bitLength() > 31 || (z.b().abs().bitLength() - 1L) * n.longValue() > 1 << 16)
            throw new LimitExceeded("past the size limit");
        int k = n.intValue();
        Value<N> c = switch (z.coefficient()) {
            case Value.Num<N>(N x) -> new Value.Num<>(raise(x, n, l));
            case Value.Pair<N>(N p, N q) -> new Value.Pair<>(raise(p, n, l), raise(q, n, l));
            default -> throw new IllegalStateException("a coefficient is a number or a ratio pair");
        };
        return new ZeroOrder<>(c, n.multiply(z.a()).multiply(z.b().pow(k - 1)), z.b().pow(k));
    }

    private static <N> N raise(N x, BigInteger n, Level<N> l) {
        return l.power(x, n).orElseThrow(() -> new LimitExceeded("past the size limit"));
    }

    /** {@code a × b}, with a zero order on either side. */
    static <N> Value<N> multiply(Value<N> a, Value<N> b, Context<N> cx) {
        Level<N> l = cx.level();
        ZeroOrder<N> x = of(a, l), y = of(b, l);
        // k · Z(c, q) keeps q exactly: (a, b) + (0, 1) = (a, b)
        if (!(a instanceof ZeroOrder<N>)) return new ZeroOrder<>(times(x.coefficient(), y.coefficient(), l), y.a(), y.b());
        if (!(b instanceof ZeroOrder<N>)) return new ZeroOrder<>(times(x.coefficient(), y.coefficient(), l), x.a(), x.b());
        return new ZeroOrder<>(times(x.coefficient(), y.coefficient(), l),
                x.a().multiply(y.b()).add(y.a().multiply(x.b())), x.b().multiply(y.b()));
    }

    /** {@code −Z(c, q) = Z(−c, q)}. */
    static <N> ZeroOrder<N> neg(ZeroOrder<N> z, Level<N> l) {
        Value<N> c = switch (z.coefficient()) {
            case Value.Num<N>(N x) -> new Value.Num<>(l.neg(x));
            case Value.Pair<N> p -> Ratios.neg(p, l);
            default -> throw new IllegalStateException("a coefficient is a number or a ratio pair");
        };
        return new ZeroOrder<>(c, z.a(), z.b());
    }

    /** A number or a ratio pair as itself at order {@code 0}, {@code Z(k, (0, 1))}. A logarithm has no rule. */
    private static <N> ZeroOrder<N> of(Value<N> v, Level<N> l) {
        return switch (v) {
            case ZeroOrder<N> z -> z;
            case Value.Num<N> n -> new ZeroOrder<>(n, BigInteger.ZERO, BigInteger.ONE);
            case Value.Pair<N> p -> new ZeroOrder<>(p, BigInteger.ZERO, BigInteger.ONE);
            case Value.Log<N> x -> throw new Unevaluated();
        };
    }

    private static <N> Value<N> times(Value<N> c, Value<N> d, Level<N> l) {
        return c instanceof Value.Num<N>(N x) && d instanceof Value.Num<N>(N y)
                ? new Value.Num<>(l.mul(x, y))
                : Ratios.times(Ratios.pair(c, l), Ratios.pair(d, l), l);
    }

    /** {@code ω} is the pair {@code 1/0}. */
    private static <N> boolean isOmega(N p, N q, Level<N> l) {
        return l.real(p) && l.real(q) && l.signum(q) == 0 && l.exact(p).compareTo(BigDecimal.ONE) == 0;
    }

    /** An exponent pair as an order: two whole numbers, real. Anything else has no rule. */
    private static <N> BigInteger[] order(Value.Pair<N> pair, Level<N> l) {
        if (!l.real(pair.p()) || !l.real(pair.q())) throw new Unevaluated();
        try {
            return new BigInteger[]{l.exact(pair.p()).toBigIntegerExact(), l.exact(pair.q()).toBigIntegerExact()};
        } catch (ArithmeticException notWhole) {
            throw new Unevaluated();
        }
    }
}
