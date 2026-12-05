package sibarum.cott.eval;

import sibarum.cott.analysis.Coordinate;
import sibarum.cott.analysis.Extremum;
import sibarum.cott.analysis.Graph;
import sibarum.cott.analysis.Rung;
import sibarum.cott.notation.Expr;
import sibarum.cott.number.Level;
import sibarum.cott.value.Value;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * An expression in one free variable as a polynomial: its coefficients, collected by {@code +}, {@code −}, {@code ×},
 * {@code /} by a number and {@code ^} by a whole number, each in the same arithmetic as the operation itself, so a
 * pair stays a pair and is never reduced. A term whose coefficient is zero is dropped, which is where collecting erases
 * what was written ({@code x − x} is {@code 0}); the expression as written is kept beside it.
 *
 * <p>The graph's features come from it: a line's root {@code -c/b}; a quadratic's roots {@code (-b ± √D)/(2a)} and
 * vertex {@code (-b/(2a), -D/(4a))}, every one exact; above that, roots and extrema found numerically, but an
 * extremum's {@code x} exact where it is the root of a quadratic. Table: {@code tables/06-variables.md}.
 */
public final class Polynomial<N> {

    /** Past this degree a power is not multiplied out, and the expression has no graph. */
    private static final int MAX_DEGREE = 1000;

    private final Level<N> l;
    /** Power to coefficient, none zero. */
    private final TreeMap<Integer, Value<N>> terms;

    private Polynomial(Level<N> l, Map<Integer, Value<N>> terms) {
        this.l = l;
        this.terms = new TreeMap<>(Comparator.reverseOrder());
        terms.forEach((k, c) -> {
            if (!zero(c, l)) this.terms.put(k, c);
        });
    }

    /**
     * {@code e} as a polynomial in {@code variable}, or empty where it is not one. An exponent that is negative, a pair
     * or not whole is refused, as {@code ^} refuses it.
     */
    public static <N> Optional<Collected<N>> of(Expr e, String variable, Level<N> l) {
        try {
            return Optional.ofNullable(collect(e, variable, l));
        } catch (Unevaluated noRule) {
            return Optional.empty();
        }
    }

    /**
     * What an expression collects to: a polynomial, {@code bottom} null; or, once it is divided by an expression in the
     * variable, a pair of polynomials {@code top/bottom}, in the pair arithmetic {@code /} makes for numbers.
     */
    public record Collected<N>(Polynomial<N> top, Polynomial<N> bottom) {

        public boolean quotient() {
            return bottom != null;
        }

        Polynomial<N> under() {
            return bottom != null ? bottom : constant(new Value.Num<>(top.l.one()), top.l);
        }
    }

    private static <N> Collected<N> poly(Polynomial<N> p) {
        return new Collected<>(p, null);
    }

