package sibarum.cott.eval;

import sibarum.cott.notation.Expr;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.List;
import java.util.Set;

/**
 * One operation of the engine, as {@code +}: one class, registered in {@link Operations}, with its own table of
 * tests. Anything not registered is left as written, and so is a registered one over a number type it is not tested in.
 */
public interface Operation {

    /** The name it is reached by, as {@link Operations#node} names an expression: {@code "+"}, {@code "neg"}, … */
    String name();

    /** The number types its table has been run in. Over any other it is refused. */
    Set<NumberType> numberTypes();

    /**
     * The value of {@code node}, given its operands' values in order. {@code node} is the expression as written. The
     * operation records its own steps, with {@link Context#rewrite}.
     */
    <N> Value<N> apply(Expr node, List<Value<N>> operands, Context<N> cx);
}
