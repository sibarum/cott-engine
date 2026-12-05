package sibarum.cott.notation;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Names in an expression, as written: which are free, and an expression with some of them replaced. Nothing here
 * evaluates or knows what a value is, so a substitution is exactly the tree with the replacements put in.
 *
 * <p>This is what applying a function is: {@code f(x) = x^2 + 1} applied to {@code sin(t)} is its body with {@code x}
 * bound to {@code sin(t)}, {@code sin(t)^2 + 1}. The calculator expands its inline functions the same way.
 */
public final class Substitution {

    private Substitution() {
    }

    /** {@code e} with each variable named in {@code actual} replaced by its expression, and nothing else touched. */
    public static Expr bind(Expr e, Map<String, Expr> actual) {
        return switch (e) {
            case Expr.Num n -> n;
            case Expr.Decimal d -> d;
            case Expr.Omega o -> o;
            case Expr.Named n -> n;
            case Expr.Under u -> u;
            case Expr.Var v -> actual.getOrDefault(v.name(), v);
            case Expr.Call c -> new Expr.Call(c.name(), c.args().stream().map(a -> bind(a, actual)).toList());
            case Expr.Neg n -> new Expr.Neg(bind(n.operand(), actual));
            case Expr.Add a -> new Expr.Add(bind(a.left(), actual), bind(a.right(), actual));
            case Expr.Sub s -> new Expr.Sub(bind(s.left(), actual), bind(s.right(), actual));
            case Expr.Mul m -> new Expr.Mul(bind(m.left(), actual), bind(m.right(), actual), m.implicit());
            case Expr.Div d -> new Expr.Div(bind(d.left(), actual), bind(d.right(), actual));
            case Expr.Mod d -> new Expr.Mod(bind(d.left(), actual), bind(d.right(), actual));
            case Expr.Pow p -> new Expr.Pow(bind(p.base(), actual), bind(p.exponent(), actual));
        };
    }

    /** The variables {@code e} names, in the order they are first written. */
    public static Set<String> free(Expr e) {
        Set<String> out = new LinkedHashSet<>();
        collect(e, out);
        return out;
    }

    private static void collect(Expr e, Set<String> out) {
        switch (e) {
            case Expr.Num n -> { }
            case Expr.Decimal d -> { }
            case Expr.Omega o -> { }
            case Expr.Named n -> { }
            case Expr.Under u -> { }
            case Expr.Var v -> out.add(v.name());
            case Expr.Call c -> c.args().forEach(a -> collect(a, out));
            case Expr.Neg n -> collect(n.operand(), out);
            case Expr.Add a -> {
                collect(a.left(), out);
                collect(a.right(), out);
            }
            case Expr.Sub s -> {
                collect(s.left(), out);
                collect(s.right(), out);
            }
            case Expr.Mul m -> {
                collect(m.left(), out);
                collect(m.right(), out);
            }
            case Expr.Div d -> {
                collect(d.left(), out);
                collect(d.right(), out);
            }
            case Expr.Mod d -> {
                collect(d.left(), out);
                collect(d.right(), out);
            }
            case Expr.Pow p -> {
                collect(p.base(), out);
                collect(p.exponent(), out);
            }
        }
    }
}
