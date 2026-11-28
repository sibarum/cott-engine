package sibarum.cott.session;

import sibarum.cott.analysis.Analyzer;
import sibarum.cott.eval.Refusal;
import sibarum.cott.notation.Parser;
import sibarum.cott.notation.Statement;
import sibarum.cott.notation.SyntaxException;
import sibarum.cott.number.LimitExceeded;
import sibarum.cott.number.NumberType;
import sibarum.cott.number.SizeLimit;

import java.util.EnumMap;
import java.util.Map;
import java.util.OptionalInt;

/**
 * The engine's front door: one line in, one {@link Answer} out. A session is in one {@link Mode} of each
 * {@link Modeset} at a time, starting in each modeset's initial mode.
 *
 * <p>Nothing typed makes it throw: a line it cannot read or evaluate is {@link Answer.Refused}.
 */
public final class Session {

    private final Map<Modeset, Mode> modes = new EnumMap<>(Modeset.class);

    public Session() {
        for (Modeset m : Modeset.values()) modes.put(m, m.initial());
    }

    /** A session in these modes, and in the initial mode of every modeset not named. */
    public Session(Mode... modes) {
        this();
        for (Mode m : modes) set(m);
    }

    public Mode mode(Modeset modeset) {
        return modes.get(modeset);
    }

    /** Puts the session in a mode, in place of the current mode of the same modeset. */
    public void set(Mode mode) {
        modes.put(mode.modeset(), mode);
    }

    public NumberType numberType() {
        return (NumberType) modes.get(Modeset.NUMBER_TYPE);
    }

    public SizeLimit sizeLimit() {
        return (SizeLimit) modes.get(Modeset.SIZE_LIMIT);
    }

    public Answer enter(String line) {
        try {
            return switch (new Parser().statement(line)) {
                case Statement.Expression e -> new Answer.Analyzed(Analyzer.analyze(e.expr(), numberType(), numberType().level(sizeLimit())));
                case Statement.Assign a -> refused("definitions are not in the engine yet");
                case Statement.Define d -> refused("functions are not in the engine yet");
                case Statement.Equation q -> refused("equations are not in the engine yet");
            };
        } catch (SyntaxException e) {
            return new Answer.Refused(e.reason(), OptionalInt.of(e.position()));
        } catch (Refusal | LimitExceeded e) {
            return refused(e.getMessage());
        }
    }

    private static Answer refused(String reason) {
        return new Answer.Refused(reason, OptionalInt.empty());
    }
}
