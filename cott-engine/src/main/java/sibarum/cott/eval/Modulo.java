package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The remainder, {@code a % b}: {@link Remainders#mod} on the pair {@code (a, b)}, the floor kept beside it. It is
 * written as {@code ×} and {@code /} are, at their precedence and from the left, and {@code mod(a, b)} is the same
 * operation spelled as a call. Table: {@code tables/17-split.md}.
 */
final class Modulo implements Operation {

    @Override
    public String name() {
        return "%";
    }

    @Override
    public Set<NumberType> numberTypes() {
        return EnumSet.allOf(NumberType.class);
    }

    @Override
    public <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx) {
        Value<N> r = Remainders.mod(operands, cx);
        cx.rewrite("remainder", r);
        return r;
    }
}
