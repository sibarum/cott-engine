package sibarum.cott.session;

import org.junit.jupiter.api.Test;
import sibarum.cott.analysis.Analysis;
import sibarum.cott.analysis.Sample;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SessionTest {

    private static Analysis analysis(Session s, String line) {
        return assertInstanceOf(Answer.Analyzed.class, s.enter(line)).analysis();
    }

    @Test
    void aGraphIsSampledEvenly() {
        Session s = new Session();
        List<Sample> points = s.sample(analysis(s, "x^2 - 1"), -2, 2, 5);
        assertEquals(List.of(new Sample(-2, 3), new Sample(-1, 0), new Sample(0, -1), new Sample(1, 0), new Sample(2, 3)), points);
    }

    @Test
    void aFunctionIsSampledThroughItsBody() {
        Session s = new Session();
        s.enter("f(t) = t/2 + 1");
        List<Sample> points = s.sample(analysis(s, "f(t)"), 0, 2, 3);
        assertEquals(List.of(new Sample(0, 1), new Sample(1, 1.5), new Sample(2, 2)), points);
    }

    @Test
    void aBlowUpIsNotANumber() {
        Session s = new Session();
        List<Sample> points = s.sample(analysis(s, "1/x"), -1, 1, 3);
        assertEquals(List.of(new Sample(-1, -1), new Sample(0, Double.NaN), new Sample(1, 1)), points);
    }

    @Test
    void noGraphNoSamples() {
        Session s = new Session();
        assertThrows(IllegalArgumentException.class, () -> s.sample(analysis(s, "x + y"), 0, 1, 2));
        assertThrows(IllegalArgumentException.class, () -> s.sample(analysis(s, "x/0 + x"), 0, 1, 2));
    }
}
