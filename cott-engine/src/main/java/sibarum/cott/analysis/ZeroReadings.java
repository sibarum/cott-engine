package sibarum.cott.analysis;

import sibarum.cott.eval.Context;
import sibarum.cott.notation.Expr;
import sibarum.cott.number.Level;
import sibarum.cott.value.LogTerm;
import sibarum.cott.value.Rational;
import sibarum.cott.value.Value;
import sibarum.cott.value.Value.ZeroOrder;

import java.math.BigInteger;
import java.util.Optional;

/**
 * What a zero order {@code c·0^(a/b)} reads as, cott-lean's two quotients of it ({@code CottLean/T/ZeroScale.lean}).
 * Neither is the value; each names what it identifies:
 *
 * <ul>
 *   <li><b>ratio</b> ({@code Z.ratio}): the order by its value {@code a/b}, which identifies {@code (a, b)} with
 *       {@code (ka, kb)} for every {@code k ≠ 0}. None where {@code b = 0}.</li>
 *   <li><b>direction</b> ({@code Z.direction}): only {@code k > 0}, the half-plane kept in the coefficient's sign, so
 *       {@code 0^(-1/-1)} reads {@code -0^1} where the ratio reads {@code 0^1}. At {@code b = 0} the order is dropped and
 *       the coefficient takes {@code −sign a}: {@code 0^ω} reads {@code -1}. None for {@code 0^Ω}.</li>
 * </ul>
 */
final class ZeroReadings {

    private ZeroReadings() {}

    /** The order as the pair it is, {@code a/b}. */
    static Expr order(ZeroOrder<?> z) {
        return new Expr.Div(integer(z.a()), integer(z.b()));
    }

    static <N> Optional<Expr> ratio(ZeroOrder<N> z, Context<N> cx) {
        if (z.b().signum() == 0) return Optional.empty();
        return Optional.of(written(z.coefficient(), Rational.of(z.a()).div(Rational.of(z.b())), cx));
    }

    static <N> Optional<Expr> direction(ZeroOrder<N> z, Context<N> cx) {
        if (z.b().signum() != 0) {
            Value<N> c = z.b().signum() < 0 ? negate(z.coefficient(), cx.level()) : z.coefficient();
            return Optional.of(written(c, Rational.of(z.a()).div(Rational.of(z.b())), cx));
        }
        if (z.a().signum() == 0) return Optional.empty();
        Value<N> c = z.a().signum() > 0 ? negate(z.coefficient(), cx.level()) : z.coefficient();
        return Optional.of(written(c, Rational.ZERO, cx));
    }

    /**
     * {@code E(c, (a, b)) = a/b − 0·ln c}, cott-lean's {@code E} written out: the order as the pair it is, and
     * {@code ln c} kept as written, {@code ln|c|}, a ratio pair's as {@code ln|p| − ln|q|}. {@code ln 1} is {@code 0} and
     * drops out. At a coefficient {@code 0} it is {@code a/b + 1} ({@code logZero_zero}, {@code E_zero}).
     */
    static <N> Expr e(Value.ZeroLog<N> log, Context<N> cx) {
        ZeroOrder<N> z = log.of();
        sibarum.cott.number.Level<N> l = cx.level();
        boolean zero = switch (z.coefficient()) {
            case Value.Num<N>(N n) -> l.signum(n) == 0;
            case Value.Pair<N>(N p, N q) -> l.signum(p) == 0;
            default -> false;
        };
        LogTerm ln = zero ? LogTerm.ZERO : switch (z.coefficient()) {
            case Value.Num<N>(N n) -> ln(l.exact(n));
            case Value.Pair<N>(N p, N q) -> ln(l.exact(p)).plus(ln(l.exact(q)).neg());
            default -> throw new IllegalStateException("a coefficient is a number or a ratio pair");
        };
        BigInteger a = zero ? z.a().add(z.b()) : z.a(), b = z.b();
        Expr order = b.equals(BigInteger.ONE) ? integer(a) : new Expr.Div(integer(a), integer(b));
        if (zero || ln.isZero()) return order;
        // the term is 0·(−ln c): written with a − where its first part is negative, so log_0(1/2) is 0·ln|2|
        LogTerm t = ln.neg();
        boolean minus = t.terms().values().iterator().next().signum() < 0;
        Expr term = new Expr.Mul(Expr.Num.of(0), LogReadings.written(minus ? ln : t), false);
        if (a.signum() == 0)
            return minus ? new Expr.Mul(new Expr.Neg(Expr.Num.of(0)), LogReadings.written(ln), false) : term;
        return minus ? new Expr.Sub(order, term) : new Expr.Add(order, term);
    }

    /** {@code ln|n|}, and {@code 0} at {@code n = 1}. */
    private static LogTerm ln(java.math.BigDecimal n) {
        java.math.BigDecimal m = n.abs();
        return m.compareTo(java.math.BigDecimal.ONE) == 0 ? LogTerm.ZERO : LogTerm.atom(new LogTerm.Atom.Ln(m));
    }

    /**
     * The standard part of a sum, cott-lean's {@code st} ({@code T/ResidualProjection.lean}): the coefficient at the order
     * {@code 0}, and {@code 0} where there is none, so every residual reads {@code 0}. It carries {@code +} and {@code ·}
     * to the rationals on finite sums, so only where every order is whole and not negative.
     */
    static <N> Optional<Expr> standardPart(Value.ZeroSum<N> s, Context<N> cx) {
        Value<N> st = new Value.Num<>(cx.level().zero());
        for (ZeroOrder<N> t : s.terms()) {
            if (!t.b().equals(BigInteger.ONE) || t.a().signum() < 0) return Optional.empty();
            if (t.a().signum() == 0) st = t.coefficient();
        }
        return Optional.of(cx.written(st));
    }

    /** {@code c·0^v} with {@code v} a ratio: {@code c} alone at {@code v = 0}. */
    private static <N> Expr written(Value<N> c, Rational v, Context<N> cx) {
        if (v.signum() == 0) return cx.written(c);
        Expr exponent = v.whole() ? integer(v.num())
                : new Expr.Div(integer(v.num()), new Expr.Num(v.den()));
        return replaceOrder(cx.written(new ZeroOrder<>(c, BigInteger.ONE, BigInteger.ONE)), exponent);
    }

    /** The written {@code c·0^(1/1)} with its exponent replaced. */
    private static Expr replaceOrder(Expr e, Expr exponent) {
        return switch (e) {
            case Expr.Pow p -> new Expr.Pow(p.base(), exponent);
            case Expr.Neg n -> new Expr.Neg(replaceOrder(n.operand(), exponent));
            case Expr.Mul m -> new Expr.Mul(m.left(), replaceOrder(m.right(), exponent), m.implicit());
            default -> throw new IllegalStateException("a zero order is written c·0^(a/b)");
        };
    }

    private static <N> Value<N> negate(Value<N> c, Level<N> l) {
        return switch (c) {
            case Value.Num<N>(N x) -> new Value.Num<>(l.neg(x));
            case Value.Pair<N>(N p, N q) -> new Value.Pair<>(l.neg(p), q);
            default -> throw new IllegalStateException("a coefficient is a number or a ratio pair");
        };
    }

    private static Expr integer(BigInteger n) {
        return n.signum() < 0 ? new Expr.Neg(new Expr.Num(n.negate())) : new Expr.Num(n);
    }
}
