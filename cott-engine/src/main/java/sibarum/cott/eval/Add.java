package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** {@code a + b}: two whole numbers add as integers, and with a pair on either side it is the pair sum. Tables:
 * {@code tables/01-add-sub.md}, {@code tables/03-divide.md}, {@code tables/04-number-types.md}. */
final class Add implements Operation {

    @Override
    public String name() {
        return "+";
    }

    @Override
    public Set<NumberType> numberTypes() {
        return EnumSet.allOf(NumberType.class);
    }

    @Override
    public <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx) {
        Value<N> a = operands.get(0), b = operands.get(1);
        var l = cx.level();
        if (a instanceof Value.ZeroLog<N> || b instanceof Value.ZeroLog<N>) return ZeroLogs.add(a, b, false, cx);
        if (Zeros.involved(a, b) || Zeros.cancels(a, b, false, cx)) {
            Value<N> v = Zeros.add(a, b, false, cx);
            cx.rewrite("add", v);
            return v;
        }
        if (a instanceof Value.Log<N> || b instanceof Value.Log<N>) return Logs.add(a, b, false);
        Value<N> sum = a instanceof Value.Num<N>(N x) && b instanceof Value.Num<N>(N y)
                ? new Value.Num<>(l.add(x, y))
                : Ratios.plus(Ratios.pair(a, l), Ratios.pair(b, l), l);
        cx.rewrite("add", sum);
        return sum;
    }
}
