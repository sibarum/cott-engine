package sibarum.cott.analysis;

import sibarum.cott.notation.Expr;
import sibarum.cott.value.Value;

import java.util.List;
import java.util.Optional;

/**
 * Everything the engine says about one expression. Every piece of mathematics in it is an {@link Expr} in ordinary
 * notation, for a front end to typeset; {@link sibarum.cott.notation.Printer} writes it as plain text.
 *
 * <p>{@link #forms} starts with the value as written. The citations join this record at the stage that adds them (see
 * {@code docs/overhaul.md}).
 *
 * @param input          the expression as read
 * @param value          its value; empty while a variable is still free
 * @param rung           how much of the value the answer keeps
 * @param forms          exact ways of writing it, the first as written
 * @param projections    readings that keep part of it
 * @param approximations it in digits
 * @param steps          how the value was reached
 * @param graph          its graph's features, when exactly one variable is free and the engine can find them
 */
public record Analysis(Expr input, Optional<Value<?>> value, Rung rung, List<Form> forms, List<Projection> projections,
                       List<Approximation> approximations, List<Step> steps, Optional<Graph> graph) {

    public Analysis {
        forms = List.copyOf(forms);
        projections = List.copyOf(projections);
        approximations = List.copyOf(approximations);
        steps = List.copyOf(steps);
    }
}
