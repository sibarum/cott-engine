package sibarum.cott.algebra;

import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Printer;
import sibarum.cott.projection.Rational;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * An expression with free names in it, rewritten simpler as written: the first stage of the symbolic simplifier
 * Traction-Simplifier.md describes. {@link Simplifier} reads a value; this reads a tree that may never become one,
 * {@code sin(t)^2 + 1}, and gives back a tree.
 *
 * <p><b>What it does.</b>
 * <ul>
 *   <li>Folds the parts made only of nonzero whole numbers, {@code -}, {@code +}, {@code ·}, {@code /} and whole
 *       powers, by exact rational arithmetic: {@code 1/2 + 1/3} is {@code 5/6}.</li>
 *   <li>Drops a factor of {@code 1} and an exponent of {@code 1}: {@code 1·x} and {@code x^1} are {@code x}.</li>
 *   <li>Combines like terms: {@code x + x} is {@code 2x}, {@code 2x + 3x} is {@code 5x}.</li>
 *   <li>The product rule, {@code x^y·x^z = x^(y+z)}, and the quotient rule, {@code x^y/x^z = x^(y−z)}.</li>
 * </ul>
 *
 * <p><b>What it leaves as written, and why.</b> A written {@code 0} is an order, {@code Z(1, 1)}, not nothing, so
 * {@code x + 0} and {@code x·0} are left alone, and a part that would fold to zero ({@code 2 − 2}, {@code x^2/x^2}) is
 * left as written rather than written as a {@code 0} that reads back as something else. Like terms that cancel follow
 * the {@link Cancellation}: residual leaves {@code 0·x}, absorb drops the term. {@code x^0}, the power rule
 * {@code (x^y)^z}, the log rules and base-0 involution are not applied. Nothing is multiplied out. {@code ω}, the
 * named values, constructors, decimals and calls are atoms, whose insides are rewritten in turn.
 *
 * <p>Where it is unsure, it gives back what it was given: a rewrite never changes what an expression means.
 */
public final class Rewriter {

    /** How many passes at most; each pass only shrinks, so a few suffice. */
    private static final int PASSES = 8;
    /** The largest whole power that is folded. */
    private static final int MAX_POWER = 64;

    private final Cancellation cancellation;

    private Rewriter(Cancellation cancellation) {
        this.cancellation = cancellation;
    }

    /** {@code e} rewritten simpler, like terms that cancel following {@code cancellation}. */
    public static Expr rewrite(Expr e, Cancellation cancellation) {
        Rewriter r = new Rewriter(cancellation);
        Expr at = e;
        for (int i = 0; i < PASSES; i++) {
            Expr next = r.pass(at);
            if (Printer.print(next).equals(Printer.print(at))) {
                return next;
            }
            at = next;
        }
        return at;
    }

    private Expr pass(Expr e) {
        return switch (e) {
            case Expr.Num n -> n;
            case Expr.Decimal d -> d;
            case Expr.Omega o -> o;
            case Expr.Named n -> n;
            case Expr.Var v -> v;
            case Expr.Construct c -> new Expr.Construct(c.algebra(), pass(c.p()), pass(c.q()));
            case Expr.Call c -> new Expr.Call(c.name(), c.args().stream().map(this::pass).toList());
            case Expr.Add a -> sum(e);
            case Expr.Sub s -> sum(e);
            case Expr.Neg n -> product(e).orElseGet(() -> new Expr.Neg(pass(n.operand())));
            case Expr.Mul m -> product(e).orElseGet(() -> new Expr.Mul(pass(m.left()), pass(m.right()), m.implicit()));
            case Expr.Div d -> product(e).orElseGet(() -> new Expr.Div(pass(d.left()), pass(d.right())));
            case Expr.Pow p -> product(e).orElseGet(() -> power(pass(p.base()), pass(p.exponent())));
        };
    }

    /** A power with its exponent of {@code 1} dropped. */
    private static Expr power(Expr base, Expr exponent) {
        return isOne(exponent) ? base : new Expr.Pow(base, exponent);
    }

    // ---- sums ----

    /** A term of a sum: its sign and what it is. */
    private record Signed(boolean negative, Expr term) {
    }

