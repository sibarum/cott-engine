package sibarum.cott.analysis;

import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Printer;
import sibarum.cott.number.IeeeLevel;

import java.util.Optional;

/** A coordinate: exact when the engine found it exactly, always with a double for drawing. */
public record Coordinate(Optional<Expr> exact, double approx, Rung rung) {

    /** As plain text: the exact form, or {@code ≈} and the double. */
    public String text() {
        return exact.map(Printer::print).orElse("≈" + IeeeLevel.display(approx));
    }
}
