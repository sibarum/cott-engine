package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * {@code a × b}, however it is written: {@code ·}, {@code *}, {@code ×}, {@code ⋅}, or side by side, as {@code 2(3)}.
 * Table: {@code tables/02-multiply.md}.
 */
final class Multiply implements Operation {

    @Override
    public String name() {
        return "*";
    }

    @Override
    public Set<NumberType> numberTypes() {
        return EnumSet.of(NumberType.INTEGER);
    }

    @Override
    public <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx) {
        Value<N> product = new Value.Num<>(
                cx.level().mul(Operation.number(operands.get(0)), Operation.number(operands.get(1))));
        cx.rewrite("multiply", product);
        return product;
    }
}
