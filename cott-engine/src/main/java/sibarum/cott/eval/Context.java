package sibarum.cott.eval;

import sibarum.cott.analysis.Step;
import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Parser;
import sibarum.cott.notation.Printer;
import sibarum.cott.number.Level;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * What an operation works with: the number type and its level, the whole expression as rewritten so far, and the
 * steps taken. One per evaluation.
 *
 * <p>The evaluator says where in the expression it is ({@link #enter}, {@link #leave}). An operation that reaches a
 * value calls {@link #rewrite}, which writes that value in place of the operation and records the step, when the
 * rewrite changes what is written.
 */
public final class Context<N> {

    private final NumberType numberType;
    private final Level<N> level;
    private final List<Step> steps = new ArrayList<>();
    /** Where the evaluator is: the operand indices from the root down. */
    private final Deque<Integer> path = new ArrayDeque<>();
    private final Definitions definitions;
    private Expr current;

    public Context(NumberType numberType, Level<N> level, Expr input) {
        this(numberType, level, input, Definitions.NONE);
    }

    public Context(NumberType numberType, Level<N> level, Expr input, Definitions definitions) {
        this.definitions = definitions;
        this.numberType = numberType;
        this.level = level;
        this.current = input;
    }

    public NumberType numberType() {
        return numberType;
    }

    public Level<N> level() {
        return level;
    }

    /** The whole expression, with every value reached so far written in place of what reached it. */
    public Expr current() {
        return current;
    }

    public List<Step> steps() {
        return List.copyOf(steps);
    }

    /** What the whole line's operation keeps beside its answer: what a quotient forgot, written down. */
    private final List<Beside> beside = new ArrayList<>();

    /** One thing kept beside the answer, {@code name} and its {@code math}. */
    public record Beside(String name, Expr math) {}

    /**
     * Keeps {@code math} beside the answer, where the operation being applied is the whole line; inside a larger
     * expression its answer is an operand, and nothing is kept.
     */
    void beside(String name, Expr math) {
        if (path.isEmpty()) beside.add(new Beside(name, math));
    }

    /** How many operands down the evaluator is: 0 at the whole line. */
    int depth() {
        return path.size();
    }

    /** Whether the evaluator is at the whole line, not inside one of its operands. */
    boolean atRoot() {
        return path.isEmpty();
    }

    public List<Beside> besides() {
        return List.copyOf(beside);
    }

    void enter(int operand) {
        path.addLast(operand);
    }

    void leave() {
        path.removeLast();
    }

    /**
     * Writes {@code value} in place of the operation being applied. When that changes what is written, it is a step,
     * {@code rule} naming it.
     */
    public void rewrite(String rule, Value<N> value) {
        // a logarithm is kept as written: its coordinates are forms of the answer, not something to write in its place
        if (value instanceof Value.Log<N> || value instanceof Value.ZeroLog<N>) return;
        rewrite(rule, written(value));
    }

    /** Writes {@code with} in place of the expression being evaluated: a definition put in where it is used. */
    void rewrite(String rule, Expr with) {
        Expr after = replace(current, List.copyOf(path), 0, with);
        if (!Printer.print(after).equals(Printer.print(current))) steps.add(new Step(rule, current, after));
        current = after;
    }

    public Definitions definitions() {
        return definitions;
    }

    /** The base {@code e = b} set, or the number type's own: radians for IEEE, whole turns otherwise. */
    public Base base() {
        return definitions.base().orElse(numberType == NumberType.IEEE ? Base.E : Base.ONE);
    }

    private boolean approximated;

    /** Marks the answer as near its value, not at it: a turn the descent did not land on. */
    void approximated() {
        approximated = true;
    }

    /** Whether an operation answered with a value only near the one asked for. */
    public boolean wasApproximated() {
        return approximated;
    }

    /** A value in the notation: a number as its number type writes it, and a pair as {@code p/q}. */
    public Expr written(Value<N> value) {
        return switch (value) {
            case Value.Num<N>(N n) -> written(n);
            case Value.Pair<N>(N p, N q) -> new Expr.Div(written(p), written(q));
            case Value.Log<N> l -> throw new IllegalStateException("a logarithm is kept as written");
            case Value.ZeroLog<N> l0 -> throw new IllegalStateException("a logarithm is kept as written");
            case Value.ZeroOrder<N> z -> written(z);
            case Value.ZeroSum<N> s -> written(s);
        };
    }

    /**
     * {@code c·0^(a/b)}: the order as the pair it is, never reduced, and the coefficient left off where it is {@code 1}
     * and written as a sign where it is {@code −1}.
     */
    public Expr written(Value.ZeroOrder<N> z) {
        Expr power = new Expr.Pow(Expr.Num.of(0), new Expr.Div(integer(z.a()), integer(z.b())));
        if (z.coefficient() instanceof Value.Num<N>(N c) && level.real(c)) {
            java.math.BigDecimal x = level.exact(c);
            if (x.compareTo(java.math.BigDecimal.ONE) == 0) return power;
            if (x.compareTo(java.math.BigDecimal.ONE.negate()) == 0) return new Expr.Neg(power);
        }
        return new Expr.Mul(written(z.coefficient()), power, false);
    }

    /** A sum, its terms in the order they were written; a negative coefficient after the first is a {@code −}. */
    public Expr written(Value.ZeroSum<N> s) {
        Expr out = null;
        for (Value.ZeroOrder<N> t : s.terms()) {
            boolean negative = out != null && negative(t.coefficient());
            Expr term = written(negative ? new Value.ZeroOrder<>(negated(t.coefficient()), t.a(), t.b()) : t);
            if (t.a().signum() == 0 && t.b().equals(java.math.BigInteger.ONE))
                term = written(negative ? negated(t.coefficient()) : t.coefficient());
            out = out == null ? term : negative ? new Expr.Sub(out, term) : new Expr.Add(out, term);
        }
        return out;
    }

    private boolean negative(Value<N> c) {
        return switch (c) {
            case Value.Num<N>(N x) -> level.real(x) && level.signum(x) < 0;
            case Value.Pair<N>(N p, N q) -> level.real(p) && level.signum(p) < 0;
            default -> false;
        };
    }

    private Value<N> negated(Value<N> c) {
        return switch (c) {
            case Value.Num<N>(N x) -> new Value.Num<>(level.neg(x));
            case Value.Pair<N>(N p, N q) -> new Value.Pair<>(level.neg(p), q);
            default -> c;
        };
    }

    private static Expr integer(java.math.BigInteger n) {
        return n.signum() < 0 ? new Expr.Neg(new Expr.Num(n.negate())) : new Expr.Num(n);
    }

    /** A number in the notation, as its number type writes it. */
    public Expr written(N n) {
        return new Parser().expression(level.write(n));
    }

    /** {@code e} with the expression at {@code path}, from {@code depth} down, replaced by {@code with}. */
    private static Expr replace(Expr e, List<Integer> path, int depth, Expr with) {
        if (depth == path.size()) return with;
        int i = path.get(depth);
        return switch (e) {
            case Expr.Neg n -> new Expr.Neg(replace(n.operand(), path, depth + 1, with));
            case Expr.Add a -> i == 0
                    ? new Expr.Add(replace(a.left(), path, depth + 1, with), a.right())
                    : new Expr.Add(a.left(), replace(a.right(), path, depth + 1, with));
            case Expr.Sub s -> i == 0
                    ? new Expr.Sub(replace(s.left(), path, depth + 1, with), s.right())
                    : new Expr.Sub(s.left(), replace(s.right(), path, depth + 1, with));
            case Expr.Mul m -> i == 0
                    ? new Expr.Mul(replace(m.left(), path, depth + 1, with), m.right(), m.implicit())
                    : new Expr.Mul(m.left(), replace(m.right(), path, depth + 1, with), m.implicit());
            case Expr.Div d -> i == 0
                    ? new Expr.Div(replace(d.left(), path, depth + 1, with), d.right())
                    : new Expr.Div(d.left(), replace(d.right(), path, depth + 1, with));
            case Expr.Mod d -> i == 0
                    ? new Expr.Mod(replace(d.left(), path, depth + 1, with), d.right())
                    : new Expr.Mod(d.left(), replace(d.right(), path, depth + 1, with));
            case Expr.Pow p -> i == 0
                    ? new Expr.Pow(replace(p.base(), path, depth + 1, with), p.exponent())
                    : new Expr.Pow(p.base(), replace(p.exponent(), path, depth + 1, with));
            case Expr.Call c -> {
                List<Expr> args = new ArrayList<>(c.args());
                args.set(i, replace(args.get(i), path, depth + 1, with));
                yield new Expr.Call(c.name(), args);
            }
            case Expr.Num n -> throw new IllegalStateException("a number has no operands");
            case Expr.Decimal d -> throw new IllegalStateException("a number has no operands");
            case Expr.Omega o -> throw new IllegalStateException("ω has no operands");
            case Expr.Named n -> throw new IllegalStateException("a constant has no operands");
            case Expr.Under u -> throw new IllegalStateException("a number has no operands");
            case Expr.Var v -> throw new IllegalStateException("a variable has no operands");
        };
    }
}
