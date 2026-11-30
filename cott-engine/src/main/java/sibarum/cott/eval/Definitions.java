package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Statement;

import java.util.Map;
import java.util.Optional;

/**
 * What a session has defined: values ({@code a = 3}) and functions ({@code f(x) = x^2 + 1}), each kept as written and
 * put in where it is used, the base {@code e = b} sets, where it has been set, and what a cancellation leaves.
 */
public record Definitions(Map<String, Expr> values, Map<String, Statement.Define> functions, Optional<Base> base,
                          Cancellation cancellation) {

    public static final Definitions NONE = new Definitions(Map.of(), Map.of(), Optional.empty());

    public Definitions(Map<String, Expr> values, Map<String, Statement.Define> functions, Optional<Base> base) {
        this(values, functions, base, Cancellation.ERASE);
    }

    public Definitions {
        values = Map.copyOf(values);
        functions = Map.copyOf(functions);
    }

    public Definitions(Map<String, Expr> values, Map<String, Statement.Define> functions) {
        this(values, functions, Optional.empty());
    }
}
