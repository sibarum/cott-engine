package sibarum.cott.analysis;

import sibarum.cott.notation.Expr;

/** One step of an evaluation: the rule applied, and the expression before and after it. */
public record Step(String rule, Expr before, Expr after) {}
