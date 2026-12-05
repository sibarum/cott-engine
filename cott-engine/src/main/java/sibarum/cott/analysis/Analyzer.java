package sibarum.cott.analysis;

import sibarum.cott.eval.Context;
import sibarum.cott.eval.Definitions;
import sibarum.cott.eval.Evaluator;
import sibarum.cott.eval.Polynomial;
import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Printer;
import sibarum.cott.notation.Substitution;
import sibarum.cott.number.GaussianLevel;
import sibarum.cott.number.Level;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Evaluates an expression over one number type and says everything about it. */
public final class Analyzer {

    private Analyzer() {}

    public static <N> Analysis analyze(Expr input, NumberType type, Level<N> level) {
        return analyze(input, type, level, Definitions.NONE);
    }

    /**
     * The first form is the expression as the operations left it: every value written in place of what reached it, so
     * a bare number is as typed ({@code 0.50}), {@code 1 + 2} is {@code 3}, and {@code 2/4} is {@code 2/4}. With a free
     * variable there is no value; the parts without one are worked out, and with exactly one free variable the
     * expression's polynomial, where it is one, is a second form and gives the graph.
     */
    public static <N> Analysis analyze(Expr input, NumberType type, Level<N> level, Definitions definitions) {
        // a line with i in it, or in what it uses, is evaluated over the complex pairs: every number in it is C(0, n)
        if (!(level instanceof GaussianLevel<?>) && mentionsI(input, definitions, new HashSet<>()))
            return analyze(input, type, new GaussianLevel<>(level), definitions);
        Context<N> cx = new Context<>(type, level, input, definitions);
        Optional<Value<N>> value = new Evaluator<>(cx).eval(input);
        List<Form> forms = new ArrayList<>(List.of(new Form("as written", cx.current(), Rung.EXACT)));
        // what the line's operation forgot, kept beside its answer
        cx.besides().forEach(b -> forms.add(new Form(b.name(), b.math(), Rung.EXACT)));
        List<Projection> projections = new ArrayList<>();
        List<Approximation> approximations = new ArrayList<>();
        Optional<Graph> graph = Optional.empty();
        if (value.isPresent()) {
            switch (value.get()) {
                case Value.Num<N>(N n) -> approximations.add(new Approximation("decimal", level.write(n), level.approximate(n), level.imaginary(n), rung(level, cx)));
                case Value.Pair<N> pair -> {
                    name(pair, level, cx).filter(name -> !Printer.print(name).equals(Printer.print(cx.current())))
                            .ifPresent(name -> forms.add(new Form("named", name, Rung.EXACT)));
                    ray(pair, level).ifPresent(ray -> {
                        projections.add(new Projection("ray", cx.written(ray), Rung.QUOTIENT));
                        projections.add(new Projection("ratio", ratio(ray, cx, level), Rung.QUOTIENT));
                    });
                    if (!(level instanceof GaussianLevel<?>)) {
                        ZeroReadings.germ(pair, cx).ifPresent(g ->
                                projections.add(new Projection("germ", g, Rung.QUOTIENT)));
                        coefficient(pair, level).ifPresent(k ->
                                projections.add(new Projection("coefficient", cx.written(k), Rung.QUOTIENT)));
                        projections.add(new Projection("D", cx.written(level.sub(pair.q(), pair.p())), Rung.QUOTIENT));
                        projections.add(new Projection("offset", cx.written(pair.p()), Rung.QUOTIENT));
                    }
                    (level instanceof GaussianLevel<?> g ? complexDecimal(pair, g) : decimal(pair, level)).ifPresent(approximations::add);
                }
                case Value.Log<N>(Value.Coordinate scale, Value.Coordinate turn, boolean zeroRatio) -> {
                    forms.add(new Form("scale", LogReadings.written(scale), Rung.EXACT));
                    forms.add(new Form("turn", LogReadings.written(turn), Rung.EXACT));
                    LogReadings.ratio(scale).ifPresent(r ->
                            projections.add(new Projection("scale ratio", LogReadings.written(r), Rung.QUOTIENT)));
                    LogReadings.ratio(turn).ifPresent(r ->
                            projections.add(new Projection("turn ratio", LogReadings.written(r), Rung.QUOTIENT)));
                    if (zeroRatio)
                        projections.add(new Projection("direction", LogReadings.zeroRatioTurn(scale), Rung.QUOTIENT));
                    LogReadings.decimal(scale, level.digits()).ifPresent(d -> approximations.add(new Approximation(
                            "scale", d.digits(), d.value(), 0, d.exact() ? Rung.EXACT : Rung.UP_TO_ERROR)));
                    LogReadings.decimal(turn, level.digits()).ifPresent(d -> approximations.add(new Approximation(
                            "turn", d.digits(), d.value(), 0, d.exact() ? Rung.EXACT : Rung.UP_TO_ERROR)));
                }
                case Value.ZeroLog<N> e -> forms.add(new Form("E", ZeroReadings.e(e, cx), Rung.EXACT));
                case Value.ZeroSum<N> s -> {
                    ZeroReadings.standardPart(s, cx).ifPresent(st ->
                            projections.add(new Projection("standard part", st, Rung.QUOTIENT)));
                    ZeroReadings.products(s.terms(), cx).forEach(r ->
                            projections.add(new Projection(r.name(), r.math(), Rung.QUOTIENT)));
                }
                case Value.ZeroOrder<N> z -> {
                    forms.add(new Form("coefficient", cx.written(z.coefficient()), Rung.EXACT));
                    forms.add(new Form("order", ZeroReadings.order(z), Rung.EXACT));
                    ZeroReadings.ratio(z, cx).ifPresent(r -> projections.add(new Projection("ratio", r, Rung.QUOTIENT)));
                    ZeroReadings.direction(z, cx).ifPresent(r -> projections.add(new Projection("direction", r, Rung.QUOTIENT)));
                    ZeroReadings.point(z, cx).forEach(r ->
                            projections.add(new Projection(r.name(), r.math(), Rung.QUOTIENT)));
                    ZeroReadings.products(List.of(z), cx).forEach(r ->
                            projections.add(new Projection(r.name(), r.math(), Rung.QUOTIENT)));
                }
            }
        } else {
            Set<String> free = Substitution.free(cx.current());
            if (free.size() == 1 && !(level instanceof GaussianLevel<?>)) {
                String variable = free.iterator().next();
                Optional<Polynomial.Collected<N>> collected = Polynomial.of(cx.current(), variable, level);
                if (collected.isPresent()) {
                    Polynomial.Collected<N> c = collected.get();
                    Expr written = c.quotient() ? Polynomial.written(c.top(), c.bottom(), variable, cx) : c.top().written(variable, cx);
                    if (!Printer.print(written).equals(Printer.print(cx.current())))
                        forms.add(new Form(c.quotient() ? "rational" : "polynomial", written, Rung.EXACT));
                    graph = c.quotient() ? Polynomial.graph(c.top(), c.bottom(), variable, cx.current(), cx)
                            : c.top().graph(variable, cx);
                }
            } else if (free.isEmpty() && !(level instanceof GaussianLevel<?>)) {
                constant(cx.current(), level, cx).ifPresent(forms::add);
            }
        }
        // every rung waits for the end: a Decimal knows only now whether it rounded
        Rung rung = rung(level, cx);
        List<Form> ranked = forms.stream().map(f -> new Form(f.name(), f.math(), rung)).toList();
        return new Analysis(input, value.<Value<?>>map(v -> v), rung, ranked, projections, approximations, cx.steps(), graph);
    }

