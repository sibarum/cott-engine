package sibarum.cott.analysis;

import sibarum.cott.Lean;
import sibarum.cott.notation.Expr;
import sibarum.cott.value.LogTerm;
import sibarum.cott.value.LogTerm.Atom;
import sibarum.cott.value.LogTerm.Monomial;
import sibarum.cott.value.Rational;
import sibarum.cott.value.Value.Coordinate;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * What a logarithm's coordinate reads as. Each is a ratio of two reals kept as written ({@link LogTerm}), so:
 *
 * <ul>
 *   <li><b>written</b>, {@code ln|256|/ln|16|}: the coordinate itself. {@code ln|N|} is the natural logarithm of
 *       {@code N}, the point's squared norm, and {@code turn(3 + 4i)} the point's turn off the eighths.</li>
 *   <li><b>ratio</b>, the quotient by every non-zero multiple, exact where there is one: each {@code ln N} is written
 *       over a coprime basis of the integers in it, so {@code ln 256 : ln 16} is {@code 8 ln 2 : 4 ln 2}, ratio
 *       {@code 2}. Over {@code 0} it is {@code ω}, and {@code 0ω} for {@code 0 : 0}, as a pair's ratio is.</li>
 *   <li><b>decimal</b>, from the ratio where it is exact, and otherwise in doubles: none over {@code 0}.</li>
 * </ul>
 */
@Lean({"zeroRatio_arg"})
public final class LogReadings {

    private LogReadings() {}

    /** The ratio, exactly: empty where the top is not a rational multiple of the bottom. */
    sealed interface Ratio {
        record Of(Rational r) implements Ratio {}

        /** {@code a : 0}, {@code a} not {@code 0}. */
        record Omega() implements Ratio {}

        /** {@code 0 : 0}. */
        record ZeroOmega() implements Ratio {}
    }

    static Optional<Ratio> ratio(Coordinate c) {
        Basis basis = new Basis(c);
        LogTerm top = basis.expand(c.top()), bottom = basis.expand(c.bottom());
        if (bottom.isZero()) return Optional.of(top.isZero() ? new Ratio.ZeroOmega() : new Ratio.Omega());
        Map.Entry<Monomial, Rational> first = bottom.terms().entrySet().iterator().next();
        Rational r = top.terms().getOrDefault(first.getKey(), Rational.ZERO).div(first.getValue());
        return top.equals(bottom.times(r)) ? Optional.of(new Ratio.Of(r)) : Optional.empty();
    }

    /** The decimal, and whether it is exact. Empty over {@code 0}. */
    record Decimal(String digits, double value, boolean exact) {}

    static Optional<Decimal> decimal(Coordinate c, int digits) {
        Optional<Ratio> r = ratio(c);
        if (r.isPresent()) {
            if (!(r.get() instanceof Ratio.Of(Rational x))) return Optional.empty();
            Optional<BigDecimal> ends = x.terminating().filter(d -> d.precision() <= digits);
            if (ends.isPresent()) return Optional.of(new Decimal(plain(ends.get()), ends.get().doubleValue(), true));
            BigDecimal d = new BigDecimal(x.num()).divide(new BigDecimal(x.den()), new MathContext(digits));
            return Optional.of(new Decimal(plain(d), d.doubleValue(), false));
        }
        Basis basis = new Basis(c);
        double bottom = value(basis.expand(c.bottom())), top = value(basis.expand(c.top()));
        double v = top / bottom;
        if (!Double.isFinite(v)) return Optional.empty();
        BigDecimal d = new BigDecimal(v).round(new MathContext(Math.min(digits, 16)));
        return Optional.of(new Decimal(plain(d), v, false));
    }

    private static String plain(BigDecimal d) {
        return d.signum() == 0 ? "0" : d.stripTrailingZeros().toPlainString();
    }

