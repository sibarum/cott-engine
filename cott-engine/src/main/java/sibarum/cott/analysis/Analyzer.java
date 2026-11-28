package sibarum.cott.analysis;

import sibarum.cott.eval.Context;
import sibarum.cott.eval.Evaluator;
import sibarum.cott.notation.Expr;
import sibarum.cott.number.Level;
import sibarum.cott.value.Value;

import java.util.List;

/** Evaluates a closed expression over one level and says everything about the value. */
public final class Analyzer {

    private Analyzer() {}

    public static <N> Analysis analyze(Expr input, Level<N> level) {
        Context<N> cx = new Context<>(level);
        Value<N> value = new Evaluator<>(cx).eval(input);
        Rung rung = level.rounded() ? Rung.UP_TO_ERROR : Rung.EXACT;
        return new Analysis(input, value, rung,
                List.of(new Form("as written", input, rung)),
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