    /**
     * A sum with its like terms combined: each term a coefficient times the same factors. Constant terms add up; if
     * they cancel, the sum is left as written, since what plain numbers leave is not a written {@code 0}.
     */
    private Expr sum(Expr e) {
        List<Signed> terms = new ArrayList<>();
        flatten(e, false, terms);
        Map<String, Term> groups = new LinkedHashMap<>();
        for (Signed s : terms) {
            Term t = Term.of(pass(s.term()), this);
            if (s.negative()) {
                t = t.negated();
            }
            groups.merge(t.key(), t, Term::plus);
        }
        List<Expr> out = new ArrayList<>();
        List<Boolean> negative = new ArrayList<>();
        for (Term t : groups.values()) {
            if (t.coefficient().num().signum() == 0) {
                if (t.isConstant()) {
                    return rebuilt(terms);
                }
                if (cancellation == Cancellation.ABSORB) {
                    continue;
                }
                out.add(new Expr.Mul(Expr.Num.of(0), t.factors(), false));   // residual: x − x = 0·x
                negative.add(false);
                continue;
            }
            negative.add(t.coefficient().num().signum() < 0);
            out.add(t.withCoefficient(abs(t.coefficient())).written());
        }
        if (out.isEmpty()) {
            return Expr.Num.of(0);   // absorbed: 0·b = 0
        }
        Expr acc = negative.getFirst() ? new Expr.Neg(out.getFirst()) : out.getFirst();
        for (int i = 1; i < out.size(); i++) {
            acc = negative.get(i) ? new Expr.Sub(acc, out.get(i)) : new Expr.Add(acc, out.get(i));
        }
        return acc;
    }

    /** The terms of a sum put back as they were, each rewritten on its own. */
    private Expr rebuilt(List<Signed> terms) {
        Expr acc = null;
        for (Signed s : terms) {
            Expr t = pass(s.term());
            acc = acc == null ? (s.negative() ? new Expr.Neg(t) : t)
                    : s.negative() ? new Expr.Sub(acc, t) : new Expr.Add(acc, t);
        }
        return acc;
    }

    private static void flatten(Expr e, boolean negative, List<Signed> out) {
        switch (e) {
            case Expr.Add a -> {
                flatten(a.left(), negative, out);
                flatten(a.right(), negative, out);
            }
            case Expr.Sub s -> {
                flatten(s.left(), negative, out);
                flatten(s.right(), !negative, out);
            }
            case Expr.Neg n when n.operand() instanceof Expr.Add || n.operand() instanceof Expr.Sub ->
                    flatten(n.operand(), !negative, out);
            default -> out.add(new Signed(negative, e));
        }
    }

    // ---- products ----

    /** A factor: its base and its exponent, {@code 1} when it was written bare. */
    private record Factor(Expr base, Expr exponent) {
        String key() {
            return Printer.print(base);
        }

        Expr written() {
            return power(base, exponent);
        }
    }

    /**
     * A term: a rational coefficient, the factors over the line and the factors under it, with no two of the same base
     * on one side and none on both.
     */
    private record Term(Rational coefficient, List<Factor> over, List<Factor> under) {

        static Term of(Expr e, Rewriter r) {
            return r.collect(e).orElseGet(() -> new Term(Rational.of(1, 1), List.of(new Factor(e, Expr.Num.of(1))),
                    List.of()));
        }

        /** What like terms share: the same factors, in any order. */
        String key() {
            return over.stream().map(f -> f.key() + "^" + Printer.print(f.exponent())).sorted().toList() + "/"
                    + under.stream().map(f -> f.key() + "^" + Printer.print(f.exponent())).sorted().toList();
        }

        boolean isConstant() {
            return over.isEmpty() && under.isEmpty();
        }

        Term negated() {
            return withCoefficient(coefficient.neg());
        }

        Term withCoefficient(Rational c) {
            return new Term(c, over, under);
        }

        Term plus(Term t) {
            return withCoefficient(coefficient.plus(t.coefficient));
        }

