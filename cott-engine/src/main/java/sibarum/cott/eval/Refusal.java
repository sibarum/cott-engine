package sibarum.cott.eval;

/** A line the engine does not evaluate, in plain words. The session answers it as {@code Answer.Refused}. */
public final class Refusal extends RuntimeException {

    public Refusal(String reason) {
        super(reason);
    }
}
