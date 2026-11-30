package sibarum.cott.repl;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReplTest {

    private static String session(String input) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Repl.run(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        return bytes.toString(StandardCharsets.UTF_8).replace(System.lineSeparator(), "\n");
    }

    @Test
    void aNumberIsAnsweredWithItsDigitsAndRung() throws IOException {
        String out = session("7\n:quit\n");
        assertTrue(out.contains("= 7"), out);
        assertTrue(out.contains("decimal   7"), out);
        assertTrue(out.contains("rung      exact"), out);
    }

    @Test
    void aRoundedAnswerSaysSo() throws IOException {
        String out = session(":mode ieee64\n0.1\n");
        assertTrue(out.contains("decimal   0.1   (up to error)"), out);
    }

    @Test
    void stepsAreListedInOrder() throws IOException {
        String out = session("1 + 2 - 4\n");
        assertTrue(out.contains("= -1\n"), out);
        assertTrue(out.contains("    add: 1 + 2 - 4 → 3 - 4\n    subtract: 3 - 4 → -1\n"), out);
    }

    @Test
    void aPairShowsItsNameAndProjections() throws IOException {
        String out = session("2/0\n");
        assertTrue(out.contains("= 2/0\n"), out);
        assertTrue(out.contains("    ray           1/0   (quotient)\n    ratio         ω   (quotient)\n"
                + "    germ          2/1·0^(-1/1)   (quotient)\n    coefficient   2   (quotient)\n    D             -2   (quotient)\n    offset        2   (quotient)\n"), out);
    }

    @Test
    void aRefusalSaysWhyAndWhere() throws IOException {
        String out = session("1 +\n2^-1\n");
        assertTrue(out.contains("     ^\n! expression ends too soon"), out);
        // no rule is not a refusal: the power is left as written
        assertTrue(out.contains("= 2^-1\n"), out);
    }

    @Test
    void modesAreListedAndChanged() throws IOException {
        String out = session(":mode\n:mode decimal\n:mode nope\n");
        assertTrue(out.contains("  * integer"), out);
        assertTrue(out.contains("Number type: Decimal"), out);
        assertTrue(out.contains("! no mode 'nope'"), out);
    }
}
