package sibarum.cott.analysis;

import sibarum.cott.eval.Context;
import sibarum.cott.eval.Definitions;
import sibarum.cott.eval.Evaluator;
import sibarum.cott.eval.Polynomial;
import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Printer;
import sibarum.cott.notation.Substitution;
import sibarum.cott.number.Level;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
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
        Context<N> cx = new Context<>(type, level, input, definitions);
        Optional<Value<N>> value = new Evaluator<>(cx).eval(input);
        List<Form> forms = new ArrayList<>(List.of(new Form("as written", cx.current(), Rung.EXACT)));
        List<Projection> projections = new ArrayList<>();
        List<Approximation> approximations = new ArrayList<>();
        Optional<Graph> graph = Optional.empty();
        if (value.isPresent()) {
            switch (value.get()) {
                case Value.Num<N>(N n) -> approximations.add(new Approximation("decimal", level.write(n), level.approximate(n), 0, rung(level)));
                case Value.Pair<N> pair -> {
                    name(pair, level).filter(name -> !Printer.print(name).equals(Printer.print(cx.current())))
                            .ifPresent(name -> forms.add(new Form("named", name, Rung.EXACT)));
                    ray(pair, level).ifPresent(ray -> {
                        projections.add(new Projection("ray", cx.written(ray), Rung.QUOTIENT));
                        projections.add(new Projection("ratio", ratio(ray, cx, level), Rung.QUOTIENT));
                    });
                    decimal(pair, level).ifPresent(approximations::add);
                }
            }
        } else {
            Set<String> free = Substitution.free(cx.current());
            if (free.size() == 1) {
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
            }
        }
        // every rung waits for the end: a Decimal knows only now whether it rounded
        Rung rung = rung(level);
        List<Form> ranked = forms.stream().map(f -> new Form(f.name(), f.math(), rung)).toList();
        return new Analysis(input, value.<Value<?>>map(v -> v), rung, ranked, projections, approximations, cx.steps(), graph);
    }

    private static Rung rung(Level<?> level) {
        return level.rounded() ? Rung.UP_TO_ERROR : Rung.EXACT;
    }

    /** The pair's own name, where it has one: {@code ω = 1/0}, {@code -ω = -1/0}, {@code 0ω = 0/0}. */
    private static <N> Optional<Expr> name(Value.Pair<N> pair, Level<N> level) {
        if (level.signum(pair.q()) != 0) return Optional.empty();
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
}
