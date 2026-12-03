package sibarum.cott.eval;

import sibarum.cott.Lean;
import sibarum.cott.analysis.LogReadings;
import sibarum.cott.notation.Expr;
import sibarum.cott.number.GaussianLevel;
import sibarum.cott.number.Level;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.LogTerm;
import sibarum.cott.value.LogTerm.Atom;
import sibarum.cott.value.Rational;
import sibarum.cott.value.Value;
import sibarum.cott.value.Value.Coordinate;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * The logarithm, cott-lean's {@code L} as a pair of ratios ({@code CottLean/T/LogPair.lean}, {@code T/Bases.lean}),
 * and its own arithmetic:
 *
 * <pre>
 * L(q + p·i)  = (ln N : 1, turn : 1)                   N = p² + q², the turn in (−1/2, 1/2]   Lr
 * L(0)        = (−1 : 0, 0 : 1)                        Lzero (T/ZeroPoint)
 * log_b z     = (scale ÷ scale unit, turn ÷ turn unit)  (a : b) ÷ (c : d) = (a·d : b·c)        logBase, rdiv
 * x + y       = each coordinate a fraction +            (a : b) + (c : d) = (a·d + c·b : b·d)   Lmul, pairPlus
 * </pre>
 *
 * A base is held by its units: {@code 1} is {@code (0 : 1, 1 : 1)}, a whole turn; {@code -1} and {@code i} count half
 * and quarter turns; {@code 0} is {@code (−1 : 0, 0 : 0)} and {@code ω} is {@code (1 : 0, 0 : 0)}; any other value is
 * its own {@code L} ({@code Base.ofPoint}). The classical {@code e} is {@code (2 : 1, 1 : 2π)}, the turn in radians,
 * so IEEE's only.
 *
 * <p>Uncited, and following from {@code L} carrying a product to {@code +}: the sign, {@code −(a : b) = (−a : b)} in
 * each coordinate; a ratio pair's {@code L}, {@code L(a/b) = L(a) + (−L(b))}, which gives {@code Lomega} for
 * {@code 1/0}; and a multiple by a number or a ratio pair {@code k}, each coordinate times {@code k} by the ratio
 * pair's own {@code ×}. Two logarithms have no product in cott-lean, so {@code L × L} is refused.
 */
@Lean({"Lr", "Lzero", "logBase", "rdiv", "Lmul", "pairPlus", "Lomega"})
public final class Logs {

    private Logs() {}

    /** {@code log_b z}, with the base's units {@code b}. */
    static <N> Value.Log<N> logBase(Value<N> z, Value.Log<N> units, Context<N> cx) {
        Value.Log<N> l = of(z, cx);
        return new Value.Log<>(rdiv(l.scale(), units.scale()), rdiv(l.turn(), units.turn()));
    }

    /** The units of a named base. */
    static <N> Value.Log<N> units(Base base, Context<N> cx) {
        return switch (base) {
            case ONE -> new Value.Log<>(Coordinate.of(0, 1), Coordinate.of(1, 1));
            case NEG_ONE -> new Value.Log<>(Coordinate.of(0, 1),
                    new Coordinate(LogTerm.constant(Rational.of(1, 2)), LogTerm.constant(1)));
            case I -> new Value.Log<>(Coordinate.of(0, 1),
                    new Coordinate(LogTerm.constant(Rational.of(1, 4)), LogTerm.constant(1)));
            case ZERO -> new Value.Log<>(Coordinate.of(-1, 0), Coordinate.of(0, 0));
            case OMEGA -> new Value.Log<>(Coordinate.of(1, 0), Coordinate.of(0, 0));
            case E -> {
                if (cx.numberType() != NumberType.IEEE)
                    throw new Unevaluated();
                yield new Value.Log<>(Coordinate.of(2, 1),
                        new Coordinate(LogTerm.constant(1), LogTerm.atom(new Atom.Pi()).times(Rational.of(2, 1))));
            }
        };
    }

