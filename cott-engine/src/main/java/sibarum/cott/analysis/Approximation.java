package sibarum.cott.analysis;

/**
 * The value in digits, as {@code "decimal"}. {@link #rung} says how near {@link #digits} is to the value; {@link #re}
 * and {@link #im} are the nearest doubles, for drawing.
 */
public record Approximation(String name, String digits, double re, double im, Rung rung) {}