    private static <N> Collected<N> collect(Expr e, String v, Level<N> l) {
        return switch (e) {
            case Expr.Num n -> poly(constant(new Value.Num<>(l.ofInteger(n.value())), l));
            case Expr.Decimal d -> l.ofDecimal(d.value()).map(x -> poly(constant(new Value.Num<>(x), l))).orElse(null);
            case Expr.Omega o -> poly(constant(new Value.Pair<>(l.one(), l.zero()), l));
            case Expr.Under u -> {
                Optional<N> n = switch (u.number()) {
                    case Expr.Num x -> Optional.of(l.ofInteger(x.value()));
                    case Expr.Decimal x -> l.ofDecimal(x.value());
                    default -> Optional.empty();
                };
                yield n.map(x -> poly(constant(new Value.Pair<>(x, l.neg(l.one())), l))).orElse(null);
            }
            case Expr.Var x -> x.name().equals(v) ? poly(new Polynomial<>(l, Map.of(1, new Value.Num<>(l.one())))) : null;
            // a remainder is not a polynomial
            case Expr.Mod m -> null;
            case Expr.Neg n -> {
                Collected<N> c = collect(n.operand(), v, l);
                yield c == null ? null : new Collected<>(c.top.map(k -> neg(k, l)), c.bottom);
            }
            case Expr.Add a -> both(a.left(), a.right(), v, l, (x, y) -> !x.quotient() && !y.quotient() ? poly(x.top.plus(y.top))
                    : new Collected<>(x.top.times(y.under()).plus(y.top.times(x.under())), x.under().times(y.under())));
            case Expr.Sub s -> both(s.left(), s.right(), v, l, (x, y) -> !x.quotient() && !y.quotient() ? poly(x.top.minus(y.top))
                    : new Collected<>(x.top.times(y.under()).minus(y.top.times(x.under())), x.under().times(y.under())));
            case Expr.Mul m -> both(m.left(), m.right(), v, l, (x, y) -> !x.quotient() && !y.quotient() ? poly(x.top.times(y.top))
                    : new Collected<>(x.top.times(y.top), x.under().times(y.under())));
            case Expr.Div d -> both(d.left(), d.right(), v, l, (x, y) -> {
                if (!y.quotient() && y.top.degree() <= 0) {
                    // by a number: each coefficient divided, as in stage 6
                    Value<N> by = y.top.coefficient(0);
                    return x.quotient() ? new Collected<>(x.top, x.bottom.map(k -> mul(k, by, l)))
                            : poly(x.top.map(k -> div(k, by, l)));
                }
                return new Collected<>(x.top.times(y.under()), x.under().times(y.top));
            });
            case Expr.Pow p -> {
                Collected<N> base = collect(p.base(), v, l), exponent = collect(p.exponent(), v, l);
                if (base == null || exponent == null || exponent.quotient() || exponent.top.degree() > 0) yield null;
                // a pair exponent, 0^(1/2) among them, is no polynomial: left as written
                if (exponent.top.coefficient(0) instanceof Value.Pair<N>) yield null;
                BigInteger n = whole(exponent.top.coefficient(0), l);
                int degree = Math.max(base.top.degree(), base.bottom == null ? 0 : base.bottom.degree());
                if (n.compareTo(BigInteger.valueOf(MAX_DEGREE)) > 0 || degree * n.longValue() > MAX_DEGREE) yield null;
                Polynomial<N> top = constant(new Value.Num<>(l.one()), l), bottom = top;
                for (int k = 0; k < n.intValue(); k++) {
                    top = top.times(base.top);
                    if (base.quotient()) bottom = bottom.times(base.bottom);
                }
                yield new Collected<>(top, base.quotient() ? bottom : null);
            }
            case Expr.Named x -> null;
            case Expr.Call c -> null;
        };
    }

    private interface Combine<N> {
        Collected<N> apply(Collected<N> a, Collected<N> b);
    }

    private static <N> Collected<N> both(Expr a, Expr b, String v, Level<N> l, Combine<N> op) {
        Collected<N> p = collect(a, v, l), q = collect(b, v, l);
        return p == null || q == null ? null : op.apply(p, q);
    }

    /** An exponent's value as a whole number, not negative, or refused as {@code ^} refuses it. */
    private static <N> BigInteger whole(Value<N> e, Level<N> l) {
        if (!(e instanceof Value.Num<N>(N n))) throw new Unevaluated();
        BigDecimal exact = l.exact(n);
        if (exact.signum() < 0) throw new Unevaluated();
        try {
            return exact.toBigIntegerExact();
        } catch (ArithmeticException notWhole) {
            throw new Unevaluated();
        }
    }

    private static <N> Polynomial<N> constant(Value<N> c, Level<N> l) {
        return new Polynomial<>(l, Map.of(0, c));
    }

    private Polynomial<N> map(java.util.function.UnaryOperator<Value<N>> f) {
        Map<Integer, Value<N>> out = new TreeMap<>();
        terms.forEach((k, c) -> out.put(k, f.apply(c)));
        return new Polynomial<>(l, out);
    }

    private Polynomial<N> plus(Polynomial<N> o) {
        TreeMap<Integer, Value<N>> out = new TreeMap<>(terms);
        o.terms.forEach((k, c) -> out.merge(k, c, (a, b) -> add(a, b, l)));
        return new Polynomial<>(l, out);
    }

