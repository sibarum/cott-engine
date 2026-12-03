package sibarum.cott.eval;

import sibarum.cott.Lean;
import sibarum.cott.notation.Expr;
import sibarum.cott.number.Level;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

/**
 * The remainder of a pair and its walk ({@code CottLean/T/Remainder.lean}, {@code T/Split.lean}). {@code %} reads
 * the pair {@code (a, b)} itself, not its ratio, and splits {@code a} in two:
 *
 * <pre>
 * floor(a/b)  = ⌊a/b⌋              degree 0: the floor of p/q is the floor of its ray      floorQuot_split
 * mod(a, b)   = a − b·⌊a/b⌋        degree 1, b's sign: it carries the size                 mod_split
 * gcd(a, b)   (a, b) ↦ (b, a % b)  ends at (±k, 0), and |k| is the size                    euclid_size
 * </pre>
 *
 * Each is the other's residual, {@code a = b·⌊a/b⌋ + a % b} ({@code a_eq_floorQuot_mod}), so the answer keeps the other
 * beside it. A number {@code n} is the pair {@code n/1}; {@code mod} and {@code gcd} take a pair or two numbers. Where
 * {@code b = 0} there is no ratio and no remainder ({@code mod_eq_none_iff}): {@code floor} and {@code mod} are left as
 * written, and the walk stops. A complex value is left as written, and so is a {@code gcd} of anything but whole numbers.
 */
final class Remainders {

    private Remainders() {}

    /** {@code floor(x)}, kept beside it the remainder it forgets. */
    @Lean({"T.ZeroScale.OrderPair.floorQuot", "T.floorQuot_split", "T.a_eq_floorQuot_mod"})
    static <N> Value<N> floor(List<Value<N>> args, Context<N> cx) {
        if (args.size() != 1) throw new Refusal("floor takes one argument");
        Level<N> l = cx.level();
        Value.Pair<N> x = pair(args.getFirst(), l);
        BigInteger n = floorQuot(x.p(), x.q(), cx);
        cx.beside("remainder", cx.written(l.sub(x.p(), l.mul(x.q(), l.ofInteger(n)))));
        return new Value.Num<>(l.ofInteger(n));
    }

    /** {@code mod(a, b)} or {@code mod(a/b)}, kept beside it the floor it forgets. */
    @Lean({"T.ZeroScale.OrderPair.mod", "T.mod_split", "T.a_eq_floorQuot_mod"})
    static <N> Value<N> mod(List<Value<N>> args, Context<N> cx) {
        Level<N> l = cx.level();
        Value.Pair<N> x = operands("mod", args, l);
        BigInteger n = floorQuot(x.p(), x.q(), cx);
        cx.beside("floor", cx.written(l.ofInteger(n)));
        return new Value.Num<>(l.sub(x.p(), l.mul(x.q(), l.ofInteger(n))));
    }

    /**
     * {@code gcd(a, b)} or {@code gcd(a/b)}: Euclid's walk, each step written, to {@code (±k, 0)} on {@code ω}'s axis.
     * The answer is {@code |k|}, the size, and the pair the walk ends at is kept beside it.
     */
    @Lean({"T.ZeroScale.OrderPair.euclid", "T.ZeroScale.OrderPair.gcd_step", "T.euclid_size"})
    static <N> Value<N> gcd(List<Value<N>> args, boolean asPair, Context<N> cx) {
        Level<N> l = cx.level();
        Value.Pair<N> x = operands("gcd", args, l);
        BigInteger a = whole(x.p(), cx), b = whole(x.q(), cx);
        while (b.signum() != 0) {
            BigInteger r = a.subtract(b.multiply(floorDiv(a, b)));
            a = b;
            b = r;
            Expr at = asPair ? new Expr.Div(integer(a), integer(b)) : null;
            cx.rewrite("walk", new Expr.Call("gcd", asPair ? List.of(at) : List.of(integer(a), integer(b))));
        }
        cx.beside("walk ends", new Expr.Div(integer(a), integer(b)));
        Value<N> size = new Value.Num<>(l.ofInteger(a.abs()));
        cx.rewrite("gcd", size);
        return size;
    }

    // ----

    /** One pair, or two numbers as the pair {@code a/b}. */
    private static <N> Value.Pair<N> operands(String name, List<Value<N>> args, Level<N> l) {
        return switch (args.size()) {
            case 1 -> pair(args.getFirst(), l);
            case 2 -> {
                if (!(args.get(0) instanceof Value.Num<N>(N a)) || !(args.get(1) instanceof Value.Num<N>(N b)))
                    throw new Unevaluated();
                yield pair(new Value.Pair<>(a, b), l);
            }
            default -> throw new Refusal(name + " takes a pair or two numbers, " + name + "(a/b) or " + name + "(a, b)");
        };
    }

    /** A number {@code n} as {@code n/1}, a ratio pair as it is; real only. */
    private static <N> Value.Pair<N> pair(Value<N> v, Level<N> l) {
        Value.Pair<N> x = switch (v) {
            case Value.Num<N>(N n) -> new Value.Pair<>(n, l.one());
            case Value.Pair<N> p -> p;
            default -> throw new Unevaluated();
        };
        if (!l.real(x.p()) || !l.real(x.q())) throw new Unevaluated();
        return x;
    }

    /** {@code ⌊a/b⌋}, or left as written where {@code b = 0}. */
    private static <N> BigInteger floorQuot(N a, N b, Context<N> cx) {
        if (cx.level().signum(b) == 0) throw new Unevaluated();
        BigDecimal x = exact(a, cx), y = exact(b, cx);
        BigInteger q = x.divideToIntegralValue(y).toBigIntegerExact();
        BigDecimal r = x.subtract(y.multiply(new BigDecimal(q)));
        return r.signum() != 0 && r.signum() != y.signum() ? q.subtract(BigInteger.ONE) : q;
    }

    private static BigInteger floorDiv(BigInteger a, BigInteger b) {
        BigInteger[] qr = a.divideAndRemainder(b);
        return qr[1].signum() != 0 && qr[1].signum() != b.signum() ? qr[0].subtract(BigInteger.ONE) : qr[0];
    }

    /** A whole number exactly, or left as written. */
    private static <N> BigInteger whole(N n, Context<N> cx) {
        try {
            return exact(n, cx).toBigIntegerExact();
        } catch (ArithmeticException notWhole) {
            throw new Unevaluated();
        }
    }

    private static <N> BigDecimal exact(N n, Context<N> cx) {
        Level<N> l = cx.level();
        return cx.numberType() == NumberType.IEEE ? new BigDecimal(l.approximate(n)) : l.exact(n);
    }

    private static Expr integer(BigInteger n) {
        return n.signum() < 0 ? new Expr.Neg(new Expr.Num(n.negate())) : new Expr.Num(n);
    }
}