    /**
     * An expression whose only names are one named value, {@code pi} or {@code e}, collected in it as a polynomial is
     * in its variable: {@code pi + pi} is {@code 2π}. The value stays as written; this only simplifies around it. None
     * where the collected form would write {@code e^k}, which reads back as the rotation {@code e^t}.
     */
    private static <N> Optional<Form> constant(Expr written, Level<N> level, Context<N> cx) {
        Set<String> named = new HashSet<>();
        named(written, named);
        if (named.size() != 1) return Optional.empty();
        String c = named.iterator().next();
        return Polynomial.of(toVariable(written, c), c, level).flatMap(p -> {
            Expr collected = p.quotient() ? Polynomial.written(p.top(), p.bottom(), c, cx) : p.top().written(c, cx);
            Expr back = Substitution.bind(collected, Map.of(c, new Expr.Named(c)));
            if (c.equals("e") && Printer.print(back).contains("e^")) return Optional.empty();
            if (Printer.print(back).equals(Printer.print(written))) return Optional.empty();
            return Optional.of(new Form(p.quotient() ? "rational" : "polynomial", back, Rung.EXACT));
        });
    }

    /** The named values kept as written in {@code e}: {@code pi} and {@code e}. */
    private static void named(Expr e, Set<String> out) {
        switch (e) {
            case Expr.Named n when !n.name().equals("i") -> out.add(n.name());
            case Expr.Call c -> c.args().forEach(a -> named(a, out));
            case Expr.Neg n -> named(n.operand(), out);
            case Expr.Add a -> { named(a.left(), out); named(a.right(), out); }
            case Expr.Sub s -> { named(s.left(), out); named(s.right(), out); }
            case Expr.Mul m -> { named(m.left(), out); named(m.right(), out); }
            case Expr.Div d -> { named(d.left(), out); named(d.right(), out); }
            case Expr.Mod d -> { named(d.left(), out); named(d.right(), out); }
            case Expr.Pow p -> { named(p.base(), out); named(p.exponent(), out); }
            default -> {}
        }
    }

