package sibarum.cott.eval;

import sibarum.cott.notation.Expr;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** The operations the engine has, by name, and the name and operands of each kind of expression. */
public final class Operations {

    private Operations() {}

    /** Every operation built so far, each with its table in {@code src/test/resources/tables}. */
    private static final Map<String, Operation> REGISTERED = Stream.<Operation>of(new Add(), new Subtract(), new Negate(), new Multiply(), new Divide(), new Modulo(), new Power())
            .collect(Collectors.toUnmodifiableMap(Operation::name, Function.identity()));

    public static Optional<Operation> get(String name) {
        return Optional.ofNullable(REGISTERED.get(name));
    }

    /**
     * An expression that applies an operation: the operation's name, its operands in order, and how a refusal
     * writes it.
     */
    public record Node(String name, List<Expr> operands, String written) {}

    /** The operation {@code e} applies; empty for a literal, a constant or a variable. */
    public static Optional<Node> node(Expr e) {
        return Optional.ofNullable(switch (e) {
            case Expr.Add a -> new Node("+", List.of(a.left(), a.right()), "+");
            case Expr.Sub s -> new Node("-", List.of(s.left(), s.right()), "−");
            case Expr.Neg n -> new Node("neg", List.of(n.operand()), "a sign −");
            case Expr.Mul m -> new Node("*", List.of(m.left(), m.right()), "×");
            case Expr.Div d -> new Node("/", List.of(d.left(), d.right()), "/");
            case Expr.Mod m -> new Node("%", List.of(m.left(), m.right()), "%");
            case Expr.Pow p -> new Node("^", List.of(p.base(), p.exponent()), "^");
            case Expr.Call c -> new Node(c.name(), c.args(), c.name() + "(…)");
            case Expr.Num n -> null;
            case Expr.Decimal d -> null;
            case Expr.Omega o -> null;
            case Expr.Named n -> null;
            case Expr.Under u -> null;
            case Expr.Var v -> null;
        });
    }
}
