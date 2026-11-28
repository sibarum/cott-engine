package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Printer;
import sibarum.cott.value.Value;

/**
 * Evaluates a closed expression over one number type. A literal is a number of the type; anything else is the
 * {@link Operation} its {@link Operations#node node} names, applied to its operands' values, or refused when that
 * operation has not been built.
 */
public final class Evaluator<N> {

    private final Context<N> cx;

    public Evaluator(Context<N> cx) {
        this.cx = cx;
    }

    public Value<N> eval(Expr e) {
        return switch (e) {
            case Expr.Num n -> new Value.Num<>(cx.level().ofInteger(n.value()));
            case Expr.Decimal d -> new Value.Num<>(cx.level().ofDecimal(d.value()).orElseThrow(() -> new Refusal(
                    "a decimal is not an Integer: whether " + Printer.print(d)
                            + " is a pair over a power of ten or in lowest terms is not chosen")));
            case Expr.Omega o -> throw Refusal.notYet("ω");
            case Expr.Named n -> throw Refusal.notYet(n.name());
            case Expr.Var v -> throw new Refusal("'" + v.name() + "' is a variable, and variables are not in the engine yet");
            default -> apply(e, Operations.node(e).orElseThrow());
        };
    }

    private Value<N> apply(Expr e, Operations.Node node) {
        Operation op = Operations.get(node.name()).orElseThrow(() -> Refusal.notYet(node.written()));
        return op.apply(e, node.operands().stream().map(this::eval).toList(), cx);
    }
}
