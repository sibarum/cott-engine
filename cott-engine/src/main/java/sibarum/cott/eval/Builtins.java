package sibarum.cott.eval;

import java.util.Set;

/** The functions the engine has built in, whose names cannot be defined: {@code cos} and {@code sin}. */
public final class Builtins {

    private Builtins() {}

    public static final Set<String> NAMES = Set.of("cos", "sin");
}