    /**
     * {@code B}'s direction ({@code CottLean/T/ZeroAlgebra.lean}, {@code zeroRatio_arg}): {@code B}'s scale is
     * {@code ln q : ln p}, from {@code E(q, 0) / E(p, 0)}, and the point {@code E(q, 0) + i·E(p, 0) = −0·(ln q + i·ln p)}
     * turns by the turn of {@code ln q + i·ln p} and half a turn more, the {@code −} of {@code ln 0 = −ω}. It keeps the
     * quadrant the ratio loses. Exact on the axes and the diagonals, and otherwise {@code turn(ln q + ln p·i) + 1/2},
     * in {@code (−1/2, 1/2]}.
     */
    static Expr zeroRatioTurn(Coordinate scale) {
        Basis basis = new Basis(scale);
        LogTerm x = basis.expand(scale.top()), y = basis.expand(scale.bottom());
        double xv = value(x), yv = value(y);
        Rational t = null;
        if (x.isZero()) t = Rational.of(yv > 0 ? 1 : -1, 4);
        else if (y.isZero()) t = xv > 0 ? Rational.ZERO : Rational.of(1, 2);
        else if (x.equals(y)) t = Rational.of(xv > 0 ? 1 : -3, 8);
        else if (x.equals(y.neg())) t = Rational.of(xv > 0 ? -1 : 3, 8);
        Rational half = Rational.of(1, 2);
        if (t != null) {
            Rational turned = t.add(half);
            if (turned.add(half.neg()).signum() > 0) turned = turned.add(Rational.of(-1, 1));
            return number(turned, false);
        }
        Expr point = new Expr.Add(written(scale.top()), new Expr.Mul(written(scale.bottom()), new Expr.Named("i"), false));
        return new Expr.Add(new Expr.Call("turn", List.of(point)), number(half, false));
    }

    /** A turn: a rational one as a fraction, {@code 1/2}, and otherwise as written. */
    static Expr turn(LogTerm t) {
        if (t.terms().keySet().stream().allMatch(m -> m.atoms().isEmpty()))
            return number(t.terms().getOrDefault(Monomial.ONE, Rational.ZERO), false);
        return written(t);
    }

    /** The coordinate written {@code top/bottom}. */
    static Expr written(Coordinate c) {
        return new Expr.Div(written(c.top()), written(c.bottom()));
    }

    /** The ratio as a number: a whole number, a fraction, {@code ω} or {@code 0ω}. */
    static Expr written(Ratio r) {
        return switch (r) {
            case Ratio.Of(Rational x) -> number(x, false);
            case Ratio.Omega o -> new Expr.Omega();
            case Ratio.ZeroOmega z -> new Expr.Mul(Expr.Num.of(0), new Expr.Omega(), true);
        };
    }

    /** A sum of monomials, each its coefficient and its atoms side by side: {@code 3ln|4| - ln|9|}. */
    public static Expr written(LogTerm t) {
        Expr out = null;
        for (Map.Entry<Monomial, Rational> term : t.terms().entrySet()) {
            Rational c = term.getValue();
            boolean negative = c.signum() < 0 && out != null;
            Expr m = monomial(term.getKey(), negative ? c.neg() : c);
            out = out == null ? m : negative ? new Expr.Sub(out, m) : new Expr.Add(out, m);
        }
        return out == null ? Expr.Num.of(0) : out;
    }

    private static Expr monomial(Monomial m, Rational c) {
        if (m.atoms().isEmpty()) return number(c, true);
        boolean unit = c.equals(Rational.ONE) || c.equals(Rational.ONE.neg());
        Expr out = unit ? null : number(c, true);
        for (Atom a : m.atoms()) {
            // -1 is the sign on the first atom: -ln|16|ln|4|, not -(ln|16|ln|4|)
            Expr x = out == null && c.signum() < 0 ? new Expr.Neg(atom(a)) : atom(a);
            out = out == null ? x : new Expr.Mul(out, x, true);
        }
        return out;
    }

    private static Expr atom(Atom a) {
        return switch (a) {
            case Atom.Ln(BigDecimal n) -> new Expr.Call("ln|", List.of(decimal(n)));
            case Atom.Turn(BigDecimal p, BigDecimal q) -> new Expr.Call("turn", List.of(point(p, q)));
            case Atom.Pi pi -> new Expr.Named("pi");
        };
    }

    /** {@code q + p·i}, as a complex value is written: {@code 3 + 4i}, {@code -2i}. */
    private static Expr point(BigDecimal p, BigDecimal q) {
        Expr i = new Expr.Named("i");
        Expr imaginary = p.abs().compareTo(BigDecimal.ONE) == 0 ? i : new Expr.Mul(decimal(p.abs()), i, true);
        if (q.signum() == 0) return p.signum() < 0 ? new Expr.Neg(imaginary) : imaginary;
        return p.signum() < 0 ? new Expr.Sub(decimal(q), imaginary) : new Expr.Add(decimal(q), imaginary);
    }

    /** A rational: whole, a fraction with the sign on top, or, inside a coordinate, a decimal where it ends. */
    private static Expr number(Rational x, boolean decimal) {
        Rational a = x.signum() < 0 ? x.neg() : x;
        Expr top = x.signum() < 0 ? new Expr.Neg(new Expr.Num(a.num())) : new Expr.Num(a.num());
        if (a.whole()) return top;
        return a.terminating().filter(d -> decimal).<Expr>map(d -> decimal(x.signum() < 0 ? d.negate() : d))
                .orElse(new Expr.Div(top, new Expr.Num(a.den())));
    }

