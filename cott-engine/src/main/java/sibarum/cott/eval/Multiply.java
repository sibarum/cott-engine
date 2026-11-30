package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * {@code a × b}, however it is written: {@code ·}, {@code *}, {@code ×}, {@code ⋅}, or side by side, as {@code 2(3)}.
 * Table: {@code tables/02-multiply.md}, {@code tables/04-number-types.md}.
 */
final class Multiply implements Operation {

    @Override
    public String name() {
        return "*";
    }

    @Override
    public Set<NumberType> numberTypes() {
        return EnumSet.allOf(NumberType.class);
    }

    @Override
    public <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx) {
        Value<N> a = operands.get(0), b = operands.get(1);
        var l = cx.level();
        if (a instanceof Value.ZeroLog<N> || b instanceof Value.ZeroLog<N>) return ZeroLogs.multiply(a, b, cx);
        if (Zeros.involved(a, b)) {
            Value<N> product = Zeros.multiply(a, b, cx);
            cx.rewrite("multiply", product);
            return product;
        }
        if (a instanceof Value.Log<N> || b instanceof Value.Log<N>) return Logs.multiply(a, b, cx);
        Value<N> product = a instanceof Value.Num<N>(N x) && b instanceof Value.Num<N>(N y)
                ? new Value.Num<>(l.mul(x, y))
                : Ratios.times(Ratios.pair(a, l), Ratios.pair(b, l), l);
        cx.rewrite("multiply", product);
        return product;
    }
}
