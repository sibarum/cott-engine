package sibarum.cott.notation;

import org.junit.jupiter.api.Test;
import sibarum.cott.calculator.Calculator;
import sibarum.cott.calculator.CalculatorException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** {@code ==} is an equation, to be solved or plotted; {@code =} stays a definition (decided 2026-10-09). */
class EquationTest {

    private static final Parser P = new Parser();

    @Test
    void doubleEqualsIsAnEquationOfTwoExpressions() {
        Statement.Equation q = assertInstanceOf(Statement.Equation.class, P.statement("x^2 + y^2 == 1"));
        assertEquals(P.expression("x^2 + y^2"), q.left());
        assertEquals(P.expression("1"), q.right());
    }

    @Test
    void anEquationNeedsNoNameOnItsLeft() {
        Statement.Equation q = assertInstanceOf(Statement.Equation.class, P.statement("2x == 4"));
        assertEquals(P.expression("2x"), q.left());
    }

    @Test
    void aSingleEqualsIsStillADefinition() {
        assertInstanceOf(Statement.Assign.class, P.statement("y = x^2"));
    }

    @Test
    void malformedEquationsAreRefused() {
        for (String bad : new String[]{"== 1", "x ==", "x == 1 == 2", "y = x == 1", "x === 1"}) {
            assertThrows(SyntaxException.class, () -> P.statement(bad), bad);
        }
    }

    @Test
    void theCalculatorSaysAnEquationIsNotEvaluated() {
        CalculatorException e = assertThrows(CalculatorException.class, () -> new Calculator().enter("x == 2"));
        assertTrue(e.getMessage().contains("not evaluated"), e.getMessage());
    }
}