    /** {@code e} with the named value {@code c} written as a variable of the same name, which no variable can have. */
    private static Expr toVariable(Expr e, String c) {
        return switch (e) {
            case Expr.Named n when n.name().equals(c) -> new Expr.Var(c);
            case Expr.Call x -> new Expr.Call(x.name(), x.args().stream().map(a -> toVariable(a, c)).toList());
            case Expr.Neg n -> new Expr.Neg(toVariable(n.operand(), c));
            case Expr.Add a -> new Expr.Add(toVariable(a.left(), c), toVariable(a.right(), c));
            case Expr.Sub s -> new Expr.Sub(toVariable(s.left(), c), toVariable(s.right(), c));
            case Expr.Mul m -> new Expr.Mul(toVariable(m.left(), c), toVariable(m.right(), c), m.implicit());
            case Expr.Div d -> new Expr.Div(toVariable(d.left(), c), toVariable(d.right(), c));
            case Expr.Mod d -> new Expr.Mod(toVariable(d.left(), c), toVariable(d.right(), c));
            case Expr.Pow p -> new Expr.Pow(toVariable(p.base(), c), toVariable(p.exponent(), c));
            default -> e;
        };
    }

    private static Rung rung(Level<?> level, Context<?> cx) {
        if (cx.wasApproximated()) return Rung.UP_TO_ERROR;
        return level.rounded() ? Rung.UP_TO_ERROR : Rung.EXACT;
    }

    /**
     * The pair's own name, where it has one: {@code ω = 1/0}, {@code -ω = -1/0}, {@code 0ω = 0/0}, and
     * {@code _n = n/-1}, with {@code -_n = -n/-1}.
     */
    private static <N> Optional<Expr> name(Value.Pair<N> pair, Level<N> level, Context<N> cx) {
        if (level.real(pair.q()) && level.real(pair.p()) && level.exact(pair.q()).compareTo(BigDecimal.ONE.negate()) == 0) {
            return switch (cx.written(pair.p())) {
                case Expr.Num n -> Optional.of(new Expr.Under(n));
                case Expr.Decimal d -> Optional.of(new Expr.Under(d));
                case Expr.Neg(Expr.Num n) -> Optional.of(new Expr.Neg(new Expr.Under(n)));
                case Expr.Neg(Expr.Decimal d) -> Optional.of(new Expr.Neg(new Expr.Under(d)));
                default -> Optional.empty();
            };
        }
        if (level.signum(pair.q()) != 0 || !level.real(pair.p())) return Optional.empty();
        BigDecimal p = level.exact(pair.p());
        if (p.signum() == 0) return Optional.of(new Expr.Mul(Expr.Num.of(0), new Expr.Omega(), true));
        if (p.compareTo(BigDecimal.ONE) == 0) return Optional.of(new Expr.Omega());
        if (p.compareTo(BigDecimal.ONE.negate()) == 0) return Optional.of(new Expr.Neg(new Expr.Omega()));
        return Optional.empty();
    }