        /** The factors alone, as a product: {@code 1} for none. */
        Expr factors() {
            Expr top = product(BigInteger.ONE, over);
            Expr bottom = product(BigInteger.ONE, under);
            Expr f = top == null ? Expr.Num.of(1) : top;
            return bottom == null ? f : new Expr.Div(f, bottom);
        }

        /** The term written out: its coefficient by its factors, its denominator under both, its sign in front. */
        Expr written() {
            Expr top = product(coefficient.num().abs(), over);
            top = top == null ? Expr.Num.of(1) : top;
            Expr bottom = product(coefficient.den(), under);
            Expr t = bottom == null ? top : new Expr.Div(top, bottom);
            return coefficient.num().signum() < 0 ? new Expr.Neg(t) : t;
        }

        /**
         * {@code n} by the factors, the number written against the first ({@code 2x·y}); the number alone for no
         * factors, and nothing for {@code 1} by none, where the caller wants nothing.
         */
        private static Expr product(BigInteger n, List<Factor> fs) {
            boolean one = n.equals(BigInteger.ONE);
            if (fs.isEmpty()) {
                return one ? null : new Expr.Num(n);
            }
            Expr acc = one ? fs.getFirst().written() : new Expr.Mul(new Expr.Num(n), fs.getFirst().written(), true);
            for (int i = 1; i < fs.size(); i++) {
                acc = new Expr.Mul(acc, fs.get(i).written(), false);
            }
            return acc;
        }
    }

    /** A product as a term, or empty where it is a single atom with nothing to rewrite, or where a rule would zero. */
    private Optional<Expr> product(Expr e) {
        Optional<Term> t = collect(e);
        if (t.isEmpty()) {
            return Optional.empty();
        }
        Term term = t.get();
        if (term.coefficient().num().signum() == 0) {
            return Optional.empty();
        }
        return Optional.of(term.written());
    }

    /** {@code e}'s factors, gathered by base; empty where a rule would leave an exponent of zero. */
    private Optional<Term> collect(Expr e) {
        Rational[] coefficient = {Rational.of(1, 1)};
        List<Factor> over = new ArrayList<>();
        List<Factor> under = new ArrayList<>();
        gather(e, false, coefficient, over, under);
        Optional<List<Factor>> top = merged(over);
        Optional<List<Factor>> bottom = merged(under);
        if (top.isEmpty() || bottom.isEmpty()) {
            return Optional.empty();
        }
        List<Factor> up = new ArrayList<>(top.get());
        List<Factor> down = new ArrayList<>();
        for (Factor f : bottom.get()) {
            int at = indexOf(up, f.key());
            if (at < 0) {
                down.add(f);
                continue;
            }
            Expr exponent = difference(up.get(at).exponent(), f.exponent());   // the quotient rule
            if (exponent == null) {
                return Optional.empty();
            }
            up.set(at, new Factor(f.base(), exponent));
        }
        return Optional.of(new Term(coefficient[0], up, down));
    }

    private void gather(Expr e, boolean under, Rational[] coefficient, List<Factor> over, List<Factor> below) {
        Optional<Rational> n = number(e);
        if (n.isPresent()) {
            coefficient[0] = coefficient[0].times(under ? n.get().inverse() : n.get());
            return;
        }
        switch (e) {
            case Expr.Mul m -> {
                gather(m.left(), under, coefficient, over, below);
                gather(m.right(), under, coefficient, over, below);
            }
            case Expr.Div d -> {
                gather(d.left(), under, coefficient, over, below);
                gather(d.right(), !under, coefficient, over, below);
            }
            case Expr.Neg g -> {
                coefficient[0] = coefficient[0].neg();
                gather(g.operand(), under, coefficient, over, below);
            }
            case Expr.Pow p -> (under ? below : over).add(new Factor(pass(p.base()), pass(p.exponent())));
            default -> (under ? below : over).add(new Factor(pass(e), Expr.Num.of(1)));
        }
    }

    /** Factors of the same base made one, their exponents added (the product rule); empty where they add to zero. */
    private Optional<List<Factor>> merged(List<Factor> factors) {
        List<Factor> out = new ArrayList<>();
        for (Factor f : factors) {
            int at = indexOf(out, f.key());
            if (at < 0) {
                out.add(f);
                continue;
            }
            Expr exponent = total(out.get(at).exponent(), f.exponent());
            if (exponent == null) {
                return Optional.empty();
            }
            out.set(at, new Factor(f.base(), exponent));
        }
        return Optional.of(out);
    }

