package sibarum.cott.eval;

/** A line the engine does not evaluate, in plain words. The session answers it as {@code Answer.Refused}. */
public final class Refusal extends RuntimeException {

    public Refusal(String reason) {
        super(reason);
    }

    /** What has not been built yet: {@code "+ is not in the engine yet"}. */
    public static Refusal notYet(String what) {
        return new Refusal(what + " is not in the engine yet");
    }
}
