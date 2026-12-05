package sibarum.cott.session;

import sibarum.cott.analysis.Analysis;
import sibarum.cott.analysis.Analyzer;
import sibarum.cott.analysis.Graph;
import sibarum.cott.analysis.Sample;
import sibarum.cott.eval.Base;
import sibarum.cott.eval.Cancellation;
import sibarum.cott.eval.Builtins;
import sibarum.cott.eval.Context;
import sibarum.cott.eval.Definitions;
import sibarum.cott.eval.Evaluator;
import sibarum.cott.eval.Refusal;
import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Parser;
import sibarum.cott.notation.Statement;
import sibarum.cott.notation.Substitution;
import sibarum.cott.notation.SyntaxException;
import sibarum.cott.number.Level;
import sibarum.cott.number.LimitExceeded;
import sibarum.cott.number.NumberType;
import sibarum.cott.number.SizeLimit;
import sibarum.cott.value.Value;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/**
 * The engine's front door: one line in, one {@link Answer} out. A session is in one {@link Mode} of each
 * {@link Modeset} at a time, starting in each modeset's initial mode, and keeps what has been defined in it: values,
 * {@code a = 3}, and functions, {@code f(x) = x^2 + 1}, each as written.
 *
 * <p>Nothing typed makes it throw: a line it cannot read or evaluate is {@link Answer.Refused}.
 */
public final class Session {

    private final Map<Modeset, Mode> modes = new EnumMap<>(Modeset.class);
    private final Map<String, Expr> values = new HashMap<>();
    private final Map<String, Statement.Define> functions = new HashMap<>();
    /** The base e = b set; null for the number type's own. */
    private Base base;

    public Session() {
        for (Modeset m : Modeset.values()) modes.put(m, m.initial());
    }

    /** A session in these modes, and in the initial mode of every modeset not named. */
    public Session(Mode... modes) {
        this();
        for (Mode m : modes) set(m);
    }

    public Mode mode(Modeset modeset) {
        return modes.get(modeset);
    }

    /** Puts the session in a mode, in place of the current mode of the same modeset. */
    public void set(Mode mode) {
        modes.put(mode.modeset(), mode);
    }

    public NumberType numberType() {
        return (NumberType) modes.get(Modeset.NUMBER_TYPE);
    }

    public SizeLimit sizeLimit() {
        return (SizeLimit) modes.get(Modeset.SIZE_LIMIT);
    }

    public Answer enter(String line) {
        try {
            Set<String> known = new HashSet<>(functions.keySet());
            known.addAll(Builtins.NAMES);
            return switch (new Parser(known, values.keySet()).statement(line)) {
                case Statement.Expression e -> new Answer.Analyzed(Analyzer.analyze(e.expr(), numberType(),
                        numberType().level(sizeLimit()), definitions()));
                case Statement.Assign a when a.name().equals("e") -> {
                    base = Base.of(a.value());
                    yield new Answer.Defined("e", List.of(), a.value());
                }
                case Statement.Assign a when Builtins.NAMES.contains(a.name()) ->
                        refused("'" + a.name() + "' is built in, and cannot be defined");
                case Statement.Define d when Builtins.NAMES.contains(d.name()) ->
                        refused("'" + d.name() + "' is built in, and cannot be defined");
                case Statement.Assign a -> {
                    if (dependsOn(a.name(), a.value(), Set.of(), new HashSet<>()))
                        yield refused(a.name() + " is defined in terms of itself");
                    functions.remove(a.name());
                    values.put(a.name(), a.value());
                    yield new Answer.Defined(a.name(), List.of(), a.value());
                }
                case Statement.Define d -> {
                    if (dependsOn(d.name(), d.body(), Set.copyOf(d.params()), new HashSet<>()))
                        yield refused(d.name() + " is defined in terms of itself");
                    values.remove(d.name());
                    functions.put(d.name(), d);
                    yield new Answer.Defined(d.name(), d.params(), d.body());
                }
                case Statement.Equation q -> refused("equations are not in the engine yet");
            };
        } catch (SyntaxException e) {
            return new Answer.Refused(e.reason(), OptionalInt.of(e.position()));
        } catch (Refusal | LimitExceeded e) {
            return refused(e.getMessage());
        }
    }