    /** {@code a + b} rewritten, or null where it is the number zero. */
    private Expr total(Expr a, Expr b) {
        Optional<Rational> x = number(a);
        Optional<Rational> y = number(b);
        if (x.isPresent() && y.isPresent()) {
            Rational s = x.get().plus(y.get());
            return s.num().signum() == 0 ? null : written(s);
        }
        return pass(new Expr.Add(a, b));
    }

    /** {@code a − b} rewritten, or null where it is the number zero. */
    private Expr difference(Expr a, Expr b) {
        Optional<Rational> x = number(a);
        Optional<Rational> y = number(b);
        if (x.isPresent() && y.isPresent()) {
            Rational s = x.get().plus(y.get().neg());
            return s.num().signum() == 0 ? null : written(s);
        }
        if (Printer.print(a).equals(Printer.print(b))) {
            return null;
        }
        return pass(new Expr.Sub(a, b));
    }

    private static int indexOf(List<Factor> factors, String key) {
        for (int i = 0; i < factors.size(); i++) {
            if (factors.get(i).key().equals(key)) {
                return i;
            }
        }
        return -1;
    }

    // ---- numbers ----

    /**
     * {@code e}'s value, where it is made only of nonzero whole numbers and {@code -}, {@code +}, {@code ·}, {@code /}
     * and whole powers, and is not zero anywhere along the way. A written {@code 0} is an order, not a number here.
     */
    static Optional<Rational> number(Expr e) {
        try {
            return Optional.ofNullable(value(e));
        } catch (ArithmeticException tooBig) {
            return Optional.empty();
        }
    }

    private static Rational value(Expr e) {
        Rational r = switch (e) {
            case Expr.Num n -> n.value().signum() == 0 ? null : new Rational(n.value(), BigInteger.ONE);
            case Expr.Neg n -> map(value(n.operand()), Rational::neg);
            case Expr.Add a -> both(value(a.left()), value(a.right()), Rational::plus);
            case Expr.Sub s -> both(value(s.left()), value(s.right()), (x, y) -> x.plus(y.neg()));
            case Expr.Mul m -> both(value(m.left()), value(m.right()), Rational::times);
            case Expr.Div d -> both(value(d.left()), value(d.right()), (x, y) -> x.times(y.inverse()));
            case Expr.Pow p -> raised(value(p.base()), value(p.exponent()));
            default -> null;
        };
        return r == null || r.num().signum() == 0 ? null : r;
    }

    private static Rational map(Rational r, java.util.function.UnaryOperator<Rational> f) {
        return r == null ? null : f.apply(r);
    }

    private static Rational both(Rational x, Rational y, java.util.function.BinaryOperator<Rational> f) {
        return x == null || y == null ? null : f.apply(x, y);
    }

    private static Rational raised(Rational base, Rational exponent) {
        if (base == null || exponent == null || !exponent.den().equals(BigInteger.ONE)
                || exponent.num().abs().compareTo(BigInteger.valueOf(MAX_POWER)) > 0) {
            return null;
        }
        int k = exponent.num().intValueExact();
        Rational b = k < 0 ? base.inverse() : base;
        return new Rational(b.num().pow(Math.abs(k)), b.den().pow(Math.abs(k)));
    }

    private static Rational abs(Rational r) {
        return r.num().signum() < 0 ? r.neg() : r;
    }

    /** A nonzero rational as written: a whole number, or a quotient of two, with its sign in front. */
    private static Expr written(Rational r) {
        Expr magnitude = r.den().equals(BigInteger.ONE) ? new Expr.Num(r.num().abs())
                : new Expr.Div(new Expr.Num(r.num().abs()), new Expr.Num(r.den()));
        return r.num().signum() < 0 ? new Expr.Neg(magnitude) : magnitude;
    }

    private static boolean isOne(Expr e) {
        return e instanceof Expr.Num n && n.value().equals(BigInteger.ONE);
    }
}
