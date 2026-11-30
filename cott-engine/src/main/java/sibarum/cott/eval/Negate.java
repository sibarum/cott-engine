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
 * {@code tables/01-add-sub.md}, {@code tables/04-number-types.md}.
 */
final class Negate implements Operation {

    @Override
    public String name() {
        return "neg";
    }

    @Override
    public Set<NumberType> numberTypes() {
        return EnumSet.allOf(NumberType.class);
    }

    @Override
    public <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx) {
        var l = cx.level();
        Value<N> negated = switch (operands.getFirst()) {
            case Value.Num<N>(N x) -> new Value.Num<>(l.neg(x));
            case Value.Pair<N> x -> Ratios.neg(x, l);
            case Value.Log<N> x -> Logs.neg(x);
            case Value.ZeroLog<N> x -> throw new Unevaluated();
            case Value.ZeroOrder<N> z -> Zeros.neg(z, l);
            case Value.ZeroSum<N> s -> Zeros.negate(s, l);
        };
        cx.rewrite("negate", negated);
        return negated;
    }
}