    /** {@code L} of a value: a number as the point {@code q + p·i}, a ratio pair {@code a/b} as {@code L(a) − L(b)}. */
    public static <N> Value.Log<N> of(Value<N> z, Context<N> cx) {
        return switch (z) {
            case Value.Num<N>(N n) -> point(n, cx);
            case Value.Pair<N>(N a, N b) -> plus(point(a, cx), neg(point(b, cx)));
            case Value.Log<N> l -> throw new Unevaluated();
            case Value.ZeroLog<N> l0 -> throw new Unevaluated();
            case Value.ZeroOrder<N> zero -> throw new Unevaluated();
            case Value.ZeroSum<N> zeros -> throw new Unevaluated();
        };
    }

    /** {@code Lr p q}, and {@code Lzero} at the origin. */
    private static <N> Value.Log<N> point(N n, Context<N> cx) {
        BigDecimal[] pq = parts(n, cx);
        BigDecimal p = pq[0], q = pq[1];
        if (p.signum() == 0 && q.signum() == 0) return new Value.Log<>(Coordinate.of(-1, 0), Coordinate.of(0, 1));
        BigDecimal norm = p.multiply(p).add(q.multiply(q));
        LogTerm scale = norm.compareTo(BigDecimal.ONE) == 0 ? LogTerm.ZERO : LogTerm.atom(new Atom.Ln(norm));
        return new Value.Log<>(new Coordinate(scale, LogTerm.constant(1)), new Coordinate(turn(p, q), LogTerm.constant(1)));
    }

    /**
     * The turn of {@code q + p·i}, in {@code (−1/2, 1/2]}: exact on the axes and the diagonals, the multiples of an
     * eighth, and kept as written anywhere else, where it is irrational.
     */
    private static LogTerm turn(BigDecimal p, BigDecimal q) {
        int ps = p.signum(), qs = q.signum();
        Rational t = null;
        if (ps == 0) t = qs > 0 ? Rational.ZERO : Rational.of(1, 2);
        else if (qs == 0) t = Rational.of(ps, 4);
        else if (p.abs().compareTo(q.abs()) == 0) t = Rational.of(ps * (qs > 0 ? 1 : 3), 8);
        return t != null ? LogTerm.constant(t) : LogTerm.atom(new Atom.Turn(p, q));
    }

    /** The point's {@code p} and {@code q}, exactly; a double as it is written, its shortest decimal. */
    @SuppressWarnings("unchecked")
    private static <N> BigDecimal[] parts(N n, Context<N> cx) {
        Level<N> l = cx.level();
        if (l instanceof GaussianLevel<?> g) {
            GaussianLevel.C<Object> c = (GaussianLevel.C<Object>) n;
            Level<Object> b = (Level<Object>) g.base();
            return new BigDecimal[]{exact(c.p(), b, cx.numberType()), exact(c.q(), b, cx.numberType())};
        }
        return new BigDecimal[]{BigDecimal.ZERO, exact(n, l, cx.numberType())};
    }

    private static <M> BigDecimal exact(M x, Level<M> l, NumberType type) {
        return type == NumberType.IEEE ? BigDecimal.valueOf(l.approximate(x)) : l.exact(x);
    }

    // ---- the arithmetic of L ----

    /** {@code (a : b) ÷ (c : d) = (a·d : b·c)}: traction's division of ratios, defined for every divisor. */
    private static Coordinate rdiv(Coordinate x, Coordinate y) {
        return new Coordinate(x.top().times(y.bottom()), x.bottom().times(y.top()));
    }

    /** {@code pairPlus}: {@code (a : b) + (c : d) = (a·d + c·b : b·d)}. */
    private static Coordinate pairPlus(Coordinate x, Coordinate y) {
        return new Coordinate(x.top().times(y.bottom()).plus(y.top().times(x.bottom())), x.bottom().times(y.bottom()));
    }

    /** {@code Lmul}: the logarithm of the product, each coordinate a fraction {@code +}. */
    static <N> Value.Log<N> plus(Value.Log<N> x, Value.Log<N> y) {
        return new Value.Log<>(pairPlus(x.scale(), y.scale()), pairPlus(x.turn(), y.turn()));
    }