    private Polynomial<N> minus(Polynomial<N> o) {
        TreeMap<Integer, Value<N>> out = new TreeMap<>(terms);
        o.terms.forEach((k, c) -> out.merge(k, neg(c, l), (a, b) -> sub(a, neg(b, l), l)));
        return new Polynomial<>(l, out);
    }

    private Polynomial<N> times(Polynomial<N> o) {
        TreeMap<Integer, Value<N>> out = new TreeMap<>();
        terms.forEach((i, a) -> o.terms.forEach((j, b) -> out.merge(i + j, mul(a, b, l), (x, y) -> add(x, y, l))));
        return new Polynomial<>(l, out);
    }

    // ---- the arithmetic of the operations: two numbers stay a number, a pair on either side makes a pair ----

    private static <N> Value<N> add(Value<N> a, Value<N> b, Level<N> l) {
        return a instanceof Value.Num<N>(N x) && b instanceof Value.Num<N>(N y) ? new Value.Num<>(l.add(x, y))
                : Ratios.plus(Ratios.pair(a, l), Ratios.pair(b, l), l);
    }

    private static <N> Value<N> sub(Value<N> a, Value<N> b, Level<N> l) {
        return a instanceof Value.Num<N>(N x) && b instanceof Value.Num<N>(N y) ? new Value.Num<>(l.sub(x, y))
                : Ratios.minus(Ratios.pair(a, l), Ratios.pair(b, l), l);
    }

    private static <N> Value<N> mul(Value<N> a, Value<N> b, Level<N> l) {
        return a instanceof Value.Num<N>(N x) && b instanceof Value.Num<N>(N y) ? new Value.Num<>(l.mul(x, y))
                : Ratios.times(Ratios.pair(a, l), Ratios.pair(b, l), l);
    }

    private static <N> Value<N> neg(Value<N> a, Level<N> l) {
        return switch (a) {
            case Value.Num<N>(N x) -> new Value.Num<>(l.neg(x));
            case Value.Pair<N> p -> Ratios.neg(p, l);
            case Value.Log<N> x -> throw new Unevaluated();
            case Value.ZeroLog<N> x0 -> throw new Unevaluated();
            case Value.ZeroOrder<N> z -> throw new Unevaluated();
            case Value.ZeroSum<N> zs -> throw new Unevaluated();
        };
    }

    /** A number that is zero, or a pair {@code 0/q} with {@code q} not zero; {@code 0/0} is kept. */
    private static <N> boolean zero(Value<N> c, Level<N> l) {
        return switch (c) {
            case Value.Num<N>(N x) -> l.signum(x) == 0;
            case Value.Pair<N>(N p, N q) -> l.signum(p) == 0 && l.signum(q) != 0;
            case Value.Log<N> x -> false;
            case Value.ZeroLog<N> x0 -> false;
            case Value.ZeroOrder<N> z -> false;
            case Value.ZeroSum<N> zs -> false;
        };
    }

    /** The highest power with a coefficient; {@code -1} for the zero polynomial. */
    public int degree() {
        return terms.isEmpty() ? -1 : terms.firstKey();
    }

    private Value<N> coefficient(int k) {
        return terms.getOrDefault(k, new Value.Num<>(l.zero()));
    }

    // ---- written ----

    /** Collected, highest power first, as in {@code x^2 + 2x + 1}; {@code 0} for the zero polynomial. */
    public Expr written(String variable, Context<N> cx) {
        Expr out = null;
        for (Map.Entry<Integer, Value<N>> t : terms.entrySet()) {
            int k = t.getKey();
            Value<N> c = t.getValue();
            boolean negative = c instanceof Value.Num<N>(N x) && l.signum(x) < 0;
            Value<N> magnitude = negative ? neg(c, l) : c;
            Expr power = k == 0 ? null : k == 1 ? new Expr.Var(variable) : new Expr.Pow(new Expr.Var(variable), Expr.Num.of(k));
            boolean one = magnitude instanceof Value.Num<N>(N x) && l.exact(x).compareTo(BigDecimal.ONE) == 0;
            Expr term = power == null ? cx.written(magnitude) : one ? power : new Expr.Mul(cx.written(magnitude), power, true);
            out = out == null ? (negative ? new Expr.Neg(term) : term) : negative ? new Expr.Sub(out, term) : new Expr.Add(out, term);
        }
        return out == null ? cx.written(new Value.Num<>(l.zero())) : out;
    }

