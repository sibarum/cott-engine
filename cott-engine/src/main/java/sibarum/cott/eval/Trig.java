package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.GaussianLevel;
import sibarum.cott.number.Level;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * {@code cos(t)}, {@code sin(t)} and {@code e^t}, with {@code t} counted in the base's unit. Over Integer and Decimal
 * they are cott-lean's {@code cosTurn} and {@code sinTurn} ({@code CottLean/T/RationalTrig.lean}), from integers alone:
 * the turn is halved and split into quarter turns ({@code quarterSplit}), the rest is dialed down the mediant tree
 * from {@code (0, ω)} ({@code dial}, each comparison {@code turnLt} by the winding count of a power, {@code powWind}),
 * the upper end is turned by {@code ω} for odd quarter turns, and the pair {@code (p, q)} that gives is squared
 * ({@code rotCos}, {@code rotSin}). The answer is unreduced: {@code (q² − p²)/N}, {@code 2pq/N}, and for {@code e^t}
 * {@code (q² − p² + 2pqi)/N}, with {@code N = p² + q²}. It is exact where the descent lands on the target, at a
 * quarter turn, and otherwise near it, up to error: the descent stops once the bracket is narrower than the number
 * type's digits, or before a number of the answer would pass its size limit. Over IEEE they are {@link StrictMath}'s.
 * Table: {@code tables/09-trig.md}.
 */
final class Trig {

    private Trig() {}

    /** The largest bottom a turn may have: each comparison raises a pair to eight times it. */
    static final int MAX_BOTTOM = 2000;
    private static final int MAX_STEPS = 4096;

    /** A pair of cott-lean's {@code T}: {@code ⊕} adds the parts, {@code ⊗} is the Gaussian product. */
    private record T(BigInteger p, BigInteger q) {
        static final T ZERO = new T(BigInteger.ZERO, BigInteger.ONE);
        static final T OMEGA = new T(BigInteger.ONE, BigInteger.ZERO);

        T oplus(T y) {
            return new T(p.add(y.p), q.add(y.q));
        }

        T otimes(T y) {
            return new T(p.multiply(y.q).add(q.multiply(y.p)), q.multiply(y.q).subtract(p.multiply(y.p)));
        }

        BigInteger norm() {
            return p.multiply(p).add(q.multiply(q));
        }
    }

    private record Wound(T power, long winding) {}

    /** {@code (x^b, winding x b)} by squaring: {@code powWindAux}. */
    private static Wound powWind(T x, long b) {
        if (b == 0) return new Wound(T.ZERO, 0);
        Wound r = powWind(x, b / 2);
        T y = r.power.otimes(r.power);
        long w = 2 * r.winding + (r.power.p.signum() < 0 || (r.power.p.signum() == 0 && r.power.q.signum() < 0) ? 1 : 0);
        if (b % 2 == 0) return new Wound(y, w);
        T yx = y.otimes(x);
        return new Wound(yx, w + (y.p.signum() < 0 && yx.p.signum() >= 0 ? 1 : 0));
    }

    /** {@code turn x < a/b}: {@code turnLt}. */
    private static boolean turnLt(T x, BigInteger a, long b) {
        return BigInteger.valueOf(powWind(x, b).winding).compareTo(a) < 0;
    }

    /** The descent's result: the pair to square, and whether it is exactly the target. */
    private record Spin(T pair, boolean exact) {}

    /**
     * {@code spinTurn a b}, dialed until it lands, the bracket is narrower than {@code digits}, the next pair would not
     * be held by {@code holds}, or {@link #MAX_STEPS}.
     */
    private static <N> Spin spinTurn(BigInteger a, BigInteger b, Level<N> l) {
        BigInteger twoB = b.shiftLeft(1);
        BigInteger fourAm1 = a.shiftLeft(2).subtract(BigInteger.ONE);
        BigInteger k = floorDiv(fourAm1, twoB);
        BigInteger c = fourAm1.subtract(k.multiply(twoB)).add(BigInteger.ONE);
        long denominator = twoB.shiftLeft(2).longValueExact(); // 4·(2b)
        T low = T.ZERO, high = T.OMEGA;
        boolean exact;
        BigInteger c8 = c.shiftLeft(3), d = BigInteger.valueOf(denominator);
        if (c.shiftLeft(2).equals(d)) exact = true; // a quarter turn: ω already
        else if (c8.equals(d)) {
            exact = true;
            T m = low.oplus(high);
            if (turnLt(m, c, denominator)) low = m;
            else high = m;
        } else {
            exact = false;
            BigInteger width = BigInteger.TEN.pow(2 * l.digits() + 2);
            for (int n = 0; n < MAX_STEPS && low.norm().multiply(high.norm()).compareTo(width) < 0; n++) {
                T m = low.oplus(high);
                boolean past = turnLt(m, c, denominator);
                if (!past && !l.holds(m.norm())) break;
                if (past) low = m;
                else high = m;
            }
        }
        T pair = k.testBit(0) ? high.otimes(T.OMEGA) : high;
        return new Spin(pair, exact);
    }

    private static BigInteger floorDiv(BigInteger x, BigInteger y) {
        BigInteger[] qr = x.divideAndRemainder(y);
        return qr[1].signum() < 0 ? qr[0].subtract(BigInteger.ONE) : qr[0];
    }

