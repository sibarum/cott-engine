package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.value.Value;

import java.util.List;

/**
 * One operation of the engine, as {@code +}: one class, registered in {@link Operations}, with its own table of
 * tests. Anything not registered is refused.
 */
public interface Operation {

    /** The name it is reached by, as {@link Operations#node} names an expression: {@code "+"}, {@code "neg"}, … */
    String name();

    /**
     * The value of {@code node}, given its operands' values in order. {@code node} is the expression as written, for
     * the steps it records.
     */
    <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx);
}
