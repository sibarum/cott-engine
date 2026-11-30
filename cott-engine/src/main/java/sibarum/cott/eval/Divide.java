package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * {@code a / b}: the pair {@code a/b}, never reduced, by zero as by anything else. It is {@code a} times the reciprocal
 * of {@code b}, so two whole numbers give the pair of them, {@code 1/0} is {@code ω} and {@code 0/0} is {@code 0ω}.
 * Table: {@code tables/03-divide.md}, {@code tables/04-number-types.md}.
 */
final class Divide implements Operation {

    @Override
    public String name() {
        return "/";
    }

    @Override
    public Set<NumberType> numberTypes() {
        return EnumSet.allOf(NumberType.class);
    }

    @Override
    public <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx) {
        var l = cx.level();
        if (operands.get(0) instanceof Value.ZeroLog<N> || operands.get(1) instanceof Value.ZeroLog<N>)
            return ZeroLogs.divide(operands.get(0), operands.get(1), cx);
        if (operands.get(0) instanceof Value.Log<N> || operands.get(1) instanceof Value.Log<N>)
            return Logs.divide(operands.get(0), operands.get(1), cx);
        Value<N> quotient = Ratios.divide(Ratios.pair(operands.get(0), l), Ratios.pair(operands.get(1), l), l);
        cx.rewrite("divide", quotient);
        return quotient;
    }
}