    /**
     * {@code y} for {@code count} evenly spaced {@code x} from {@code from} to {@code to}, for drawing: the answer as
     * written, its one free variable bound to each {@code x}, evaluated in doubles. {@code y} is {@code NaN} where there
     * is no number: a pair over {@code 0}, or a refusal.
     *
     * @throws IllegalArgumentException when the answer has no graph, so not exactly one free variable
     */
    public List<Sample> sample(Analysis a, double from, double to, int count) {
        String variable = a.graph().map(Graph::variable)
                .orElseThrow(() -> new IllegalArgumentException("the answer has no graph to sample"));
        @SuppressWarnings("unchecked")
        Level<Double> level = (Level<Double>) NumberType.IEEE.level(sizeLimit());
        Expr written = a.forms().getFirst().math();
        List<Sample> out = new ArrayList<>();
        for (int k = 0; k < count; k++) {
            double x = count == 1 ? from : from + (to - from) * k / (count - 1);
            out.add(new Sample(x, y(Substitution.bind(written, Map.of(variable, literal(x))), level)));
        }
        return out;
    }

    private static double y(Expr e, Level<Double> level) {
        try {
            Optional<Value<Double>> v = new Evaluator<>(new Context<>(NumberType.IEEE, level, e)).eval(e);
            if (v.isEmpty()) return Double.NaN;
            return switch (v.get()) {
                case Value.Num<Double>(Double n) -> n;
                case Value.Pair<Double>(Double p, Double q) -> q == 0 ? Double.NaN : p / q;
                case Value.Log<Double> x -> Double.NaN;
                case Value.ZeroLog<Double> x0 -> Double.NaN;
                case Value.ZeroOrder<Double> z -> Double.NaN;
                case Value.ZeroSum<Double> zs -> Double.NaN;
            };
        } catch (Refusal | LimitExceeded refused) {
            return Double.NaN;
        }
    }

    private static Expr literal(double x) {
        Expr magnitude = new Expr.Decimal(new BigDecimal(Math.abs(x)));
        return x < 0 ? new Expr.Neg(magnitude) : magnitude;
    }

    private Definitions definitions() {
        return new Definitions(values, functions, Optional.ofNullable(base), (Cancellation) modes.get(Modeset.CANCELLATION));
    }

    /** Whether {@code e}, with {@code bound} names its own, reaches {@code name} through what is defined. */
    private boolean dependsOn(String name, Expr e, Set<String> bound, Set<String> seen) {
        for (String v : Substitution.free(e)) {
            if (bound.contains(v)) continue;
            if (v.equals(name)) return true;
            Expr definition = values.get(v);
            if (definition != null && seen.add(v) && dependsOn(name, definition, Set.of(), seen)) return true;
        }
        for (String f : calls(e, new HashSet<>())) {
            if (f.equals(name)) return true;
            Statement.Define d = functions.get(f);
            if (d != null && seen.add(f) && dependsOn(name, d.body(), Set.copyOf(d.params()), seen)) return true;
        }
        return false;
    }

    /** The functions {@code e} calls. */
    private static Set<String> calls(Expr e, Set<String> out) {
        switch (e) {
            case Expr.Call c -> {
                out.add(c.name());
                c.args().forEach(a -> calls(a, out));
            }
            case Expr.Neg n -> calls(n.operand(), out);
            case Expr.Add a -> { calls(a.left(), out); calls(a.right(), out); }
            case Expr.Sub s -> { calls(s.left(), out); calls(s.right(), out); }
            case Expr.Mul m -> { calls(m.left(), out); calls(m.right(), out); }
            case Expr.Div d -> { calls(d.left(), out); calls(d.right(), out); }
            case Expr.Mod d -> { calls(d.left(), out); calls(d.right(), out); }
            case Expr.Pow p -> { calls(p.base(), out); calls(p.exponent(), out); }
            default -> {}
        }
        return out;
    }

    private static Answer refused(String reason) {
        return new Answer.Refused(reason, OptionalInt.empty());
    }
}
