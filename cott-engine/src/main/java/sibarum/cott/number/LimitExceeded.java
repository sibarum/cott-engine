package sibarum.cott.number;

/** A number past what its {@link SizeLimit} or its type allows: refused rather than rounded into a different value. */
public final class LimitExceeded extends RuntimeException {

    public LimitExceeded(String message) {
        super(message);
    }
}