    private static Expr decimal(BigDecimal d) {
        Expr magnitude = d.abs().scale() <= 0 ? new Expr.Num(d.abs().toBigIntegerExact()) : new Expr.Decimal(d.abs());
        return d.signum() < 0 ? new Expr.Neg(magnitude) : magnitude;
    }

    /** A term in doubles: {@code ln}, the turn as {@code atan2/2π}, and {@code π}. */
    private static double value(LogTerm t) {
        double sum = 0;
        for (Map.Entry<Monomial, Rational> term : t.terms().entrySet()) {
            double product = term.getValue().toDouble();
            for (Atom a : term.getKey().atoms()) product *= switch (a) {
                case Atom.Ln(BigDecimal n) -> ln(n);
                case Atom.Turn(BigDecimal p, BigDecimal q) -> Math.atan2(p.doubleValue(), q.doubleValue()) / (2 * Math.PI);
                case Atom.Pi pi -> Math.PI;
            };
            sum += product;
        }
        return sum;
    }

    /** {@code ln n} for a positive decimal of any size. */
    private static double ln(BigDecimal n) {
        BigInteger unscaled = n.unscaledValue();
        int shift = Math.max(0, unscaled.bitLength() - 60);
        return Math.log(unscaled.shiftRight(shift).doubleValue()) + shift * Math.log(2) - n.scale() * Math.log(10);
    }

    /**
     * A coprime basis for the integers in a coordinate's {@code ln}s: each {@code ln N}, with {@code N = a/b}, is
     * {@code ln a − ln b}, and each of those a sum over the basis. Two {@code ln}s are rational multiples of each other
     * exactly when their numbers are powers of one number, which the basis shows.
     */
    private static final class Basis {
        private final List<BigInteger> elements;

        Basis(Coordinate c) {
            Set<BigInteger> numbers = new LinkedHashSet<>();
            for (LogTerm t : List.of(c.top(), c.bottom()))
                for (Monomial m : t.terms().keySet())
                    for (Atom a : m.atoms())
                        if (a instanceof Atom.Ln(BigDecimal n)) {
                            Rational r = Rational.of(n);
                            numbers.add(r.num());
                            numbers.add(r.den());
                        }
            numbers.remove(BigInteger.ONE);
            elements = coprime(new ArrayList<>(numbers));
        }

        /** Refines the numbers until no two share a factor; each number is then a product of powers of them. */
        private static List<BigInteger> coprime(List<BigInteger> in) {
            List<BigInteger> out = new ArrayList<>(in);
            boolean changed = true;
            while (changed) {
                changed = false;
                search:
                for (int a = 0; a < out.size(); a++)
                    for (int b = a + 1; b < out.size(); b++) {
                        BigInteger x = out.get(a), y = out.get(b), g = x.gcd(y);
                        if (g.equals(BigInteger.ONE)) continue;
                        Set<BigInteger> next = new LinkedHashSet<>(out);
                        next.remove(x);
                        next.remove(y);
                        for (BigInteger z : List.of(g, x.divide(g), y.divide(g))) if (!z.equals(BigInteger.ONE)) next.add(z);
                        out = new ArrayList<>(next);
                        changed = true;
                        break search;
                    }
            }
            return out;
        }

        /** {@code ln n} over the basis. */
        private LogTerm ln(BigInteger n) {
            LogTerm out = LogTerm.ZERO;
            for (BigInteger e : elements) {
                long k = 0;
                while (n.mod(e).signum() == 0) {
                    n = n.divide(e);
                    k++;
                }
                if (k > 0) out = out.plus(LogTerm.atom(new Atom.Ln(new BigDecimal(e))).times(Rational.of(k, 1)));
            }
            return out;
        }

        /** The term with each {@code ln} written over the basis. */
        LogTerm expand(LogTerm t) {
            Map<Atom, LogTerm> each = new HashMap<>();
            LogTerm out = LogTerm.ZERO;
            for (Map.Entry<Monomial, Rational> term : t.terms().entrySet()) {
                LogTerm product = LogTerm.constant(term.getValue());
                for (Atom a : term.getKey().atoms())
                    product = product.times(each.computeIfAbsent(a, x -> x instanceof Atom.Ln(BigDecimal n)
                            ? ln(Rational.of(n).num()).plus(ln(Rational.of(n).den()).neg())
                            : LogTerm.atom(x)));
                out = out.plus(product);
            }
            return out;
        }
    }
}
