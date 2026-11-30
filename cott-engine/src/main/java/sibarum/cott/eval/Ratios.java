package sibarum.cott.eval;

import sibarum.cott.number.Level;
import sibarum.cott.value.Value;

/**
 * Arithmetic on the ratio pair, as cott-lean's {@code T} defines it ({@code CottLean/T/Basic.lean}), over any level:
 *
 * <pre>
 * a/b + c/d = (ad + bc)/bd     plus, cross-multiplying always
 * a/b · c/d = ac/bd            times
 * a/b ÷ c/d = ad/bc            times the reciprocal; reciprocal is total, so 0 and ω are each other's
 * −(a/b)    = (−a)/b           Neg
 * a/b − c/d = (ad − bc)/bd     T has no subtraction of its own; this is a/b + (−c/d), uncited
 * </pre>
 *
 * A whole number meeting a pair is {@code n/1}, Lean's {@code ratioInt}.
 */
final class Ratios {

    private Ratios() {}

    /** The value as a pair: itself, or a whole number {@code n} as {@code n/1}. */
    static <N> Value.Pair<N> pair(Value<N> v, Level<N> level) {
        return switch (v) {
            case Value.Num<N>(N n) -> new Value.Pair<>(n, level.one());
            case Value.Pair<N> p -> p;
            case Value.Log<N> x -> throw new Unevaluated();
            case Value.ZeroLog<N> x0 -> throw new Unevaluated();
            case Value.ZeroOrder<N> z -> throw new Unevaluated();
            case Value.ZeroSum<N> zs -> throw new Unevaluated();
        };
    }

    static <N> Value.Pair<N> plus(Value.Pair<N> x, Value.Pair<N> y, Level<N> l) {
        return new Value.Pair<>(l.add(l.mul(x.p(), y.q()), l.mul(y.p(), x.q())), l.mul(x.q(), y.q()));
    }

    static <N> Value.Pair<N> minus(Value.Pair<N> x, Value.Pair<N> y, Level<N> l) {
        return new Value.Pair<>(l.sub(l.mul(x.p(), y.q()), l.mul(y.p(), x.q())), l.mul(x.q(), y.q()));
    }

    static <N> Value.Pair<N> times(Value.Pair<N> x, Value.Pair<N> y, Level<N> l) {
        return new Value.Pair<>(l.mul(x.p(), y.p()), l.mul(x.q(), y.q()));
    }

    static <N> Value.Pair<N> divide(Value.Pair<N> x, Value.Pair<N> y, Level<N> l) {
        return new Value.Pair<>(l.mul(x.p(), y.q()), l.mul(x.q(), y.p()));
    }

    static <N> Value.Pair<N> neg(Value.Pair<N> x, Level<N> l) {
        return new Value.Pair<>(l.neg(x.p()), x.q());
    }
}
