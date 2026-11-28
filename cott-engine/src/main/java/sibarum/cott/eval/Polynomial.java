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
    public static <N> Optional<Polynomial<N>> of(Expr e, String variable, Level<N> l) {
        return Optional.ofNullable(collect(e, variable, l));
    }

    private static <N> Polynomial<N> collect(Expr e, String v, Level<N> l) {
        return switch (e) {
            case Expr.Num n -> constant(new Value.Num<>(l.ofInteger(n.value())), l);
            case Expr.Decimal d -> l.ofDecimal(d.value()).map(x -> constant(new Value.Num<>(x), l)).orElse(null);
            case Expr.Omega o -> constant(new Value.Pair<>(l.one(), l.zero()), l);
            case Expr.Var x -> x.name().equals(v) ? new Polynomial<>(l, Map.of(1, new Value.Num<>(l.one()))) : null;
            case Expr.Neg n -> {
                Polynomial<N> p = collect(n.operand(), v, l);
                yield p == null ? null : p.map(c -> neg(c, l));
            }
            case Expr.Add a -> both(a.left(), a.right(), v, l, Polynomial::plus);
            case Expr.Sub s -> both(s.left(), s.right(), v, l, Polynomial::minus);
            case Expr.Mul m -> both(m.left(), m.right(), v, l, Polynomial::times);
            case Expr.Div d -> {
                Polynomial<N> p = collect(d.left(), v, l), q = collect(d.right(), v, l);
                if (p == null || q == null || q.degree() > 0) yield null;
                Value<N> by = q.coefficient(0);
                yield p.map(c -> Ratios.divide(Ratios.pair(c, l), Ratios.pair(by, l), l));
            }
            case Expr.Pow p -> {
                Polynomial<N> base = collect(p.base(), v, l), exponent = collect(p.exponent(), v, l);
                if (base == null || exponent == null || exponent.degree() > 0) yield null;
                BigInteger n = whole(exponent.coefficient(0), l);
                if (n.compareTo(BigInteger.valueOf(MAX_DEGREE)) > 0 || base.degree() * n.longValue() > MAX_DEGREE) yield null;
                Polynomial<N> out = constant(new Value.Num<>(l.one()), l);
                for (int k = 0; k < n.intValue(); k++) out = out.times(base);
                yield out;
            }
            case Expr.Named x -> null;
            case Expr.Call c -> null;
        };
    }

    private interface Combine<N> {
        Polynomial<N> apply(Polynomial<N> a, Polynomial<N> b);
    }

    private static <N> Polynomial<N> both(Expr a, Expr b, String v, Level<N> l, Combine<N> op) {
        Polynomial<N> p = collect(a, v, l), q = collect(b, v, l);
        return p == null || q == null ? null : op.apply(p, q);
    }

    /** An exponent's value as a whole number, not negative, or refused as {@code ^} refuses it. */
    private static <N> BigInteger whole(Value<N> e, Level<N> l) {
        if (!(e instanceof Value.Num<N>(N n))) throw Refusal.notYet("an exponent that is a pair");
        BigDecimal exact = l.exact(n);
        if (exact.signum() < 0) throw Refusal.notYet("a negative exponent");
        try {
            return exact.toBigIntegerExact();
        } catch (ArithmeticException notWhole) {
            throw Refusal.notYet("an exponent that is not whole");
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
        };
    }

    /** A number that is zero, or a pair {@code 0/q} with {@code q} not zero; {@code 0/0} is kept. */
    private static <N> boolean zero(Value<N> c, Level<N> l) {
        return switch (c) {
            case Value.Num<N>(N x) -> l.signum(x) == 0;
            case Value.Pair<N>(N p, N q) -> l.signum(p) == 0 && l.signum(q) != 0;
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

    /** A quadratic's discriminant and real roots, in order along the axis. */
    private final class Quadratic {
        final N discriminant;
        final List<Coordinate> roots;
        final boolean simple;

        Quadratic(N discriminant, List<Coordinate> roots, boolean simple) {
            this.discriminant = discriminant;
            this.roots = roots;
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
        List<Coordinate> roots = new ArrayList<>();
        int sign = l.signum(discriminant);
        if (sign == 0) roots.add(exact(new Value.Pair<>(negB, twoA), cx, rung));
        if (sign > 0) {
            Optional<N> s = l.sqrtExact(discriminant);
            if (s.isPresent()) {
                roots.add(exact(new Value.Pair<>(l.sub(negB, s.get()), twoA), cx, rung));
                roots.add(exact(new Value.Pair<>(l.add(negB, s.get()), twoA), cx, rung));
            } else {
                Expr root = new Expr.Call("√", List.of(cx.written(discriminant)));
                double r = Math.sqrt(l.approximate(discriminant)), nb = l.approximate(negB), ta = l.approximate(twoA);
                roots.add(new Coordinate(Optional.of(new Expr.Div(new Expr.Sub(cx.written(negB), root), cx.written(twoA))),
                        (nb - r) / ta, rung));
                roots.add(new Coordinate(Optional.of(new Expr.Div(new Expr.Add(cx.written(negB), root), cx.written(twoA))),
                        (nb + r) / ta, rung));
            }
        }
        roots.sort(Comparator.comparingDouble(Coordinate::approx));
        return new Quadratic(discriminant, roots, sign > 0);
    }

    private Coordinate exact(Value<N> v, Context<N> cx, Rung rung) {
        double approx = switch (v) {
            case Value.Num<N>(N x) -> l.approximate(x);
            case Value.Pair<N>(N p, N q) -> l.approximate(p) / l.approximate(q);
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
