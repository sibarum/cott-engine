package sibarum.cott.eval;

import sibarum.cott.Lean;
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
 *
 * <p>A sum keeps every order, since dropping one is a quotient: {@code 1 + 0^(1/2)} is a {@link Value.ZeroSum} of two
 * terms. Terms whose orders are the same pair add their coefficients, {@code 0^(1/2) + 0^(1/2) = 2·0^(1/2)}, with
 * fraction {@code +} on ratio coefficients ({@code Residual.R.add_of_ne}). Where they cancel exactly, {@link Cancellation}
 * says what is left: {@code 0} as a coefficient, or the residual {@code 0·x}, the first term one order up
 * ({@code add_neg_self}, {@code cancel_eq}), which then joins the sum at its own order. A product and a whole power of
 * a sum distribute over its terms, as {@code ·} does over {@code +} on values ({@code value_mul_add}), and a sign
 * goes to each term.
 *
 * <p>Nothing else has a rule: a quotient, a coefficient other than {@code 1} to a pair power, and a zero order as an
 * exponent, a turn or a logarithm's argument are left as written ({@link Unevaluated}).
 */
@Lean({"Residual.R.add_of_cancel", "Residual.R.add_of_ne", "value_mul_add"})
final class Zeros {

    private Zeros() {}

    /** Whether a value is or holds a zero order, so the rules here apply. */
    static <N> boolean involved(Value<N> a, Value<N> b) {
        return a instanceof ZeroOrder<N> || b instanceof ZeroOrder<N> || a instanceof Value.ZeroSum<N> || b instanceof Value.ZeroSum<N>;
    }

