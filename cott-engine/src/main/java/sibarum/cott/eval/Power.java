package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.Level;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * {@code a ^ n} for a whole {@code n ≥ 0}, written {@code ^} or as a superscript. A number to a power is that number
 * multiplied {@code n} times; a pair to a power is each side to that power, as cott-lean's {@code T.power} defines it,
 * never reduced. {@code T.power} takes natural exponents only, so a negative exponent is refused, and so is one that is
 * a pair or not whole. Where {@link Zeros} has a rule, {@code 0} or {@code ω} to a pair, or a zero order to a power, it
 * answers instead. Table: {@code tables/05-power.md}.
 */
final class Power implements Operation {

    @Override
    public String name() {
        return "^";
    }

    @Override
    public Set<NumberType> numberTypes() {
        return EnumSet.allOf(NumberType.class);
    }

    @Override
    public <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx) {
        Level<N> l = cx.level();
        Optional<Value<N>> zero = Zeros.power(operands.get(0), operands.get(1), cx);
        if (zero.isPresent()) {
            cx.rewrite("power", zero.get());
            return zero.get();
        }
        BigInteger n = exponent(operands.get(1), l);
        Value<N> power = switch (operands.get(0)) {
            case Value.Num<N>(N a) -> new Value.Num<>(raise(a, n, l));
            case Value.Pair<N>(N p, N q) -> new Value.Pair<>(raise(p, n, l), raise(q, n, l));
            case Value.Log<N> x -> throw new Unevaluated();
            case Value.ZeroLog<N> x0 -> throw new Unevaluated();
            case Value.ZeroOrder<N> z -> throw new IllegalStateException("a zero order's power is Zeros'");
            case Value.ZeroSum<N> zs -> throw new IllegalStateException("a zero order's power is Zeros'");
        };
        cx.rewrite("power", power);
        return power;
    }

    /** The exponent as a whole number, not negative; anything else is refused. */
    private static <N> BigInteger exponent(Value<N> e, Level<N> l) {
        if (!(e instanceof Value.Num<N>(N n))) throw new Unevaluated();
        if (!l.real(n)) throw new Unevaluated();
        BigDecimal exact = l.exact(n);
        if (exact.signum() < 0) throw new Unevaluated();
        try {
            return exact.toBigIntegerExact();
        } catch (ArithmeticException notWhole) {
            throw new Unevaluated();
        }
    }

    private static <N> N raise(N base, BigInteger n, Level<N> l) {
        return l.power(base, n).orElseThrow(() -> new IllegalStateException("a whole power the level does not have"));
    }
}
