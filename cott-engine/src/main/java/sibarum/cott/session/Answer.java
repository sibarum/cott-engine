package sibarum.cott.session;

import sibarum.cott.analysis.Analysis;
import sibarum.cott.notation.Expr;

import java.util.OptionalInt;

/** What one line of input answers with. */
public sealed interface Answer {

    /** A variable or a function was defined. */
    record Defined(String name, Expr definition) implements Answer {}

    /** An expression, and everything the engine says about it. */
    record Analyzed(Analysis analysis) implements Answer {}

    /** The line is not read, or not evaluated: why, in plain words, and where in the line when that is known. */
    record Refused(String reason, OptionalInt position) implements Answer {}
}