    // ---- the graph ----

    /** The graph's features, or empty where the engine cannot find them yet. */
    public Optional<Graph> graph(String variable, Context<N> cx) {
        Rung rung = l.rounded() ? Rung.UP_TO_ERROR : Rung.EXACT;
        for (Value<N> c : terms.values())
            if (c instanceof Value.Pair<N>(N p, N q) && l.signum(q) == 0) return Optional.empty(); // stage 7
        int degree = degree();
        Optional<Coordinate> y = Optional.of(exact(coefficient(0), cx, rung));
        if (degree < 0) return Optional.of(new Graph(variable, true, List.of(), y, List.of()));
        if (degree == 0) return Optional.of(new Graph(variable, false, List.of(), y, List.of()));
        if (degree == 1) {
            Value<N> root = Ratios.divide(Ratios.pair(neg(coefficient(0), l), l), Ratios.pair(coefficient(1), l), l);
            return Optional.of(new Graph(variable, false, List.of(exact(root, cx, rung)), y, List.of()));
        }
        List<N> nums = new ArrayList<>();
        for (int k = 0; k <= degree; k++) {
            if (!(coefficient(k) instanceof Value.Num<N>(N x))) return Optional.empty(); // √ of a pair: not yet
            nums.add(x);
        }
        if (degree == 2) {
            Quadratic q = quadratic(nums.get(2), nums.get(1), nums.get(0), cx, rung);
            N fourA = l.mul(l.ofInteger(BigInteger.valueOf(4)), nums.get(2));
            Extremum turn = new Extremum(l.signum(nums.get(2)) > 0 ? Extremum.Kind.MIN : Extremum.Kind.MAX,
                    exact(new Value.Pair<>(l.neg(nums.get(1)), l.mul(l.ofInteger(BigInteger.TWO), nums.get(2))), cx, rung),
                    exact(new Value.Pair<>(l.neg(q.discriminant), fourA), cx, rung));
            return Optional.of(new Graph(variable, false, q.roots, y, List.of(turn)));
        }
        double[] d = new double[degree + 1];
        for (int k = 0; k <= degree; k++) d[k] = l.approximate(nums.get(k));
        List<Coordinate> roots = realRoots(d).stream().map(r -> numeric(r)).toList();
        List<Coordinate> turnsAt;
        if (degree == 3) {
            // the derivative is a quadratic, and its simple roots are where the cubic turns
            N three = l.ofInteger(BigInteger.valueOf(3));
            turnsAt = quadratic(l.mul(three, nums.get(3)), l.mul(l.ofInteger(BigInteger.TWO), nums.get(2)), nums.get(1), cx, rung)
                    .simpleRoots();
        } else {
            turnsAt = realRoots(derivative(d)).stream().map(Polynomial::numeric).toList();
        }
        double[] second = derivative(derivative(d));
        List<Extremum> extrema = new ArrayList<>();
        for (Coordinate x : turnsAt) {
            double curve = horner(second, x.approx());
            if (curve == 0) continue;
            extrema.add(new Extremum(curve > 0 ? Extremum.Kind.MIN : Extremum.Kind.MAX, x, numeric(horner(d, x.approx()))));
        }
        return Optional.of(new Graph(variable, false, roots, y, extrema));
    }

    /**
     * A root: where it is, and its value as a number or pair where it has one exactly (not for a root written with
     * {@code √}, nor one found numerically). A double root of a quadratic is not {@code simple}.
     */
    private final class Root {
        final Coordinate at;
        final Value<N> value;
        final boolean simple;

