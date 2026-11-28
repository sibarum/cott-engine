package sibarum.cott.analysis;

import sibarum.cott.notation.Expr;
import sibarum.cott.value.Value;

import java.util.List;

/**
 * Everything the engine says about one expression. Every piece of mathematics in it is an {@link Expr} in ordinary
 * notation, for a front end to typeset; {@link sibarum.cott.notation.Printer} writes it as plain text.
 *
 * <p>{@link #forms} starts with the value as written. The graph and the citations join this record at the stages that
 * add them (see {@code docs/overhaul.md}).
 *
 * @param input          the expression as read
 * @param value          its value
 * @param rung           how much of the value the answer keeps
 * @param forms          exact ways of writing it, the first as written
 * @param projections    readings that keep part of it
 * @param approximations it in digits
 * @param steps          how the value was reached
 */
public record Analysis(Expr input, Value<?> value, Rung rung, List<Form> forms, List<Projection> projections,
                       List<Approximation> approximations, List<Step> steps) {

    public Analysis {
        forms = List.copyOf(forms);
        projections = List.copyOf(projections);
        approximations = List.copyOf(approximations);
        steps = List.copyOf(steps);
    }
}