    /** The sign: {@code (−a : b)} in each coordinate. Uncited. */
    static <N> Value.Log<N> neg(Value.Log<N> x) {
        return new Value.Log<>(new Coordinate(x.scale().top().neg(), x.scale().bottom()),
                new Coordinate(x.turn().top().neg(), x.turn().bottom()));
    }

    /** {@code k·x}: each coordinate times the ratio {@code k}, {@code (a : b)·(m : n) = (a·m : b·n)}. Uncited. */
    static <N> Value.Log<N> times(Value.Log<N> x, Value<N> k, Context<N> cx) {
        Rational[] mn = ratio(k, cx);
        LogTerm m = LogTerm.constant(mn[0]), n = LogTerm.constant(mn[1]);
        return new Value.Log<>(new Coordinate(x.scale().top().times(m), x.scale().bottom().times(n)),
                new Coordinate(x.turn().top().times(m), x.turn().bottom().times(n)));
    }

    /** {@code x / k}: {@code x} times {@code k}'s reciprocal, {@code (m : n)} turned over. Uncited. */
    static <N> Value.Log<N> over(Value.Log<N> x, Value<N> k, Context<N> cx) {
        Rational[] mn = ratio(k, cx);
        LogTerm m = LogTerm.constant(mn[0]), n = LogTerm.constant(mn[1]);
        return new Value.Log<>(new Coordinate(x.scale().top().times(n), x.scale().bottom().times(m)),
                new Coordinate(x.turn().top().times(n), x.turn().bottom().times(m)));
    }

    /** {@code a + b} or {@code a − b} with a logarithm on either side: two logarithms only. */
    static <N> Value<N> add(Value<N> a, Value<N> b, boolean minus) {
        if (Zeros.involved(a, b)) throw new Unevaluated();
        if (!(a instanceof Value.Log<N> x) || !(b instanceof Value.Log<N> y))
            throw new Unevaluated();
        return plus(x, minus ? neg(y) : y);
    }

    /** {@code a × b} with a logarithm on one side and a number or a ratio pair on the other. */
    static <N> Value<N> multiply(Value<N> a, Value<N> b, Context<N> cx) {
        if (a instanceof Value.Log<N> x && b instanceof Value.Log<N>) throw new Unevaluated();
        return a instanceof Value.Log<N> x ? times(x, b, cx) : times((Value.Log<N>) b, a, cx);
    }

    /** {@code a / b}: a logarithm over a number or a ratio pair. */
    static <N> Value<N> divide(Value<N> a, Value<N> b, Context<N> cx) {
        if (Zeros.involved(a, b)) throw new Unevaluated();
        if (!(a instanceof Value.Log<N> x)) throw new Unevaluated();
        if (b instanceof Value.Log<N>) throw new Unevaluated();
        return over(x, b, cx);
    }

    /** A real number {@code k} as {@code (k : 1)}, a real ratio pair as its two sides. */
    private static <N> Rational[] ratio(Value<N> k, Context<N> cx) {
        return switch (k) {
            case Value.Num<N>(N n) -> new Rational[]{real(n, cx), Rational.ONE};
            case Value.Pair<N>(N a, N b) -> new Rational[]{real(a, cx), real(b, cx)};
            case Value.Log<N> l -> throw new Unevaluated();
            case Value.ZeroLog<N> l0 -> throw new Unevaluated();
            case Value.ZeroOrder<N> z -> throw new Unevaluated();
            case Value.ZeroSum<N> zs -> throw new Unevaluated();
        };
    }

    private static <N> Rational real(N n, Context<N> cx) {
        BigDecimal[] pq = parts(n, cx);
        if (pq[0].signum() != 0) throw new Unevaluated();
        return Rational.of(pq[1]);
    }

    // ---- what a quotient of the point forgets (T/Split.lean) ----

