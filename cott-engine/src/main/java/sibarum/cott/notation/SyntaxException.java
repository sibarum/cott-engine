package sibarum.cott.notation;

/** Input that is not an expression or a definition, with the offset where reading stopped. */
public class SyntaxException extends RuntimeException {

    private final String reason;
    private final int position;

    public SyntaxException(String message, int position) {
        super(message + " (at " + position + ")");
        this.reason = message;
        this.position = position;
    }

    /** What is wrong, without where. */
    public String reason() {
        return reason;
    }

    public int position() {
        return position;
    }
}
