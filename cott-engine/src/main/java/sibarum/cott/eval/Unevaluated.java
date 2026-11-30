package sibarum.cott.eval;

/**
 * An operation with no rule for its operands: it is not refused, it is left as written. The evaluator catches it
 * where it applies the operation, so the node stands unevaluated with its operands' values written in it, and the
 * line has no value, as a line with a free variable has none.
 */
final class Unevaluated extends RuntimeException {

    Unevaluated() {
        super(null, null, false, false);
    }
}
