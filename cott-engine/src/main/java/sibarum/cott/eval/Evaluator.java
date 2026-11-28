package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Printer;
import sibarum.cott.value.Value;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates a closed expression over one number type. A literal is a number of the type; anything else is the
 * {@link Operation} its {@link Operations#node node} names, applied to its operands' values, innermost first and left
 * to right. An operation that has not been built, or not over this number type, is refused.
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
            // ω is the pair 1/0 (Lean's T(1,0)), over the number types / is built in
            case Expr.Omega o -> {
                if (!Operations.get("/").orElseThrow().numberTypes().contains(cx.numberType()))
                    throw Refusal.notYet("ω over " + cx.numberType().label());
                yield new Value.Pair<>(cx.level().one(), cx.level().zero());
            }
            case Expr.Named n -> throw Refusal.notYet(n.name());
            case Expr.Var v -> throw new Refusal("'" + v.name() + "' is a variable, and variables are not in the engine yet");
            default -> apply(e, Operations.node(e).orElseThrow());
        };
    }

    private Value<N> apply(Expr e, Operations.Node node) {
        Operation op = Operations.get(node.name()).orElseThrow(() -> Refusal.notYet(node.written()));
        if (!op.numberTypes().contains(cx.numberType()))
            throw Refusal.notYet(node.written() + " over " + cx.numberType().label());
        List<Value<N>> operands = new ArrayList<>();
        for (int i = 0; i < node.operands().size(); i++) {
            cx.enter(i);
            try {
                operands.add(eval(node.operands().get(i)));
            } finally {
                cx.leave();
            }
        }
        return op.apply(e, operands, cx);
    }
}
