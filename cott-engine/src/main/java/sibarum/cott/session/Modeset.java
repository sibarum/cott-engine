package sibarum.cott.session;

import sibarum.cott.eval.Cancellation;
import sibarum.cott.number.NumberType;
import sibarum.cott.number.SizeLimit;

import java.util.List;
import java.util.Optional;

/**
 * A family of settings, of which a session has exactly one {@link Mode} at a time. A front end can offer every
 * modeset without knowing any of them: one control per modeset, listing its {@link #modes()}.
 *
 * <p>The number type, its size limit, and what a cancellation leaves. A modeset comes back when an operation needs it.
 */
public enum Modeset {

    /** The numbers at the bottom of every value. */
    NUMBER_TYPE("Number type"),
    /** How large those numbers may be. */
    SIZE_LIMIT("Size limit"),
    /** What an exact cancellation leaves: {@code 0}, or the residual {@code 0·x}. */
    CANCELLATION("Cancellation");

    private final String label;

    Modeset(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Every mode of this modeset, in the order they are offered. */
    public List<Mode> modes() {
        return switch (this) {
            case NUMBER_TYPE -> List.of(NumberType.values());
            case SIZE_LIMIT -> List.of(SizeLimit.values());
            case CANCELLATION -> List.of(Cancellation.values());
        };
    }

    /** The mode a new session starts in. */
    public Mode initial() {
        return switch (this) {
            case NUMBER_TYPE -> NumberType.INTEGER;
            case SIZE_LIMIT -> SizeLimit.MEDIUM;
            case CANCELLATION -> Cancellation.ERASE;
        };
    }

    public Optional<Mode> mode(String key) {
        return modes().stream().filter(m -> m.key().equals(key)).findFirst();
    }
}