        Root(Coordinate at, Value<N> value, boolean simple) {
            this.at = at;
            this.value = value;
            this.simple = simple;
        }
    }

    /** A quadratic's discriminant and real roots, in order along the axis. */
    private final class Quadratic {
        final N discriminant;
        final List<Root> found;
        final List<Coordinate> roots;
        final boolean simple;

        Quadratic(N discriminant, List<Root> found, boolean simple) {
            this.discriminant = discriminant;
            this.found = found;
            this.roots = found.stream().map(r -> r.at).toList();
            this.simple = simple;
        }

        List<Coordinate> simpleRoots() {
            return simple ? roots : List.of();
        }
    }

    private Quadratic quadratic(N a, N b, N c, Context<N> cx, Rung rung) {
        N two = l.ofInteger(BigInteger.TWO), four = l.ofInteger(BigInteger.valueOf(4));
        N discriminant = l.sub(l.mul(b, b), l.mul(l.mul(four, a), c));
        N negB = l.neg(b), twoA = l.mul(two, a);
        List<Root> roots = new ArrayList<>();
        int sign = l.signum(discriminant);
        if (sign == 0) roots.add(exactRoot(new Value.Pair<>(negB, twoA), cx, rung, false));
        if (sign > 0) {
            Optional<N> s = l.sqrtExact(discriminant);
            if (s.isPresent()) {
                roots.add(exactRoot(new Value.Pair<>(l.sub(negB, s.get()), twoA), cx, rung, true));
                roots.add(exactRoot(new Value.Pair<>(l.add(negB, s.get()), twoA), cx, rung, true));
            } else {
                Expr root = new Expr.Call("√", List.of(cx.written(discriminant)));
                double r = Math.sqrt(l.approximate(discriminant)), nb = l.approximate(negB), ta = l.approximate(twoA);
                roots.add(new Root(new Coordinate(Optional.of(new Expr.Div(new Expr.Sub(cx.written(negB), root), cx.written(twoA))),
                        (nb - r) / ta, rung), null, true));
                roots.add(new Root(new Coordinate(Optional.of(new Expr.Div(new Expr.Add(cx.written(negB), root), cx.written(twoA))),
                        (nb + r) / ta, rung), null, true));
            }
        }
        roots.sort(Comparator.comparingDouble(r -> r.at.approx()));
        return new Quadratic(discriminant, roots, sign > 0);
    }

    private Root exactRoot(Value<N> v, Context<N> cx, Rung rung, boolean simple) {
        return new Root(exact(v, cx, rung), v, simple);
    }

    /**
     * The real roots, in order: a line's and a quadratic's exactly, above that numerically. Null where they are not
     * found yet: a quadratic or above with a pair for a coefficient. None for the zero polynomial.
     */
    private List<Root> roots(Context<N> cx, Rung rung) {
        int degree = degree();
        if (degree <= 0) return List.of();
        if (degree == 1)
            return List.of(exactRoot(div(neg(coefficient(0), l), coefficient(1), l), cx, rung, true));
        List<N> nums = new ArrayList<>();
        for (int k = 0; k <= degree; k++) {
            if (!(coefficient(k) instanceof Value.Num<N>(N x))) return null;
            nums.add(x);
        }
        if (degree == 2) return quadratic(nums.get(2), nums.get(1), nums.get(0), cx, rung).found;
        return realRoots(doubles()).stream().map(r -> new Root(numeric(r), null, true)).toList();
    }

    private double[] doubles() {
        double[] d = new double[Math.max(degree(), 0) + 1];
        terms.forEach((k, c) -> d[k] = approximate(c));
        return d;
    }

    private double approximate(Value<N> v) {
        return switch (v) {
            case Value.Num<N>(N x) -> l.approximate(x);
            case Value.Pair<N>(N p, N q) -> l.approximate(p) / l.approximate(q);
            case Value.Log<N> x -> Double.NaN;
            case Value.ZeroLog<N> x0 -> Double.NaN;
            case Value.ZeroOrder<N> z -> Double.NaN;
            case Value.ZeroSum<N> zs -> Double.NaN;
        };
    }

