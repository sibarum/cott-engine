package sibarum.cott.algebra;

import org.junit.jupiter.api.Test;
import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Parser;
import sibarum.cott.notation.Printer;
import sibarum.cott.notation.Substitution;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** An expression with free names rewritten simpler, as written; and nothing rewritten that would change its meaning. */
class RewriterTest {

    private static final Parser PARSER = new Parser(Set.of("sin", "cos", "exp"), Set.of());

    private static String rewritten(String text, Cancellation cancellation) {
        return Printer.print(Rewriter.rewrite(PARSER.expression(text), cancellation));
    }

    private static String rewritten(String text) {
        return rewritten(text, Cancellation.RESIDUAL);
    }

    @Test
    void wholeNumbersAndTheirQuotientsFold() {
        assertEquals("5/6", rewritten("1/2 + 1/3"));
        assertEquals("8", rewritten("2^3"));
        assertEquals("x + 5", rewritten("x + 2 + 3"));
        assertEquals("1/4", rewritten("2^-2"));
    }

    @Test
    void aFactorOrAnExponentOfOneIsDropped() {
        assertEquals("x", rewritten("1x"));
        assertEquals("x", rewritten("x·1"));
        assertEquals("x", rewritten("x^1"));
        assertEquals("x", rewritten("x/1"));
    }

    @Test
    void likeTermsCombine() {
        assertEquals("2x", rewritten("x + x"));
        assertEquals("5x", rewritten("2x + 3x"));
        assertEquals("2x·y", rewritten("x·y + y·x"));
        assertEquals("-x", rewritten("x - 2x"));
        assertEquals("5x/6", rewritten("x/2 + x/3"));
        assertEquals("2sin(t)^2 + 1", rewritten("sin(t)^2 + 1 + sin(t)^2"));
    }

    @Test
    void theProductAndQuotientRules() {
        assertEquals("x^2", rewritten("x·x"));
        assertEquals("x^5", rewritten("x^2·x^3"));
        assertEquals("x^3", rewritten("x^5/x^2"));
        assertEquals("x^(a + b)", rewritten("x^a·x^b"));
        assertEquals("x^(a - b)", rewritten("x^a/x^b"));
        assertEquals("6x^3", rewritten("2x·3x^2"));
    }

    @Test
    void aWrittenZeroIsAnOrderAndStays() {
        assertEquals("x + 0", rewritten("x + 0"));
        assertEquals("x·0", rewritten("x·0"));
        assertEquals("2 - 2", rewritten("2 - 2"), "plain numbers that cancel are not a written 0");
        assertEquals("x^2/x^2", rewritten("x^2/x^2"), "an exponent of zero is not written");
    }

    @Test
    void likeTermsThatCancelFollowTheCancellation() {
        assertEquals("0·x", rewritten("x - x", Cancellation.RESIDUAL));
        assertEquals("y", rewritten("x + y - x", Cancellation.ABSORB));
        assertEquals("0", rewritten("x - x", Cancellation.ABSORB));
    }

    @Test
    void whatWasNotAgreedIsNotApplied() {
        assertEquals("x^0", rewritten("x^0"));
        assertEquals("(x^2)^3", rewritten("(x^2)^3"));
        assertEquals("2(x + 1)", rewritten("2(x + 1)"), "nothing is multiplied out");
        assertEquals("ω + ω^-1", rewritten("ω + ω^-1"));
    }

    @Test
    void aFunctionAppliedIsItsBodyWithTheArgumentBoundThenRewritten() {
        Expr body = PARSER.expression("x^2 + 1 + x^2");
        Expr applied = Substitution.bind(body, Map.of("x", PARSER.expression("sin(t)")));
        assertEquals("sin(t)^2 + 1 + sin(t)^2", Printer.print(applied));
        assertEquals("2sin(t)^2 + 1", Printer.print(Rewriter.rewrite(applied, Cancellation.RESIDUAL)));
        assertEquals(Set.of("t"), Substitution.free(applied));
    }
}
