package sibarum.cott.analysis;

import sibarum.cott.notation.Expr;

/** A reading of the value that keeps only part of it, as its ray or its angle, and how much it keeps. */
public record Projection(String name, Expr math, Rung rung) {}