    // ---- a quotient of polynomials ----

    private static <N> Value<N> div(Value<N> a, Value<N> b, Level<N> l) {
        return Ratios.divide(Ratios.pair(a, l), Ratios.pair(b, l), l);
    }

    /** The value at {@code x}, in the operations' arithmetic: the sum of each coefficient times {@code x} to its power. */
    private Value<N> at(Value<N> x) {
        Value<N> sum = null;
        for (Map.Entry<Integer, Value<N>> t : terms.entrySet()) {
            Value<N> term = t.getValue();
            for (int k = 0; k < t.getKey(); k++) term = mul(term, x, l);
            sum = sum == null ? term : add(sum, term, l);
        }
        return sum == null ? new Value.Num<>(l.zero()) : sum;
    }

    private Polynomial<N> derivative() {
        Map<Integer, Value<N>> out = new TreeMap<>();
        terms.forEach((k, c) -> {
            if (k > 0) out.put(k - 1, mul(new Value.Num<>(l.ofInteger(BigInteger.valueOf(k))), c, l));
        });
        return new Polynomial<>(l, out);
    }

    /** What is left of this divided by {@code by}, the long way, in pair arithmetic. */
    private Polynomial<N> remainder(Polynomial<N> by) {
        Polynomial<N> r = this;
        while (r.degree() >= by.degree() && r.degree() >= 0) {
            int top = r.degree(), shift = top - by.degree();
            Value<N> f = div(r.coefficient(top), by.coefficient(by.degree()), l);
            Map<Integer, Value<N>> scaled = new TreeMap<>();
            by.terms.forEach((k, c) -> scaled.put(k + shift, mul(f, c, l)));
            TreeMap<Integer, Value<N>> next = new TreeMap<>(r.minus(new Polynomial<>(l, scaled)).terms);
            next.remove(top); // cancelled exactly; dropped even if its pair is not written 0/q
            r = new Polynomial<>(l, next);
        }
        return r;
    }

    private boolean anyOverZero() {
        for (Value<N> c : terms.values())
            if (c instanceof Value.Pair<N>(N p, N q) && l.signum(q) == 0) return true;
        return false;
    }

    /** The quotient {@code top/bottom} written collected. */
    public static <N> Expr written(Polynomial<N> top, Polynomial<N> bottom, String variable, Context<N> cx) {
        return new Expr.Div(top.written(variable, cx), bottom.written(variable, cx));
    }

