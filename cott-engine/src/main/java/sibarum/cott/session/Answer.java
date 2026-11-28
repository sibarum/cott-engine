package sibarum.cott.session;

import sibarum.cott.analysis.Analysis;
import sibarum.cott.notation.Expr;

import java.util.List;
import java.util.OptionalInt;

/** What one line of input answers with. */
public sealed interface Answer {

    /** A value or a function was defined: its name, its parameters (none for a value), and the definition as written. */
    record Defined(String name, List<String> params, Expr definition) implements Answer {
        public Defined {
            params = List.copyOf(params);
        }
    }

    /** An expression, and everything the engine says about it. */
    record Analyzed(Analysis analysis) implements Answer {}

    /** The line is not read, or not evaluated: why, in plain words, and where in the line when that is known. */
    record Refused(String reason, OptionalInt position) implements Answer {}
}
