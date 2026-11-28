package sibarum.cott.analysis;

import sibarum.cott.eval.Context;
import sibarum.cott.eval.Evaluator;
import sibarum.cott.notation.Expr;
import sibarum.cott.number.Level;
import sibarum.cott.number.NumberType;
import sibarum.cott.value.Value;

import java.util.List;

/** Evaluates a closed expression over one number type and says everything about the value. */
public final class Analyzer {

    private Analyzer() {}

    /**
     * The first form is the expression as the operations left it: every value written in place of what reached it, so
     * a bare number is as typed ({@code 0.50}), and {@code 1 + 2} is {@code 3}.
     */
    public static <N> Analysis analyze(Expr input, NumberType type, Level<N> level) {
        Context<N> cx = new Context<>(type, level, input);
        Value<N> value = new Evaluator<>(cx).eval(input);
        Rung rung = level.rounded() ? Rung.UP_TO_ERROR : Rung.EXACT;
        return new Analysis(input, value, rung,
                List.of(new Form("as written", cx.current(), rung)),
                List.of(),
                List.of(approximation(value, level, rung)),
                cx.steps());
    }

    private static <N> Approximation approximation(Value<N> value, Level<N> level, Rung rung) {
        return switch (value) {
            case Value.Num<N>(N n) -> new Approximation("decimal", level.write(n), level.approximate(n), 0, rung);
        };
    }
}