    /**
     * The graph of {@code top/bottom}, the pair the expression {@code written} collects to; empty where the engine
     * cannot find its features yet: a bottom of degree 3 or more, or 0, or a coefficient over 0.
     */
    public static <N> Optional<Graph> graph(Polynomial<N> top, Polynomial<N> bottom, String variable, Expr written,
                                            Context<N> cx) {
        Level<N> l = top.l;
        Rung rung = l.rounded() ? Rung.UP_TO_ERROR : Rung.EXACT;
        if (top.anyOverZero() || bottom.anyOverZero() || bottom.degree() < 0 || bottom.degree() >= 3) return Optional.empty();
        List<Polynomial<N>.Root> bottomRoots = bottom.roots(cx, rung), topRoots = top.roots(cx, rung);
        if (bottomRoots == null || topRoots == null) return Optional.empty();

        List<Coordinate> blowUps = new ArrayList<>();
        List<Graph.Hole> holes = new ArrayList<>();
        for (Polynomial<N>.Root r : bottomRoots) {
            if (r.value != null) {
                if (!zero(top.at(r.value), l)) {
                    blowUps.add(r.at);
                    continue;
                }
                // the first derivatives of top and bottom, at r, that are not both 0
                Polynomial<N> p = top, q = bottom;
                Coordinate passes = null;
                for (int k = 0; k <= top.degree() + bottom.degree() + 1 && passes == null; k++) {
                    p = p.derivative();
                    q = q.derivative();
                    Value<N> a = p.at(r.value), b = q.at(r.value);
                    if (!zero(a, l) || !zero(b, l)) passes = top.exact(div(a, b, l), cx, rung);
                }
                holes.add(new Graph.Hole(r.at, passes));
            } else if (top.remainder(bottom).degree() < 0) {
                // a root written with √: the bottom is a quadratic, so the top is 0 at both its roots or at neither
                double x = r.at.approx();
                holes.add(new Graph.Hole(r.at, numeric(horner(top.derivative().doubles(), x) / horner(bottom.derivative().doubles(), x))));
            } else {
                blowUps.add(r.at);
            }
        }

        List<Coordinate> xIntercepts = new ArrayList<>();
        for (Polynomial<N>.Root r : topRoots)
            if (!(r.value != null ? zero(bottom.at(r.value), l) : near(r.at.approx(), bottomRoots))) xIntercepts.add(r.at);

        Optional<Coordinate> y = Optional.ofNullable(evaluated(written, variable, new Value.Num<>(l.zero()), cx, rung));

        List<Expr> asymptotes = new ArrayList<>();
        int m = top.degree(), n = bottom.degree();
        if (m < n) asymptotes.add(cx.written(new Value.Num<>(l.zero())));
        else if (m == n) asymptotes.add(cx.written(div(top.coefficient(m), bottom.coefficient(n), l)));
        else if (m == n + 1) {
            Value<N> slope = div(top.coefficient(m), bottom.coefficient(n), l);
            Value<N> at0 = div(sub(top.coefficient(m - 1), mul(slope, bottom.coefficient(n - 1), l), l), bottom.coefficient(n), l);
            asymptotes.add(new Polynomial<>(l, Map.of(1, slope, 0, at0)).written(variable, cx));
        }

        Polynomial<N> slope = top.derivative().times(bottom).minus(top.times(bottom.derivative()));
        List<Polynomial<N>.Root> turns = slope.roots(cx, rung);
        if (turns == null) turns = realRoots(slope.doubles()).stream().map(r -> slope.new Root(numeric(r), null, true)).toList();
        double[] curve = slope.derivative().doubles();
        List<Extremum> extrema = new ArrayList<>();
        for (Polynomial<N>.Root r : turns) {
            if (!r.simple || near(r.at.approx(), bottomRoots)) continue;
            double s = horner(curve, r.at.approx());
            if (s == 0) continue;
            Coordinate at = r.value == null ? null : evaluated(written, variable, r.value, cx, rung);
            if (at == null) at = numeric(horner(top.doubles(), r.at.approx()) / horner(bottom.doubles(), r.at.approx()));
            extrema.add(new Extremum(s > 0 ? Extremum.Kind.MIN : Extremum.Kind.MAX, r.at, at));
        }
        return Optional.of(new Graph(variable, top.degree() < 0, xIntercepts, y, extrema, asymptotes, blowUps, holes));
    }

    private static <N> boolean near(double x, List<Polynomial<N>.Root> roots) {
        for (Polynomial<N>.Root r : roots)
            if (Math.abs(r.at.approx() - x) <= 1e-9 * Math.max(1, Math.abs(x))) return true;
        return false;
    }

    /** The expression as written, its variable bound to {@code x}, evaluated; null where that is refused. */
    private static <N> Coordinate evaluated(Expr written, String variable, Value<N> x, Context<N> cx, Rung rung) {
        Expr bound = sibarum.cott.notation.Substitution.bind(written, Map.of(variable, cx.written(x)));
        try {
            Optional<Value<N>> v = new Evaluator<>(new Context<>(cx.numberType(), cx.level(), bound)).eval(bound);
            if (v.isEmpty()) return null;
            Value<N> value = v.get();
            double approx = switch (value) {
                case Value.Num<N>(N a) -> cx.level().approximate(a);
                case Value.Pair<N>(N p, N q) -> cx.level().approximate(p) / cx.level().approximate(q);
                case Value.Log<N> log -> Double.NaN;
                case Value.ZeroLog<N> log0 -> Double.NaN;
                case Value.ZeroOrder<N> z -> Double.NaN;
                case Value.ZeroSum<N> zs -> Double.NaN;
            };
            return new Coordinate(Optional.of(cx.written(value)), approx, rung);
        } catch (Refusal | sibarum.cott.number.LimitExceeded refused) {
            return null;
        }
    }