    /** {@code name(t)}, {@code name} one of {@code cos}, {@code sin} and {@code exp}, for {@code e^t}. */
    static <N> Value<N> apply(String name, Value<N> t, Context<N> cx) {
        Level<N> l = cx.level();
        Base base = cx.base();
        if (cx.numberType() == NumberType.IEEE) return doubles(name, t, base, cx);
        if (base == Base.E) throw new Refusal("radians need π; IEEE 64-bit counts in them (e = e)");
        BigInteger perTurn = base.perTurn().orElseThrow(() -> new Refusal("e = " + base.written() + " has no turn"));
        BigInteger[] turn = turn(t, l);
        BigInteger a = turn[0], b = turn[1].multiply(perTurn);
        if (b.compareTo(BigInteger.valueOf(MAX_BOTTOM)) > 0)
            throw new Refusal("a turn whose bottom is at most " + MAX_BOTTOM + " in its base's unit, and this one's is " + b);
        Spin spin = spinTurn(a, b, l);
        if (!spin.exact) cx.approximated();
        BigInteger p = spin.pair.p, q = spin.pair.q;
        N cos = l.ofInteger(q.multiply(q).subtract(p.multiply(p))), sin = l.ofInteger(p.multiply(q).shiftLeft(1));
        N norm = l.ofInteger(spin.pair.norm());
        return switch (name) {
            case "cos" -> new Value.Pair<>(cos, norm);
            case "sin" -> new Value.Pair<>(sin, norm);
            default -> new Value.Pair<>(complex(cos, sin, l), norm);
        };
    }

    /** {@code cos + sin·i}, over the complex pairs a line with {@code e^t} is evaluated in. */
    @SuppressWarnings("unchecked")
    private static <N> N complex(N cos, N sin, Level<N> l) {
        GaussianLevel<?> g = (GaussianLevel<?>) l;
        return l.add(cos, l.mul(sin, (N) g.i()));
    }

    /** The turn {@code a/b} the value writes, {@code b > 0}: a number {@code n} is {@code n/1}, a decimal its fraction. */
    private static <N> BigInteger[] turn(Value<N> t, Level<N> l) {
        return switch (t) {
            case Value.Num<N>(N n) -> {
                if (!l.real(n)) throw new Refusal("a turn with i in it is not in the engine yet");
                yield fraction(l.exact(n));
            }
            case Value.Log<N> x -> throw Refusal.notYet("a turn that is a logarithm");
            case Value.ZeroOrder<N> z -> throw new Unevaluated();
            case Value.Pair<N>(N p, N q) -> {
                if (!l.real(p) || !l.real(q)) throw new Refusal("a turn with i in it is not in the engine yet");
                BigInteger[] top = fraction(l.exact(p)), bottom = fraction(l.exact(q));
                BigInteger b = top[1].multiply(bottom[0]);
                if (b.signum() == 0) throw new Refusal("a turn over 0 is not a turn");
                if (b.signum() < 0) throw new Refusal("cos and sin take a turn a/b with b > 0, as cott-lean's do");
                yield new BigInteger[]{top[0].multiply(bottom[1]), b};
            }
        };
    }

    private static BigInteger[] fraction(BigDecimal d) {
        if (d.scale() <= 0) return new BigInteger[]{d.toBigIntegerExact(), BigInteger.ONE};
        return new BigInteger[]{d.unscaledValue(), BigInteger.TEN.pow(d.scale())};
    }

    /** In doubles: radians with {@code e = e}, otherwise {@code 2π} to a turn. */
    @SuppressWarnings("unchecked")
    private static <N> Value<N> doubles(String name, Value<N> t, Base base, Context<N> cx) {
        Level<N> l = cx.level();
        double x = switch (t) {
            case Value.Num<N>(N n) -> {
                if (!l.real(n)) throw new Refusal("a turn with i in it is not in the engine yet");
                yield l.approximate(n);
            }
            case Value.Log<N> log -> throw Refusal.notYet("a turn that is a logarithm");
            case Value.ZeroOrder<N> z -> throw new Unevaluated();
            case Value.Pair<N>(N p, N q) -> {
                if (!l.real(p) || !l.real(q)) throw new Refusal("a turn with i in it is not in the engine yet");
                if (l.approximate(q) == 0) throw new Refusal("a turn over 0 is not a turn");
                yield l.approximate(p) / l.approximate(q);
            }
        };
        if (base == Base.E && name.equals("exp")) return new Value.Num<>(number(StrictMath.exp(x), l));
        double radians;
        if (base == Base.E) radians = x;
        else radians = 2 * Math.PI * x / base.perTurn()
                .orElseThrow(() -> new Refusal("e = " + base.written() + " has no turn")).doubleValue();
        double cos = StrictMath.cos(radians), sin = StrictMath.sin(radians);
        return switch (name) {
            case "cos" -> new Value.Num<>(number(cos, l));
            case "sin" -> new Value.Num<>(number(sin, l));
            default -> new Value.Num<>(complex(number(cos, l), number(sin, l), l));
        };
    }

    private static <N> N number(double d, Level<N> l) {
        if (!Double.isFinite(d)) throw new sibarum.cott.number.LimitExceeded("a result past the largest double");
        return l.ofDecimal(new BigDecimal(d)).orElseThrow();
    }

    /** Whether the expression is {@code e^t}. */
    static boolean isExp(Expr e) {
        return e instanceof Expr.Pow p && p.base() instanceof Expr.Named n && n.name().equals("e");
    }
}
