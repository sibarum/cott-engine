package sibarum.cott.notation;

import java.util.stream.Collectors;

/**
 * Writes an expression back in the universal notation, with the fewest parentheses that read back as the
 * same tree. A product written by juxtaposition is printed that way where it reads back unambiguously.
 */
public final class Printer {

    private Printer() {}

    private static final int SUM = 1, PRODUCT = 2, SIGN = 3, POWER = 4, ATOM = 5;

    public static String print(Expr e) {
        return switch (e) {
            case Expr.Num n -> n.value().toString();
            case Expr.Decimal d -> d.value().toPlainString();
            case Expr.Omega o -> "ω";
            case Expr.Under u -> "_" + print(u.number());
            case Expr.Named n -> n.name().equals("pi") ? "π" : n.name();
            case Expr.Var v -> v.name();
            // a square root, written only in a graph, never read: √8
            case Expr.Call c when c.name().equals("√") && c.args().size() == 1 -> "√" + wrap(c.args().getFirst(), ATOM);
            // log_b(z), read as the call log_ of the base and the argument
            case Expr.Call c when c.name().equals("log_") && c.args().size() == 2 ->
                    "log_" + subscript(c.args().getFirst()) + "(" + print(c.args().get(1)) + ")";
            // the natural logarithm inside a logarithm's coordinate, written only in an answer, never read: ln|25|
            case Expr.Call c when c.name().equals("ln|") && c.args().size() == 1 -> "ln|" + print(c.args().getFirst()) + "|";
            case Expr.Call c -> c.name() + c.args().stream().map(Printer::print).collect(Collectors.joining(", ", "(", ")"));
            case Expr.Neg n -> "-" + wrap(n.operand(), SIGN);
            case Expr.Add a -> wrap(a.left(), SUM) + " + " + wrap(a.right(), PRODUCT);
            case Expr.Sub s -> wrap(s.left(), SUM) + " - " + wrap(s.right(), PRODUCT);
            case Expr.Div d -> wrap(d.left(), PRODUCT) + "/" + factor(d.right());
            case Expr.Mod m -> wrap(m.left(), PRODUCT) + " % " + factor(m.right());
            case Expr.Mul m -> {
                String left = wrap(m.left(), PRODUCT);
                String right = factor(m.right());
                boolean juxtapose = m.implicit() && !Character.isDigit(right.charAt(0))
                        && !(m.right() instanceof Expr.Var && m.left() instanceof Expr.Var);
                // (1/2)(2/3) keeps its bracket: 1/2(2/3) reads as one over a product
                if (juxtapose && m.left() instanceof Expr.Div) left = "(" + left + ")";
                yield juxtapose ? left + right : left + "·" + right;
            }
            case Expr.Pow p -> wrap(p.base(), ATOM) + "^" + wrap(p.exponent(), SIGN);
        };
    }

    /** {@code log}'s base: a number, a name or {@code ω} as it is, a negative number after its sign, else bracketed. */
    private static String subscript(Expr b) {
        return switch (b) {
            case Expr.Num n -> print(n);
            case Expr.Decimal d -> print(d);
            case Expr.Omega o -> print(o);
            case Expr.Named n -> print(n);
            case Expr.Var v -> print(v);
            case Expr.Neg(Expr.Num n) -> "-" + print(n);
            case Expr.Neg(Expr.Decimal d) -> "-" + print(d);
            default -> "(" + print(b) + ")";
        };
    }

    /** The right operand of a product or quotient: a sign is parenthesized, as in {@code 2(-3)}. */
    private static String factor(Expr e) {
        return precedence(e) <= SIGN ? "(" + print(e) + ")" : print(e);
    }

    private static String wrap(Expr e, int atLeast) {
        return precedence(e) < atLeast ? "(" + print(e) + ")" : print(e);
    }

    private static int precedence(Expr e) {
        return switch (e) {
            case Expr.Add a -> SUM;
            case Expr.Sub s -> SUM;
            case Expr.Mul m -> PRODUCT;
            case Expr.Div d -> PRODUCT;
            case Expr.Mod m -> PRODUCT;
            case Expr.Neg n -> SIGN;
            case Expr.Pow p -> POWER;
            case Expr.Num n -> ATOM;
            case Expr.Decimal d -> ATOM;
            case Expr.Omega o -> ATOM;
            case Expr.Named n -> ATOM;
            case Expr.Under u -> ATOM;
            case Expr.Var v -> ATOM;
            case Expr.Call c -> ATOM;
        };
    }
}
