package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Printer;

import java.math.BigInteger;
import java.util.Optional;

/**
 * What {@code e} is, set by {@code e = b}: the base of {@code e^t}, and the unit {@code cos}, {@code sin} and
 * {@code e^t} count turns in. A base is held by its turn unit, as cott-lean holds it ({@code T/Bases.lean}): {@code 1}
 * is a whole turn, {@code -1} a half turn and {@code i} a quarter turn. {@code 0} and {@code ω} are bases with no
 * turn. The classical {@code e} counts in radians, which need π, so a double has it and nothing exact does.
 */
public enum Base {

    ONE("1", 1), NEG_ONE("-1", 2), I("i", 4), ZERO("0", 0), OMEGA("ω", 0), E("e", 0);

    private final String written;
    /** One unit is {@code 1/perTurn} of a turn; 0 where the base has no turn, or counts in radians. */
    private final int perTurn;

    Base(String written, int perTurn) {
        this.written = written;
        this.perTurn = perTurn;
    }

    public String written() {
        return written;
    }

    /** How many units make a whole turn, or empty for {@code 0}, {@code ω} and radians. */
    Optional<BigInteger> perTurn() {
        return perTurn == 0 ? Optional.empty() : Optional.of(BigInteger.valueOf(perTurn));
    }

    /** The base {@code e = b} names, or refused where {@code b} names none. */
    public static Base of(Expr b) {
        return named(b).orElseThrow(() ->
                new Refusal("e = " + Printer.print(b) + " is not a base: a base is 1, -1, i, 0, ω or e"));
    }

    /** The base {@code b} names as written, or empty where it names none. */
    static Optional<Base> named(Expr b) {
        return Optional.ofNullable(switch (b) {
            case Expr.Num n when n.value().equals(BigInteger.ONE) -> ONE;
            case Expr.Num n when n.value().signum() == 0 -> ZERO;
            case Expr.Neg(Expr.Num n) when n.value().equals(BigInteger.ONE) -> NEG_ONE;
            case Expr.Named n when n.name().equals("i") -> I;
            case Expr.Named n when n.name().equals("e") -> E;
            case Expr.Omega o -> OMEGA;
            default -> null;
        });
    }
}
