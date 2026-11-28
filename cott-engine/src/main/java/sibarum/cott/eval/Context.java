package sibarum.cott.eval;

import sibarum.cott.analysis.Step;
import sibarum.cott.notation.Expr;
import sibarum.cott.number.Level;

import java.util.ArrayList;
import java.util.List;

/** What an operation works with: the number type's level, and the steps taken so far. One per evaluation. */
public final class Context<N> {

    private final Level<N> level;
    private final List<Step> steps = new ArrayList<>();

    public Context(Level<N> level) {
        this.level = level;
    }

    public Level<N> level() {
        return level;
    }

    /** Records one step, in the order taken. */
    public void step(String rule, Expr before, Expr after) {
        steps.add(new Step(rule, before, after));
    }

    public List<Step> steps() {
        return List.copyOf(steps);
    }
}
