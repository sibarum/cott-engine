package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** {@code a + b}. Table: {@code tables/01-add-sub.md}. */
final class Add implements Operation {

    @Override
    public String name() {
        return "+";
    }

    @Override
    public Set<NumberType> numberTypes() {
        return EnumSet.of(NumberType.INTEGER);
    }

    @Override
    public <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx) {
        Value<N> sum = new Value.Num<>(cx.level().add(Operation.number(operands.get(0)), Operation.number(operands.get(1))));
        cx.rewrite("add", sum);
        return sum;
    }
}
