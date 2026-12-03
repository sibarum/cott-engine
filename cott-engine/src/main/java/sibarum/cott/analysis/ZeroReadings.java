package sibarum.cott.analysis;

import sibarum.cott.Lean;
import sibarum.cott.eval.Context;
import sibarum.cott.notation.Expr;
import sibarum.cott.number.Level;
import sibarum.cott.value.LogTerm;
import sibarum.cott.value.Rational;
import sibarum.cott.value.Value;
import sibarum.cott.value.Value.ZeroOrder;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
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
@Lean({"germ_zero_zero", "polar_forgets", "L_forgets_order", "gauss_two", "split_two", "gauss_zero", "toUnit", "log_mul"})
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

    /** A reading by name. */
    record Reading(String name, Expr math) {}

    /**
     * cott-lean's two readings of a point and an order ({@code CottLean/T/ZeroPoint.lean}), for a coefficient that is a
     * number, real or complex, and not {@code 0} ({@code 0ω} as a point has no log):
     *
     * <ul>
     *   <li><b>log</b> ({@code ZT.log}): {@code ln N(c)} and the turn of {@code c}, beside the order kept whole. The
     *       product becomes {@code +} at both levels ({@code log_mul}). The turn forgets the winding.</li>
     *   <li><b>polar</b> ({@code ZT.polar}), the standard part's: the turn of {@code c}, and the magnitude as a scale
     *       ratio, {@code ln N(c) : 1} at the order {@code 0}, zero's {@code −1 : 0} at a positive order and
     *       {@code ω}'s {@code 1 : 0} at a negative one. None where the order has no value, {@code b = 0}. It forgets
     *       the magnitude once there is a zero: {@code 0·1} and {@code 0·2} read alike ({@code polar_forgets}).</li>
     * </ul>
     */
    static <N> List<Reading> point(ZeroOrder<N> z, Context<N> cx) {
        if (!(z.coefficient() instanceof Value.Num<N>)) return List.of();
        Value.Log<N> l = sibarum.cott.eval.Logs.of(z.coefficient(), cx);
        if (l.scale().bottom().isZero()) return List.of();
        Expr scale = LogReadings.written(l.scale().top()), turn = LogReadings.turn(l.turn().top());
        List<Reading> out = new ArrayList<>(List.of(new Reading("log scale", scale), new Reading("log turn", turn)));
        if (z.b().signum() != 0) {
            int v = z.a().signum() * z.b().signum();
            Expr magnitude = v == 0 ? new Expr.Div(scale, Expr.Num.of(1))
                    : new Expr.Div(v > 0 ? new Expr.Neg(Expr.Num.of(1)) : Expr.Num.of(1), Expr.Num.of(0));
            out.add(new Reading("polar scale", magnitude));
            out.add(new Reading("polar turn", turn));
        }
        return out;
    }

    /**
     * A zero order or a sum of them read in each of traction's products, where {@code 0} meets one relation
     * ({@code CottLean/T/ZeroAlgebra.lean}): the image is a traction pair, written {@code p/q}. In the rows of
     * {@code qtimes} the unit is traction's {@code 0 = 0/1} and {@code Z}'s zero goes to traction's {@code ω = 1/0}
     * ({@code toUnit}, {@code gauss_zero}), so {@code c·0^n} is {@code c·ω^n}:
     *
     * <pre>
     * ⊗   ω² = −1, ω⁻¹ = −ω      0^(2/1) reads 0/(-1), −1 (gauss_two); 0^(4/1) reads 0/1 (gauss_four)
     * ⊚   ω² = 1,  ω⁻¹ = ω       0^(2/1) reads 0/1 (split_two)
     * +   ω² = 0                  0^(2/1) reads 0/0; a negative order has none
     * *   0·0 = 0, unit 1 = 1/1   c reads c/c, c·0^n reads 0/c for n ≥ 1; a negative order has none
     * </pre>
     *
     * Only whole orders {@code (n, 1)} have an image ({@code toUnit} reads the numerator), and only a real number
     * coefficient. A sum's image is its terms' images added coordinatewise, {@code ⊕} (uncited: {@code toUnit} is
     * linear in the coefficient). The {@code +} and {@code *} rows are the file's prose, with no Lean definition.
     */
    static <N> List<Reading> products(List<ZeroOrder<N>> terms, Context<N> cx) {
        Level<N> l = cx.level();
        for (ZeroOrder<N> t : terms)
            if (!t.b().equals(BigInteger.ONE) || !(t.coefficient() instanceof Value.Num<N>(N c)) || !l.real(c))
                return List.of();
        List<Reading> out = new ArrayList<>();
        String[] rows = {"⊗", "⊚", "+", "*"};
        rows:
        for (String row : rows) {
            N p = l.zero(), q = l.zero();
            for (ZeroOrder<N> t : terms) {
                N c = ((Value.Num<N>) t.coefficient()).n();
                // + and * have no inverse of 0, so no image for a negative order
                if (t.a().signum() < 0 && (row.equals("+") || row.equals("*"))) continue rows;
                int n = t.a().min(BigInteger.TWO).intValue();
                switch (row) {
                    case "⊗" -> {
                        switch (t.a().mod(BigInteger.valueOf(4)).intValue()) {
                            case 0 -> q = l.add(q, c);
                            case 1 -> p = l.add(p, c);
                            case 2 -> q = l.sub(q, c);
                            default -> p = l.sub(p, c);
                        }
                    }
                    case "⊚" -> {
                        if (t.a().testBit(0)) p = l.add(p, c);
                        else q = l.add(q, c);
                    }
                    case "+" -> {
                        if (n == 0) q = l.add(q, c);
                        else if (n == 1) p = l.add(p, c);
                    }
                    default -> {
                        if (n == 0) p = l.add(p, c);
                        q = l.add(q, c);
                    }
                }
            }
            out.add(new Reading("under " + row, cx.written(new Value.Pair<>(p, q))));
        }
        return out;
    }

    /**
     * cott-lean's {@code germ} ({@code CottLean/T/ZeroOver.lean}): a literal {@code 0} in a ratio pair read as {@code Z}'s
     * zero, {@code 1·0¹}, in a numerator {@code 0¹} and in a denominator {@code 0⁻¹}, leaving {@code 1} in the
     * coefficient. {@code 0/q} reads {@code (1/q)·0^(1/1)}, {@code p/0} reads {@code (p/1)·0^(-1/1)}, and {@code 0/0}
     * reads {@code (1/1)·0^(0/1)}, {@code 1} ({@code germ_zero_zero}). A reading, not the value: {@code 0/0} stays
     * {@code 0ω}. None for a pair with no zero, which is itself at the order {@code 0}.
     */
    static <N> Optional<Expr> germ(Value.Pair<N> pair, Context<N> cx) {
        Level<N> l = cx.level();
        if (!l.real(pair.p()) || !l.real(pair.q())) return Optional.empty();
        boolean p0 = l.signum(pair.p()) == 0, q0 = l.signum(pair.q()) == 0;
        if (!p0 && !q0) return Optional.empty();
        ZeroOrder<N> z = p0 && q0 ? new ZeroOrder<>(new Value.Pair<>(l.one(), l.one()), BigInteger.ZERO, BigInteger.ONE)
                : p0 ? new ZeroOrder<>(new Value.Pair<>(l.one(), pair.q()), BigInteger.ONE, BigInteger.ONE)
                : new ZeroOrder<>(new Value.Pair<>(pair.p(), l.one()), BigInteger.ONE.negate(), BigInteger.ONE);
        return Optional.of(cx.written(z));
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
