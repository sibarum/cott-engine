package sibarum.cott.eval;

import sibarum.cott.Lean;
import sibarum.cott.session.Mode;
import sibarum.cott.session.Modeset;

/**
 * What an exact cancellation leaves: the switch between erasing and tracking what cancelled.
 *
 * <ul>
 *   <li>{@link #ERASE}: {@code x − x} is {@code 0}, as every stage before 13 has it.</li>
 *   <li>{@link #KEEP}: {@code x − x} is the residual {@code 0·x}, one order up with {@code x} kept, cott-lean's
 *       {@code add_neg_self} and {@code cancel_eq} ({@code CottLean/T/Residual.lean}). Only where both sides are
 *       well formed, neither coordinate {@code 0} ({@code WF}, {@code T/ResidualProjection.lean}), so {@code 0 − 0}
 *       is {@code 0} and {@code ω − ω} is {@code 0/0} in either.</li>
 * </ul>
 */
public enum Cancellation implements Mode {

    ERASE("Erase", "erase"),
    KEEP("Keep the residual", "keep");

    private final String label;
    private final String key;

    Cancellation(String label, String key) {
        this.label = label;
        this.key = key;
    }

    @Override
    public Modeset modeset() {
        return Modeset.CANCELLATION;
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public String key() {
        return key;
    }
}