    /**
     * Beside {@code log_b(z)} for a whole point {@code z = q + p·i}: its size {@code k = gcd(p, q)} and the scale split,
     * {@code ln N(p, q) = ln N(p₀, q₀) + ln k²}, the size moved to the scale and added (the base's unit divides both
     * alike); and where the turn is written out, the ray's turn, which is the same turn. Only where both parts of the
     * split say something: a size above {@code 1} and a ray that is not a unit.
     */
    @Lean({"T.Unquotiented.logScale_split", "T.Unquotiented.turn_split", "T.scale_size_ray"})
    static <N> void split(Value<N> z, Context<N> cx) {
        if (!(z instanceof Value.Num<N>(N n))) return;
        BigInteger[] pq = whole(n, cx);
        if (pq == null) return;
        BigInteger k = pq[0].gcd(pq[1]);
        if (k.compareTo(BigInteger.ONE) <= 0) return;
        BigInteger p0 = pq[0].divide(k), q0 = pq[1].divide(k);
        BigInteger n0 = p0.multiply(p0).add(q0.multiply(q0));
        if (n0.equals(BigInteger.ONE)) return;
        cx.beside("size", new Expr.Num(k));
        LogTerm ray = LogTerm.atom(new Atom.Ln(new BigDecimal(n0)));
        LogTerm size = LogTerm.atom(new Atom.Ln(new BigDecimal(k.multiply(k))));
        cx.beside("scale split", new Expr.Add(LogReadings.written(ray), LogReadings.written(size)));
        LogTerm turn = turn(new BigDecimal(p0), new BigDecimal(q0));
        if (turn.terms().keySet().stream().anyMatch(m -> !m.atoms().isEmpty()))
            cx.beside("ray turn", LogReadings.written(turn));
    }

    /**
     * The carry of {@code log(x) + log(y)} for two whole points not {@code 0}: the whole turns {@code ⊗} drops to keep
     * the product's turn in {@code (−1/2, 1/2]}, read off three half-planes in integers, so that
     * {@code turn(x·y) = turn x + turn y − carry}. Empty for anything else.
     */
    @Lean({"T.carry", "T.upper", "T.turn_otimes_carry", "T.Unquotiented.L_pairOtimes_carry"})
    static <N> java.util.Optional<BigInteger> carry(Value<N> x, Value<N> y, Context<N> cx) {
        if (!(x instanceof Value.Num<N>(N a)) || !(y instanceof Value.Num<N>(N b))) return java.util.Optional.empty();
        BigInteger[] u = whole(a, cx), v = whole(b, cx);
        if (u == null || v == null) return java.util.Optional.empty();
        if (u[0].signum() == 0 && u[1].signum() == 0 || v[0].signum() == 0 && v[1].signum() == 0)
            return java.util.Optional.empty();
        // (q + p·i)(q' + p'·i): p'' = q·p' + p·q', q'' = q·q' − p·p'
        BigInteger[] w = {u[1].multiply(v[0]).add(u[0].multiply(v[1])), u[1].multiply(v[1]).subtract(u[0].multiply(v[0]))};
        if (upper(u) && upper(v) && !upper(w)) return java.util.Optional.of(BigInteger.ONE);
        if (u[0].signum() < 0 && v[0].signum() < 0 && upper(w)) return java.util.Optional.of(BigInteger.ONE.negate());
        return java.util.Optional.of(BigInteger.ZERO);
    }

    /** The turn is in {@code (0, 1/2]}: the open upper half-plane, with the negative real axis. */
    private static boolean upper(BigInteger[] pq) {
        return pq[0].signum() > 0 || pq[0].signum() == 0 && pq[1].signum() < 0;
    }

    /** The point's {@code p} and {@code q} as whole numbers, or null; a double is never taken as one. */
    private static <N> BigInteger[] whole(N n, Context<N> cx) {
        if (cx.numberType() == NumberType.IEEE) return null;
        BigDecimal[] pq = parts(n, cx);
        try {
            return new BigInteger[]{pq[0].toBigIntegerExact(), pq[1].toBigIntegerExact()};
        } catch (ArithmeticException notWhole) {
            return null;
        }
    }
}
