package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Statement;

import java.util.Map;

/**
 * What a session has defined: values ({@code a = 3}) and functions ({@code f(x) = x^2 + 1}), each kept as written and
 * put in where it is used.
 */
public record Definitions(Map<String, Expr> values, Map<String, Statement.Define> functions) {

    public static final Definitions NONE = new Definitions(Map.of(), Map.of());

    public Definitions {
        values = Map.copyOf(values);
        functions = Map.copyOf(functions);
    }
}