    private Coordinate exact(Value<N> v, Context<N> cx, Rung rung) {
        double approx = switch (v) {
            case Value.Num<N>(N x) -> l.approximate(x);
            case Value.Pair<N>(N p, N q) -> l.approximate(p) / l.approximate(q);
            case Value.Log<N> x -> Double.NaN;
            case Value.ZeroLog<N> x0 -> Double.NaN;
            case Value.ZeroOrder<N> z -> Double.NaN;
            case Value.ZeroSum<N> zs -> Double.NaN;
        };
        return new Coordinate(Optional.of(cx.written(v)), approx, rung);
    }

    private static Coordinate numeric(double x) {
        return new Coordinate(Optional.empty(), x, Rung.UP_TO_ERROR);
    }

    // ---- numerically, in doubles: d[k] is the coefficient of x^k ----

    private static double horner(double[] d, double x) {
        double y = 0;
        for (int k = d.length - 1; k >= 0; k--) y = y * x + d[k];
        return y;
    }

    private static double[] derivative(double[] d) {
        if (d.length <= 1) return new double[]{0};
        double[] out = new double[d.length - 1];
        for (int k = 1; k < d.length; k++) out[k - 1] = k * d[k];
        return out;
    }

    /**
     * The real roots, in order: between each two turning points (the roots of the derivative, found the same way) and
     * out to a bound past which there is none, each sign change bisected down to neighbouring doubles.
     */
    private static List<Double> realRoots(double[] d) {
        int n = d.length - 1;
        while (n > 0 && d[n] == 0) n--;
        if (n <= 0) return List.of();
        if (n == 1) return List.of(-d[0] / d[1]);
        if (n == 2) {
            double disc = d[1] * d[1] - 4 * d[2] * d[0];
            if (disc < 0) return List.of();
            if (disc == 0) return List.of(-d[1] / (2 * d[2]));
            double r = Math.sqrt(disc), a = (-d[1] - r) / (2 * d[2]), b = (-d[1] + r) / (2 * d[2]);
            return a < b ? List.of(a, b) : List.of(b, a);
        }
        double[] p = java.util.Arrays.copyOf(d, n + 1);
        double bound = 1;
        for (int k = 0; k < n; k++) bound = Math.max(bound, 1 + Math.abs(p[k] / p[n]));
        List<Double> points = new ArrayList<>();
        points.add(-bound);
        for (double c : realRoots(derivative(p))) if (c > -bound && c < bound) points.add(c);
        points.add(bound);
        List<Double> roots = new ArrayList<>();
        for (int i = 0; i + 1 < points.size(); i++) {
            double lo = points.get(i), hi = points.get(i + 1), flo = horner(p, lo), fhi = horner(p, hi);
            if (flo == 0) add(roots, lo);
            else if (fhi != 0 && Math.signum(flo) != Math.signum(fhi)) add(roots, bisect(p, lo, hi, flo, fhi));
        }
        if (horner(p, bound) == 0) add(roots, bound);
        return roots;
    }

    private static void add(List<Double> roots, double r) {
        if (roots.isEmpty() || roots.getLast() != r) roots.add(r);
    }

    private static double bisect(double[] p, double lo, double hi, double flo, double fhi) {
        while (true) {
            double mid = lo + (hi - lo) / 2;
            if (mid <= lo || mid >= hi) return Math.abs(flo) <= Math.abs(fhi) ? lo : hi;
            double fm = horner(p, mid);
            if (fm == 0) return mid;
            if (Math.signum(fm) == Math.signum(flo)) {
                lo = mid;
                flo = fm;
            } else {
                hi = mid;
                fhi = fm;
            }
        }
    }
}
