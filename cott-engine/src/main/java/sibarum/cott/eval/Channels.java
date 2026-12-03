package sibarum.cott.eval;

import sibarum.cott.Lean;
import sibarum.cott.number.Level;
import sibarum.cott.value.Value;

/**
 * The maps of a pair's two hidden channels ({@code CottLean/T/Channels.lean}). A reading keeps one number of the two
 * in a pair; its hidden channel is what can change without changing it:
 *
 * <pre>
 * scale(k, x) = (k·p, k·q)        scaleBy: the ratio's channel, a coefficient; it keeps the ratio (Q_scaleBy)
 * shift(t, x) = (p + t, q + t)    shiftBy: D's channel, an offset along the diagonal; it keeps D = q − p (D_shiftBy)
 * </pre>
 *
 * Each works on the coordinates, not through the pair's {@code +} and {@code ·}: {@code scale(2, 3/1)} is {@code 6/2},
 * where {@code 2·(3/1)} is {@code 6/1}. A whole number {@code n} is the pair {@code n/1}, and the answer is always a
 * pair. {@code k} and {@code t} are numbers; anything else is left as written.
 */
@Lean({"scaleBy", "shiftBy", "Q_scaleBy", "D_shiftBy"})
final class Channels {

    private Channels() {}

    static <N> Value<N> apply(String name, Value<N> by, Value<N> x, Context<N> cx) {
        Level<N> l = cx.level();
        if (!(by instanceof Value.Num<N>(N k))) throw new Unevaluated();
        Value.Pair<N> pair = switch (x) {
            case Value.Num<N>(N n) -> new Value.Pair<>(n, l.one());
            case Value.Pair<N> p -> p;
            default -> throw new Unevaluated();
        };
        return switch (name) {
            case "scale" -> new Value.Pair<>(l.mul(k, pair.p()), l.mul(k, pair.q()));
            case "shift" -> new Value.Pair<>(l.add(pair.p(), k), l.add(pair.q(), k));
            default -> throw new IllegalArgumentException(name + " is not a channel");
        };
    }
}