    /**
     * The quotient by the pair's positive multiples: the common factor divided out, the signs left where they are.
     * {@code 0/0} has no factor to divide out and is its own ray. Empty where the level has no gcd.
     */
    private static <N> Optional<Value.Pair<N>> ray(Value.Pair<N> pair, Level<N> level) {
        return level.gcd(pair.p(), pair.q()).map(g -> level.signum(g) == 0 ? pair
                : new Value.Pair<>(level.divideOut(pair.p(), g), level.divideOut(pair.q(), g)));
    }

    /**
     * The ratio's hidden channel ({@code CottLean/T/Channels.lean}, {@code Q_scaleBy}): the {@code k} with the pair
     * {@code k} times the ratio's own pair, so {@code 6/2} is {@code 2·(3/1)} and {@code 1/(-2)} is {@code -1·(-1/2)}.
     * The ratio with it gives back the pair. None for {@code 0/0}, and where the level has no gcd.
     */
    private static <N> Optional<N> coefficient(Value.Pair<N> pair, Level<N> level) {
        return level.gcd(pair.p(), pair.q()).filter(g -> level.signum(g) != 0).map(g -> {
            int sign = level.signum(pair.q()) != 0 ? level.signum(pair.q()) : level.signum(pair.p());
            return sign < 0 ? level.neg(g) : g;
        });
    }

    /**
     * The quotient by every non-zero multiple, written as an ordinary number: the ray with the sign moved to the top,
     * a whole number where the bottom is 1, {@code ω} for any {@code p/0}, and {@code 0/0} kept apart as {@code 0ω}.
     */
    private static <N> Expr ratio(Value.Pair<N> ray, Context<N> cx, Level<N> level) {
        N p = ray.p(), q = ray.q();
        if (level.signum(q) == 0)
            return level.signum(p) == 0 ? new Expr.Mul(Expr.Num.of(0), new Expr.Omega(), true) : new Expr.Omega();
        if (level.signum(q) < 0) {
            p = level.neg(p);
            q = level.neg(q);
        }
        return level.exact(q).compareTo(BigDecimal.ONE) == 0 ? cx.written(p) : cx.written(new Value.Pair<>(p, q));
    }

    /** {@code p/q} as a decimal: exact where it ends within the level's digits, otherwise to them. None over 0. */
    private static <N> Optional<Approximation> decimal(Value.Pair<N> pair, Level<N> level) {
        BigDecimal p = level.exact(pair.p()), q = level.exact(pair.q());
        if (q.signum() == 0) return Optional.empty();
        MathContext digits = new MathContext(level.digits());
        BigDecimal d;
        Rung rung;
        try {
            d = p.divide(q);
            rung = d.precision() > digits.getPrecision() ? Rung.UP_TO_ERROR : Rung.EXACT;
            if (rung == Rung.UP_TO_ERROR) d = d.round(digits);
        } catch (ArithmeticException endless) {
            d = p.divide(q, digits);
            rung = Rung.UP_TO_ERROR;
        }
        String text = d.signum() == 0 ? "0" : d.stripTrailingZeros().toPlainString();
        return Optional.of(new Approximation("decimal", text, d.doubleValue(), 0, rung));
    }

