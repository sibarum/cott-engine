package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Printer;
import sibarum.cott.notation.Statement;
import sibarum.cott.notation.Substitution;
import sibarum.cott.number.GaussianLevel;
import sibarum.cott.value.Value;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Evaluates an expression over one number type. A literal is a number of the type; anything else is the
 * {@link Operation} its {@link Operations#node node} names, applied to its operands' values, innermost first and left
 * to right. An operation that has not been built, or not over this number type, or that has no rule for its operands, is left as
 * written: the line then has no value, and every other part of it is still worked out.
 *
 * <p>A defined value or function is put in where it is used, a step, and then evaluated there. A name that is not
 * defined is a free variable: it has no value, and nothing that holds it is applied, so it is left as written while
 * every part without one is worked out.
 */
public final class Evaluator<N> {

    private final Context<N> cx;

    /** The arguments of the logarithms that are operands of the whole line, in order: for the carry of their sum. */
    private final List<Value<N>> logArguments = new ArrayList<>();

    public Evaluator(Context<N> cx) {
        this.cx = cx;
    }

    /** The value, or empty where a free variable is left in the expression. */
    public Optional<Value<N>> eval(Expr e) {
        return switch (e) {
            case Expr.Num n -> Optional.of(new Value.Num<>(cx.level().ofInteger(n.value())));
            case Expr.Decimal d -> Optional.of(new Value.Num<>(cx.level().ofDecimal(d.value()).orElseThrow(() -> new Refusal(
                    "a decimal is not an Integer: whether " + Printer.print(d)
                            + " is a pair over a power of ten or in lowest terms is not chosen"))));
            // ω is the pair 1/0 (Lean's T(1,0)), over the number types / is built in
            case Expr.Omega o -> {
                if (!Operations.get("/").orElseThrow().numberTypes().contains(cx.numberType()))
                    yield Optional.empty();
                yield Optional.of(new Value.Pair<>(cx.level().one(), cx.level().zero()));
            }
            // _n is the pair n/-1, a literal as n is: no step
            case Expr.Under u -> eval(u.number()).map(n -> switch (n) {
                case Value.Num<N>(N x) -> new Value.Pair<>(x, cx.level().neg(cx.level().one()));
                case Value.Pair<N> p -> throw new IllegalStateException("_ is written before a number");
                case Value.Log<N> p -> throw new IllegalStateException("_ is written before a number");
                case Value.ZeroLog<N> p0 -> throw new IllegalStateException("_ is written before a number");
                case Value.ZeroOrder<N> p -> throw new IllegalStateException("_ is written before a number");
                case Value.ZeroSum<N> ps -> throw new IllegalStateException("_ is written before a number");
            });
            case Expr.Named n -> {
                // i is C(1, 0), over the complex pairs a line with i in it is evaluated in
                if (n.name().equals("i") && cx.level() instanceof GaussianLevel<?> g) {
                    @SuppressWarnings("unchecked")
                    N i = (N) g.i();
                    yield Optional.of(new Value.Num<>(i));
                }
                // pi and e are kept as written: no value, as a free variable has none
                if (n.name().equals("pi") || n.name().equals("e")) yield Optional.empty();
                yield Optional.empty();
            }
            case Expr.Var v -> {
                Expr definition = cx.definitions().values().get(v.name());
                if (definition == null) yield Optional.empty();
                cx.rewrite("substitute", definition);
                yield eval(definition);
            }
            case Expr.Call c when Builtins.TURNS.contains(c.name()) -> {
                if (c.args().size() != 1) throw new Refusal(c.name() + " takes one turn");
                yield builtin(c.name(), c.args().getFirst(), 0);
            }
            case Expr.Call c when Builtins.CHANNELS.contains(c.name()) -> {
                if (c.args().size() != 2)
                    throw new Refusal(c.name() + " takes two arguments, " + c.name()
                            + (c.name().equals("scale") ? "(k, x)" : "(t, x)"));
                yield channel(c);
            }
            case Expr.Call c when Builtins.REMAINDERS.contains(c.name()) -> remainder(c);
            case Expr.Call c when c.name().equals("sqrt") -> {
                if (c.args().size() != 1) throw new Refusal("sqrt takes one argument");
                yield sqrt(c);
            }
            // log(b, z) is log_b(z), written another way: the base first, then the argument, at the same operands
            case Expr.Call c when c.name().equals("log") && c.args().size() == 2 -> eval(new Expr.Call(Builtins.LOG_BASE, c.args()));
            case Expr.Call c when c.name().equals("log") || c.name().equals("ln") -> {
                if (c.args().size() != 1)
                    throw new Refusal(c.name().equals("log")
                            ? "log takes one argument, or a base and an argument: log(z), log(b, z) or log_b(z)"
                            : "ln takes one argument; a base is written log(b, z) or log_b(z)");
                if (cx.base() == Base.ZERO) yield zeroLog(c.args().getFirst(), 0);
                Optional<Value.Log<N>> units = attempt(() -> Logs.units(cx.base(), cx));
                yield units.isEmpty() ? arguments(c) : log(c.args().getFirst(), 0, units.get());
            }
            case Expr.Call c when c.name().equals(Builtins.LOG_BASE) -> {
                Expr b = c.args().get(0);
                // log_e is log: e is the base e = b set
                Optional<Base> named = Base.named(b).map(n -> n == Base.E ? cx.base() : n);
                if (named.isPresent() && named.get() == Base.ZERO) yield zeroLog(c.args().get(1), 1);
                Value.Log<N> units;
                if (named.isPresent()) {
                    Optional<Value.Log<N>> of = attempt(() -> Logs.units(named.get(), cx));
                    if (of.isEmpty()) yield arguments(c);
                    units = of.get();
                }
                else {
                    Optional<Value<N>> base;
                    cx.enter(0);
                    try {
                        base = eval(b);
                    } finally {
                        cx.leave();
                    }
                    if (base.isEmpty()) yield base;
                    if (base.get() instanceof Value.Num<N>(N zero) && cx.level().real(zero) && cx.level().signum(zero) == 0)
                        yield zeroLog(c.args().get(1), 1);
                    Optional<Value.Log<N>> of = attempt(() -> Logs.of(base.get(), cx));
                    if (of.isEmpty()) yield Optional.empty();
                    units = of.get();
                }
                yield log(c.args().get(1), 1, units);
            }
            case Expr.Call c when Builtins.NAMES.contains(c.name()) -> arguments(c);
            case Expr.Pow p when Trig.isExp(p) -> builtin("exp", p.exponent(), 1);
            case Expr.Call c -> {
                Statement.Define f = cx.definitions().functions().get(c.name());
                if (f == null) yield arguments(c);
                if (f.params().size() != c.args().size())
                    throw new Refusal(c.name() + " takes " + f.params().size()
                            + (f.params().size() == 1 ? " argument" : " arguments"));
                Map<String, Expr> actual = new HashMap<>();
                for (int i = 0; i < c.args().size(); i++) actual.put(f.params().get(i), c.args().get(i));
                Expr body = Substitution.bind(f.body(), actual);
                cx.rewrite("apply", body);
                yield eval(body);
            }
            default -> apply(e, Operations.node(e).orElseThrow());
        };
    }

    /** {@code cos(t)}, {@code sin(t)} or {@code e^t}: the turn, at operand {@code at}, then {@link Trig}. */
    private Optional<Value<N>> builtin(String name, Expr operand, int at) {
        Optional<Value<N>> turn;
        cx.enter(at);
        try {
            turn = eval(operand);
        } finally {
            cx.leave();
        }
        if (turn.isEmpty()) return turn;
        return attempt(() -> {
            Value<N> value = Trig.apply(name, turn.get(), cx);
            cx.rewrite(name, value);
            return value;
        });
    }

    /**
     * {@code log_b(z)}, the argument at operand {@code at}, with the base's {@code units}: the pair {@link Logs#logBase},
     * kept as written. {@code log(z)} and {@code ln(z)} are {@code log_e(z)}, with {@code e} as {@code e = b} set it.
     */
    private Optional<Value<N>> log(Expr argument, int at, Value.Log<N> units) {
        Optional<Value<N>> z;
        boolean whole = cx.atRoot();
        boolean operandOfWhole = cx.depth() == 1;
        cx.enter(at);
        try {
            z = eval(argument);
        } finally {
            cx.leave();
        }
        Optional<Value<N>> out = z.flatMap(v -> attempt(() -> Logs.logBase(v, units, cx)));
        if (out.isPresent()) {
            if (whole) Logs.split(z.get(), cx);
            if (operandOfWhole) logArguments.add(z.get());
        }
        return out;
    }

    /** {@code log_0(z)}, the argument at operand {@code at}: cott-lean's {@code E}, kept as written ({@link ZeroLogs}). */
    private Optional<Value<N>> zeroLog(Expr argument, int at) {
        Optional<Value<N>> z;
        cx.enter(at);
        try {
            z = eval(argument);
        } finally {
            cx.leave();
        }
        return z.flatMap(v -> attempt(() -> ZeroLogs.of(v, cx)));
    }

    /** {@code scale(k, x)} or {@code shift(t, x)}: both arguments, then {@link Channels}. */
    private Optional<Value<N>> channel(Expr.Call c) {
        List<Value<N>> args = new ArrayList<>();
        boolean free = false;
        for (int i = 0; i < 2; i++) {
            Optional<Value<N>> a;
            cx.enter(i);
            try {
                a = eval(c.args().get(i));
            } finally {
                cx.leave();
            }
            if (a.isEmpty()) free = true;
            else args.add(a.get());
        }
        if (free) return Optional.empty();
        return attempt(() -> {
            Value<N> value = Channels.apply(c.name(), args.get(0), args.get(1), cx);
            cx.rewrite(c.name(), value);
            return value;
        });
    }

    /** {@code floor}, {@code mod} or {@code gcd}: every argument, then {@link Remainders}. */
    private Optional<Value<N>> remainder(Expr.Call c) {
        List<Value<N>> args = new ArrayList<>();
        boolean free = false;
        for (int i = 0; i < c.args().size(); i++) {
            Optional<Value<N>> a;
            cx.enter(i);
            try {
                a = eval(c.args().get(i));
            } finally {
                cx.leave();
            }
            if (a.isEmpty()) free = true;
            else args.add(a.get());
        }
        if (free) return Optional.empty();
        return attempt(() -> switch (c.name()) {
            case "gcd" -> Remainders.gcd(args, args.size() == 1, cx);
            default -> {
                Value<N> value = c.name().equals("floor") ? Remainders.floor(args, cx) : Remainders.mod(args, cx);
                cx.rewrite(c.name(), value);
                yield value;
            }
        });
    }

    /**
     * {@code sqrt(a)} is {@code a^(1/2)}, the same operation written another way: {@code ^} applied to {@code a} and
     * the pair {@code 1/2}, so it is refused, or not, exactly as {@code a^(1/2)} is. It is kept as written.
     */
    private Optional<Value<N>> sqrt(Expr.Call c) {
        Optional<Value<N>> a;
        cx.enter(0);
        try {
            a = eval(c.args().getFirst());
        } finally {
            cx.leave();
        }
        if (a.isEmpty()) return a;
        var l = cx.level();
        Value<N> half = new Value.Pair<>(l.one(), l.add(l.one(), l.one()));
        return attempt(() -> Operations.get("^").orElseThrow().apply(c, List.of(a.get(), half), cx));
    }

    private Optional<Value<N>> apply(Expr e, Operations.Node node) {
        Optional<Operation> op = Operations.get(node.name()).filter(o -> o.numberTypes().contains(cx.numberType()));
        List<Value<N>> operands = new ArrayList<>();
        boolean free = false;
        for (int i = 0; i < node.operands().size(); i++) {
            cx.enter(i);
            try {
                Optional<Value<N>> v = eval(node.operands().get(i));
                if (v.isPresent()) operands.add(v.get());
                else free = true;
            } finally {
                cx.leave();
            }
        }
        if (free || op.isEmpty()) return Optional.empty();
        boolean whole = cx.atRoot();
        Optional<Value<N>> out = attempt(() -> op.get().apply(e, operands, cx));
        if (out.isPresent() && whole && e instanceof Expr.Add(Expr l, Expr r) && sameBase(l, r) && logArguments.size() == 2)
            Logs.carry(logArguments.get(0), logArguments.get(1), cx).filter(c -> c.signum() != 0)
                    .ifPresent(c -> cx.beside("carry", c.signum() < 0 ? new Expr.Neg(new Expr.Num(c.negate())) : new Expr.Num(c)));
        return out;
    }

    /** Two logarithms in one base: {@code log} and {@code ln} with each other, {@code log_b} with the same {@code b} written, {@code log(b, z)} with {@code log_b}. */
    private static boolean sameBase(Expr l, Expr r) {
        return base(l).isPresent() && base(l).equals(base(r));
    }

    /** A logarithm's base as written, {@code ""} for {@code log(z)} and {@code ln(z)}; empty for anything else. */
    private static Optional<String> base(Expr e) {
        if (!(e instanceof Expr.Call c)) return Optional.empty();
        if ((c.name().equals("log") || c.name().equals("ln")) && c.args().size() == 1) return Optional.of("");
        if ((c.name().equals("log") || c.name().equals(Builtins.LOG_BASE)) && c.args().size() == 2)
            return Optional.of(Printer.print(c.args().getFirst()));
        return Optional.empty();
    }

    /**
     * A call with no rule, as {@code tan(1 + 1)}: its arguments are worked out, each in place, and the call is left as
     * written.
     */
    private Optional<Value<N>> arguments(Expr.Call c) {
        for (int i = 0; i < c.args().size(); i++) {
            cx.enter(i);
            try {
                eval(c.args().get(i));
            } finally {
                cx.leave();
            }
        }
        return Optional.empty();
    }

    /** An operation's value, or empty where it has no rule for its operands and is left as written. */
    private static <V> Optional<V> attempt(java.util.function.Supplier<V> operation) {
        try {
            return Optional.of(operation.get());
        } catch (Unevaluated noRule) {
            return Optional.empty();
        }
    }
}
