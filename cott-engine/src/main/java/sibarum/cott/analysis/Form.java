package sibarum.cott.analysis;

import sibarum.cott.notation.Expr;

/** An exact way of writing the value, as {@code "as written"} or {@code "lowest terms"}, and how much of it it keeps. */
public record Form(String name, Expr math, Rung rung) {}
