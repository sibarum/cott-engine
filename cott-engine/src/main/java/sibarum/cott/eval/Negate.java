package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * A sign, {@code −a}. On a number, as {@code -3}, it is how a negative number is written, and the rewrite records no
 * step; where it changes what is written, as {@code --3 → 3} or {@code -0 → 0}, it does. Table:
 * {@code tables/01-add-sub.md}.
 */
final class Negate implements Operation {

    @Override
    public String name() {
        return "neg";
    }

    @Override
    public Set<NumberType> numberTypes() {
        return EnumSet.of(NumberType.INTEGER);
    }

    @Override
    public <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx) {
        Value<N> negated = new Value.Num<>(cx.level().neg(Operation.number(operands.getFirst())));
        cx.rewrite("negate", negated);
        return negated;
    }
}
