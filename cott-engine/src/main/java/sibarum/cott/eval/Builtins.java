package sibarum.cott.eval;

import java.util.Set;

/**
 * The functions the engine has built in. Each is a keyword: it is read as a call wherever it is written, and its name
 * cannot be defined. Only {@link #TURNS}, {@link #CHANNELS}, {@link #REMAINDERS}, {@code sqrt}, {@code log} and {@code ln} are evaluated so far; the rest are
 * read and refused, so that
 * what they mean is fixed before they are built, and {@code tan(x)} is never read as {@code t·a·n·(x)}.
 */
public final class Builtins {

    private Builtins() {}

    /** The functions of a turn, evaluated by {@link Trig}. */
    public static final Set<String> TURNS = Set.of("cos", "sin");

    /** The maps of a pair's two hidden channels, {@code scale(k, x)} and {@code shift(t, x)}, evaluated by {@link Channels}. */
    public static final Set<String> CHANNELS = Set.of("scale", "shift");

    /** The remainder, its floor and Euclid's walk, evaluated by {@link Remainders}. */
    public static final Set<String> REMAINDERS = Set.of("floor", "mod", "gcd");

    /**
     * {@code log_b(z)}, read as a call of this name with the base and then the argument. The name is the parser's: it
     * is never typed as one, and {@code log_} is written {@code log_b(z)}.
     */
    public static final String LOG_BASE = "log_";

    public static final Set<String> NAMES = Set.of(
            "cos", "sin", "tan", "sec", "csc", "cot",
            "arccos", "arcsin", "arctan", "acos", "asin", "atan", "atan2",
            "cosh", "sinh", "tanh", "arcosh", "arsinh", "artanh", "acosh", "asinh", "atanh",
            "sqrt", "exp", "ln", "log", "scale", "shift",
            "abs", "sgn", "floor", "ceil", "round", "min", "max", "gcd", "lcm", "mod");
}
