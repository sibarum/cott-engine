package sibarum.cott.eval;

import sibarum.cott.Lean;
import sibarum.cott.number.Level;
import sibarum.cott.value.Value;
import sibarum.cott.value.Value.ZeroLog;
import sibarum.cott.value.Value.ZeroOrder;

import java.math.BigInteger;

/**
 * The logarithm in base {@code 0}, cott-lean's {@code E = log₀ Z} ({@code CottLean/T/ZeroAlgebra.lean}):
 *
 * <pre>
 * log_0(c·0^q)        = E(c, q) = q + log₀ c = q − 0·ln c        ln 0 = −ω and 0·ω = 1 give log₀ c = −0·ln c
 * log_0(0)            = 1                                       logZero_zero; E(0, q) = E(1, q + 1), E_zero
 * E(a, m) + E(b, n)   = E(ab, m + n)                            E_add: Z's product is E's +
 * E(0, m) + E(b, n)   = E(b, m + n + 1)                         E_add_zero: the other coefficient is kept
 * k·E(p, q)           = E(p^k, k·q)                             E_nsmul, a whole k ≥ 0
 * E(p, q) + r         = E(p, q + r)                             E_add_C, r a number or a pair of whole numbers
 * E(q, 0) / E(p, 0)   = log_p(q)                                E_eq_B_mul: the 0 of the ratio cancels to B(p, q)
 * </pre>
 *
 * The order is the pair as written, added with fraction {@code +}, never read through its ratio. A coefficient is a
 * real number or ratio pair, positive or {@code 0}; a negative or complex one has no rule that keeps its sign, and is
 * left as written, as is anything else: a sum of zero orders, {@code E − E}, {@code E·E}, a sign.
 */
@Lean({"E_add", "E_add_zero", "E_nsmul", "E_add_C", "E_eq_B_mul", "logZero_zero"})
final class ZeroLogs {

    private ZeroLogs() {}

    /** {@code log_0(z)}. */
    static <N> ZeroLog<N> of(Value<N> z, Context<N> cx) {
        Level<N> l = cx.level();
        ZeroOrder<N> order = switch (z) {
            case ZeroOrder<N> o -> o;
            case Value.Num<N> n -> new ZeroOrder<>(n, BigInteger.ZERO, BigInteger.ONE);
            case Value.Pair<N> p -> new ZeroOrder<>(p, BigInteger.ZERO, BigInteger.ONE);
            default -> throw new Unevaluated();
        };
        if (sign(order.coefficient(), l) < 0) throw new Unevaluated();
        return new ZeroLog<>(order);
    }

    /** {@code a + b} or {@code a − b} with {@code E} on either side. */
    static <N> Value<N> add(Value<N> a, Value<N> b, boolean minus, Context<N> cx) {
        Level<N> l = cx.level();
        if (a instanceof ZeroLog<N> x && b instanceof ZeroLog<N> y) {
            if (minus) throw new Unevaluated();
            ZeroOrder<N> p = x.of(), q = y.of();
            if (sign(p.coefficient(), l) == 0 || sign(q.coefficient(), l) == 0) {
                // E(0, m) + E(b, n) = E(b, m + n + 1)
                ZeroOrder<N> kept = sign(p.coefficient(), l) == 0 ? q : p;
                BigInteger[] mn = plus(p.a(), p.b(), q.a(), q.b());
                BigInteger[] order = plus(mn[0], mn[1], BigInteger.ONE, BigInteger.ONE);
                return new ZeroLog<>(new ZeroOrder<>(kept.coefficient(), order[0], order[1]));
            }
            return new ZeroLog<>((ZeroOrder<N>) Zeros.multiply(p, q, cx));
        }
        ZeroLog<N> e = a instanceof ZeroLog<N> x ? x : (ZeroLog<N>) b;
        Value<N> r = a instanceof ZeroLog<N> ? b : a;
        if (minus && a != e) throw new Unevaluated();
        BigInteger[] s = whole(r, l);
        if (minus) s[0] = s[0].negate();
        BigInteger[] order = plus(e.of().a(), e.of().b(), s[0], s[1]);
        return new ZeroLog<>(new ZeroOrder<>(e.of().coefficient(), order[0], order[1]));
    }

    /** {@code k·E}, a whole {@code k ≥ 0} on either side: {@code Z}'s power. */
    static <N> Value<N> multiply(Value<N> a, Value<N> b, Context<N> cx) {
        if (a instanceof ZeroLog<N> && b instanceof ZeroLog<N>) throw new Unevaluated();
        ZeroLog<N> e = a instanceof ZeroLog<N> x ? x : (ZeroLog<N>) b;
        Value<N> k = a instanceof ZeroLog<N> ? b : a;
        if (!(k instanceof Value.Num<N>)) throw new Unevaluated();
        Value<N> power = Zeros.power(e.of(), k, cx).orElseThrow(Unevaluated::new);
        return new ZeroLog<>((ZeroOrder<N>) power);
    }

    /** {@code E(q, 0) / E(p, 0) = log_p(q)}: both at the order {@code 0/1}, both coefficients positive, {@code p} not 1. */
    static <N> Value<N> divide(Value<N> a, Value<N> b, Context<N> cx) {
        Level<N> l = cx.level();
        if (!(a instanceof ZeroLog<N> x) || !(b instanceof ZeroLog<N> y)) throw new Unevaluated();
        for (ZeroOrder<N> z : java.util.List.of(x.of(), y.of()))
            if (z.a().signum() != 0 || !z.b().equals(BigInteger.ONE) || sign(z.coefficient(), l) <= 0)
                throw new Unevaluated();
        Value<N> p = y.of().coefficient(), q = x.of().coefficient();
        if (p instanceof Value.Num<N>(N n) && l.exact(n).compareTo(java.math.BigDecimal.ONE) == 0) throw new Unevaluated();
        Value.Log<N> ratio = Logs.logBase(q, Logs.of(p, cx), cx);
        return new Value.Log<>(ratio.scale(), ratio.turn(), true);
    }

    /** {@code −1}, {@code 0} or {@code 1} for a real coefficient; {@code −1} for anything with no sign to keep. */
    static <N> int sign(Value<N> c, Level<N> l) {
        return switch (c) {
            case Value.Num<N>(N n) -> l.real(n) ? l.signum(n) : -1;
            case Value.Pair<N>(N p, N q) -> {
                if (!l.real(p) || !l.real(q) || l.signum(q) == 0) yield -1;
                yield l.signum(p) * l.signum(q);
            }
            default -> -1;
        };
    }

    /** A number or a pair of whole numbers as an order pair. */
    private static <N> BigInteger[] whole(Value<N> r, Level<N> l) {
        try {
            return switch (r) {
                case Value.Num<N>(N n) when l.real(n) -> new BigInteger[]{l.exact(n).toBigIntegerExact(), BigInteger.ONE};
                case Value.Pair<N>(N p, N q) when l.real(p) && l.real(q) ->
                        new BigInteger[]{l.exact(p).toBigIntegerExact(), l.exact(q).toBigIntegerExact()};
                default -> throw new Unevaluated();
            };
        } catch (ArithmeticException notWhole) {
            throw new Unevaluated();
        }
    }

    /** Fraction {@code +} on orders: {@code (a, b) + (c, d) = (ad + cb, bd)}. */
    private static BigInteger[] plus(BigInteger a, BigInteger b, BigInteger c, BigInteger d) {
        return new BigInteger[]{a.multiply(d).add(c.multiply(b)), b.multiply(d)};
    }
}