    /**
     * {@code base ^ exponent}, where a rule here applies: {@code 0} or {@code ω} to a pair, or a zero order to a whole
     * number or a pair. Empty where the power is the ratio pair's own ({@link Power}).
     */
    static <N> Optional<Value<N>> power(Value<N> base, Value<N> exponent, Context<N> cx) {
        Level<N> l = cx.level();
        if (exponent instanceof ZeroOrder<N> || exponent instanceof Value.ZeroSum<N>) throw new Unevaluated();
        if (base instanceof Value.ZeroSum<N> s) return Optional.of(sumPower(s, exponent, cx));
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
        if (a instanceof Value.ZeroSum<N> || b instanceof Value.ZeroSum<N>) {
            Value<N> out = null;
            for (ZeroOrder<N> x : terms(a, cx.level()))
                for (ZeroOrder<N> y : terms(b, cx.level())) {
                    Value<N> product = multiply(x, y, cx);
                    out = out == null ? product : add(out, product, false, cx);
                }
            return out;
        }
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
            case Value.ZeroLog<N> x0 -> throw new Unevaluated();
            case Value.ZeroSum<N> s -> throw new IllegalStateException("a sum is its terms");
        };
    }

    private static <N> Value<N> times(Value<N> c, Value<N> d, Level<N> l) {
        return c instanceof Value.Num<N>(N x) && d instanceof Value.Num<N>(N y)
                ? new Value.Num<>(l.mul(x, y))
                : Ratios.times(Ratios.pair(c, l), Ratios.pair(d, l), l);
    }

    /** A sign on a zero order or a sum of them: on each term. */
    static <N> Value<N> negate(Value<N> v, Level<N> l) {
        return switch (v) {
            case ZeroOrder<N> z -> neg(z, l);
            case Value.ZeroSum<N> s -> new Value.ZeroSum<>(s.terms().stream().map(t -> neg(t, l)).toList());
            default -> throw new IllegalStateException("a sign on a number is the number type's");
        };
    }

    /** A sum to a whole power: the sum times itself, distributed. Anything else has no rule. */
    private static <N> Value<N> sumPower(Value.ZeroSum<N> s, Value<N> exponent, Context<N> cx) {
        Level<N> l = cx.level();
        if (!(exponent instanceof Value.Num<N>(N e)) || !l.real(e)) throw new Unevaluated();
        BigInteger n;
        try {
            n = l.exact(e).toBigIntegerExact();
        } catch (ArithmeticException notWhole) {
            throw new Unevaluated();
        }
        if (n.signum() < 0) throw new Unevaluated();
        if (n.signum() == 0) return new Value.Num<>(l.one());
        if (n.compareTo(BigInteger.valueOf(64)) > 0) throw new LimitExceeded("past the size limit");
        Value<N> out = s;
        for (int k = 1; k < n.intValue(); k++) out = multiply(out, s, cx);
        return out;
    }

    /**
     * Whether {@code a + b} (or {@code a − b}) of two numbers or ratio pairs cancels exactly, so that keeping the residual
     * takes it out of the number type's own arithmetic.
     */
    static <N> boolean cancels(Value<N> a, Value<N> b, boolean minus, Context<N> cx) {
        if (cx.definitions().cancellation() != Cancellation.KEEP) return false;
        if (a instanceof Value.Log<N> || b instanceof Value.Log<N>) return false;
        Level<N> l = cx.level();
        Value<N> other = minus ? negateCoefficient(b, l) : b;
        return exact(a, other, l);
    }

    /**
     * {@code a + b} or {@code a − b} with a zero order or a sum on either side, or under {@link Cancellation#KEEP} an exact
     * cancellation: the terms of {@code b} joined to those of {@code a}, one at a time.
     */
    static <N> Value<N> add(Value<N> a, Value<N> b, boolean minus, Context<N> cx) {
        Level<N> l = cx.level();
        java.util.List<ZeroOrder<N>> out = new java.util.ArrayList<>(terms(a, l));
        for (ZeroOrder<N> t : terms(b, l)) join(out, minus ? neg(t, l) : t, cx);
        if (out.size() > 1) return new Value.ZeroSum<>(out);
        ZeroOrder<N> only = out.getFirst();
        // a number is a term at the order 0/1, and is written as itself
        return only.a().signum() == 0 && only.b().equals(BigInteger.ONE) ? only.coefficient() : only;
    }

    /** Joins {@code t} to the terms: beside them, or added to the one with the same order. */
    private static <N> void join(java.util.List<ZeroOrder<N>> terms, ZeroOrder<N> t, Context<N> cx) {
        join(terms, t, cx, terms.size());
    }

    /** As {@link #join}, a new order going in at {@code at}. */
    private static <N> void join(java.util.List<ZeroOrder<N>> terms, ZeroOrder<N> t, Context<N> cx, int at) {
        Level<N> l = cx.level();
        for (int i = 0; i < terms.size(); i++) {
            ZeroOrder<N> e = terms.get(i);
            if (!e.a().equals(t.a()) || !e.b().equals(t.b())) continue;
            if (cx.definitions().cancellation() == Cancellation.KEEP && exact(e.coefficient(), t.coefficient(), l)) {
                // the residual 0·x: the first term kept, one order up, (a, b) + (1, 1) = (a + b, b)
                terms.remove(i);
                ZeroOrder<N> residual = new ZeroOrder<>(e.coefficient(), e.a().add(e.b()), e.b());
                join(terms, residual, cx, i);
                return;
            }
            terms.set(i, new ZeroOrder<>(plus(e.coefficient(), t.coefficient(), l), e.a(), e.b()));
            return;
        }
        terms.add(at, t);
    }

    /** The terms of a value: a number or a ratio pair is one term at the order {@code 0/1}. */
    private static <N> java.util.List<ZeroOrder<N>> terms(Value<N> v, Level<N> l) {
        return switch (v) {
            case Value.ZeroSum<N> s -> s.terms();
            default -> java.util.List.of(of(v, l));
        };
    }

    /** Coefficients add: two numbers as numbers, otherwise with fraction {@code +}. */
    private static <N> Value<N> plus(Value<N> c, Value<N> d, Level<N> l) {
        return c instanceof Value.Num<N>(N x) && d instanceof Value.Num<N>(N y)
                ? new Value.Num<>(l.add(x, y))
                : Ratios.plus(Ratios.pair(c, l), Ratios.pair(d, l), l);
    }

    private static <N> Value<N> negateCoefficient(Value<N> c, Level<N> l) {
        return switch (c) {
            case Value.Num<N>(N x) -> new Value.Num<>(l.neg(x));
            case Value.Pair<N> p -> Ratios.neg(p, l);
            default -> c;
        };
    }

    /**
     * An exact cancellation of two coefficients, {@code a·d + b·c = 0}, where both are well formed, no coordinate
     * {@code 0} ({@code Residual.R.add_of_cancel}, {@code WF}): {@code 1 + (−1)}, {@code 1/2 + (−2/4)}; not {@code 0 + 0}
     * and not {@code ω + (−ω)}.
     */
    private static <N> boolean exact(Value<N> c, Value<N> d, Level<N> l) {
        if (!(c instanceof Value.Num<N> || c instanceof Value.Pair<N>) || !(d instanceof Value.Num<N> || d instanceof Value.Pair<N>))
            return false;
        Value.Pair<N> x = Ratios.pair(c, l), y = Ratios.pair(d, l);
        for (N n : java.util.List.of(x.p(), x.q(), y.p(), y.q())) if (zero(n, l)) return false;
        return zero(l.add(l.mul(x.p(), y.q()), l.mul(x.q(), y.p())), l);
    }

    private static <N> boolean zero(N n, Level<N> l) {
        return l.real(n) && l.signum(n) == 0;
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