    /**
     * A ratio pair of complex pairs as the complex number it divides out to, {@code a·conj(b)/|b|²}, each part exact
     * where it ends within the level's digits, otherwise to them, and written as the value is, {@code 2.2 - 0.4i}. None
     * over 0.
     */
    @SuppressWarnings("unchecked")
    private static <M> Optional<Approximation> complexDecimal(Value.Pair<?> pair, GaussianLevel<M> g) {
        Level<M> b = g.base();
        GaussianLevel.C<M> top = (GaussianLevel.C<M>) pair.p(), bottom = (GaussianLevel.C<M>) pair.q();
        BigDecimal ap = b.exact(top.p()), aq = b.exact(top.q()), bp = b.exact(bottom.p()), bq = b.exact(bottom.q());
        BigDecimal norm = bq.multiply(bq).add(bp.multiply(bp));
        if (norm.signum() == 0) return Optional.empty();
        MathContext digits = new MathContext(g.digits());
        boolean[] rounded = {false};
        BigDecimal re = part(aq.multiply(bq).add(ap.multiply(bp)), norm, digits, rounded);
        BigDecimal im = part(ap.multiply(bq).subtract(aq.multiply(bp)), norm, digits, rounded);
        String reText = re.signum() == 0 ? "0" : re.stripTrailingZeros().toPlainString();
        String text;
        if (im.signum() == 0) text = reText;
        else {
            BigDecimal magnitude = im.abs().stripTrailingZeros();
            String imText = (magnitude.compareTo(BigDecimal.ONE) == 0 ? "" : magnitude.toPlainString()) + "i";
            text = re.signum() == 0 ? (im.signum() < 0 ? "-" : "") + imText : reText + (im.signum() < 0 ? " - " : " + ") + imText;
        }
        return Optional.of(new Approximation("decimal", text, re.doubleValue(), im.doubleValue(),
                rounded[0] ? Rung.UP_TO_ERROR : Rung.EXACT));
    }

    private static BigDecimal part(BigDecimal top, BigDecimal bottom, MathContext digits, boolean[] rounded) {
        try {
            BigDecimal d = top.divide(bottom);
            if (d.precision() <= digits.getPrecision()) return d;
            rounded[0] = true;
            return d.round(digits);
        } catch (ArithmeticException endless) {
            rounded[0] = true;
            return top.divide(bottom, digits);
        }
    }

    /** Whether {@code e} has {@code i} in it, or in a value or function it uses. */
    private static boolean mentionsI(Expr e, Definitions defs, Set<String> seen) {
        return switch (e) {
            case Expr.Named n -> n.name().equals("i");
            case Expr.Var v -> defs.values().containsKey(v.name()) && seen.add(v.name())
                    && mentionsI(defs.values().get(v.name()), defs, seen);
            case Expr.Call c -> c.args().stream().anyMatch(a -> mentionsI(a, defs, seen))
                    || (defs.functions().containsKey(c.name()) && seen.add(c.name() + "()")
                    && mentionsI(defs.functions().get(c.name()).body(), defs, seen));
            case Expr.Neg n -> mentionsI(n.operand(), defs, seen);
            case Expr.Add a -> mentionsI(a.left(), defs, seen) || mentionsI(a.right(), defs, seen);
            case Expr.Sub s -> mentionsI(s.left(), defs, seen) || mentionsI(s.right(), defs, seen);
            case Expr.Mul m -> mentionsI(m.left(), defs, seen) || mentionsI(m.right(), defs, seen);
            case Expr.Div d -> mentionsI(d.left(), defs, seen) || mentionsI(d.right(), defs, seen);
            // e^t is a rotation, cos + i·sin
            case Expr.Mod d -> mentionsI(d.left(), defs, seen) || mentionsI(d.right(), defs, seen);
            // e^t is a rotation, cos + i·sin
            case Expr.Pow p -> (p.base() instanceof Expr.Named n && n.name().equals("e"))
                    || mentionsI(p.base(), defs, seen) || mentionsI(p.exponent(), defs, seen);
            case Expr.Num n -> false;
            case Expr.Decimal d -> false;
            case Expr.Omega o -> false;
            case Expr.Under u -> false;
        };
    }
}
