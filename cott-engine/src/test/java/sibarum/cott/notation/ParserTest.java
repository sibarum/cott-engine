package sibarum.cott.notation;

import org.junit.jupiter.api.Test;
import sibarum.cott.notation.Expr.Add;
import sibarum.cott.notation.Expr.Call;
import sibarum.cott.notation.Expr.Div;
import sibarum.cott.notation.Expr.Mul;
import sibarum.cott.notation.Expr.Neg;
import sibarum.cott.notation.Expr.Num;
import sibarum.cott.notation.Expr.Omega;
import sibarum.cott.notation.Expr.Pow;
import sibarum.cott.notation.Expr.Sub;
import sibarum.cott.notation.Expr.Var;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParserTest {

    private static final Parser P = new Parser();

    private static Expr parse(String s) {
        return P.expression(s);
    }

    private static Num n(long v) {
        return Num.of(v);
    }

    private static Var v(String name) {
        return new Var(name);
    }

    private static Mul jux(Expr a, Expr b) {
        return new Mul(a, b, true);
    }

    private static Expr withLog(String s) {
        return new Parser(Set.of("log"), Set.of()).expression(s);
    }

    @Test
    void logWritesItsBaseAfterAnUnderscore() {
        assertEquals(new Call("log_", List.of(n(2), n(8))), withLog("log_2(8)"));
        assertEquals(new Call("log_", List.of(new Neg(n(1)), v("z"))), withLog("log_-1(z)"));
        assertEquals(new Call("log_", List.of(new Expr.Named("i"), v("z"))), withLog("log_i(z)"));
        assertEquals(new Call("log_", List.of(new Omega(), v("z"))), withLog("log_omega(z)"));
        assertEquals(new Call("log_", List.of(new Add(n(1), new Expr.Named("i")), v("z"))), withLog("log_(1+i)(z)"));
        assertEquals(new Call("log", List.of(n(2))), withLog("log(2)"));
        // the _ is log's only after log: x_0 is still x times the pair _0
        assertEquals(jux(v("x"), new Expr.Under(n(0))), withLog("x_0"));
    }

    @Test
    void logBasePrintsAsWritten() {
        for (String s : List.of("log_2(8)", "log_-1(z)", "log_i(z)", "log_ω(z)", "log_(1 + i)(z)", "3log_2(4)"))
            assertEquals(s, Printer.print(withLog(s)));
    }

    @Test
    void logBaseTakesOneArgumentAndABase() {
        assertThrows(SyntaxException.class, () -> withLog("log_2(8, 3)"));
        assertThrows(SyntaxException.class, () -> withLog("log_2 8"));
        assertThrows(SyntaxException.class, () -> withLog("log_+(8)"));
    }

    @Test
    void aPolynomial() {
        assertEquals(new Add(new Add(jux(n(2), new Pow(v("x"), n(2))), jux(n(4), v("x"))), n(2)),
                parse("2x^2+4x+2"));
    }

    @Test
    void omegaAndZeroMultiplyByJuxtaposition() {
        Expr twoX = jux(n(2), v("x"));
        Expr expected = new Sub(
                jux(new Omega(), twoX),
                new Div(new Add(
                        jux(n(0), new Add(v("x"), n(1))),
                        jux(new Pow(n(0), n(2)), new Sub(twoX, n(1)))), n(2)));
        assertEquals(expected, parse("ω(2x)-(0(x+1)+0^2(2x-1))/2"));
    }

    @Test
    void precedence() {
        assertEquals(new Neg(new Pow(n(2), n(2))), parse("-2^2"));
        assertEquals(new Pow(n(2), new Pow(n(3), n(2))), parse("2^3^2"));
        assertEquals(jux(new Div(n(1), n(2)), v("x")), parse("1/2x"));
        assertEquals(new Sub(new Sub(n(1), n(2)), n(3)), parse("1-2-3"));
        assertEquals(new Pow(n(2), new Neg(n(1))), parse("2^-1"));
        assertEquals(new Mul(n(2), new Neg(n(3)), false), parse("2·-3"));
    }

    @Test
    void operatorSpellings() {
        assertEquals(parse("6*2/3-1"), parse("6×2÷3−1"));
        assertEquals(parse("6*2"), parse("6·2"));
        assertEquals(parse("x^2 + y^10"), parse("x² + y¹⁰"));
    }

    @Test
    void lettersSplitUnlessKnown() {
        assertEquals(jux(jux(n(2), v("x")), v("y")), parse("2xy"));
        assertEquals(jux(n(2), v("xy")), new Parser(Set.of(), Set.of("xy")).expression("2xy"));
        assertEquals(jux(v("x"), new Omega()), parse("xω"));
    }

    @Test
    void aCallOnlyForAFunction() {
        assertEquals(jux(v("f"), v("x")), parse("f(x)"));
        Parser withF = new Parser(Set.of("f"), Set.of());
        assertEquals(new Call("f", List.of(v("x"))), withF.expression("f(x)"));
        assertEquals(jux(n(2), new Call("f", List.of(n(1), n(2)))), withF.expression("2f(1, 2)"));
        assertThrows(SyntaxException.class, () -> withF.expression("f + 1"));
    }

    @Test
    void definitions() {
        assertEquals(new Statement.Assign("x", n(3)), P.statement("x = 3"));
        Statement.Define d = assertInstanceOf(Statement.Define.class, P.statement("f(x, y) = xy + 1"));
        assertEquals(List.of("x", "y"), d.params());
        assertEquals(new Add(jux(v("x"), v("y")), n(1)), d.body());
        Statement.Define area = assertInstanceOf(Statement.Define.class, P.statement("area(r) = 3r^2"));
        assertEquals(jux(n(3), new Pow(v("r"), n(2))), area.body());
    }

    @Test
    void decimalsAreReadAsWritten() {
        assertEquals(new Expr.Decimal(new BigDecimal("0.50")), parse("0.50"));
        assertEquals("0.50", Printer.print(parse("0.50")));
        assertEquals(jux(new Expr.Decimal(new BigDecimal("2.5")), v("x")), parse("2.5x"));
        assertEquals(new Pow(n(2), new Expr.Decimal(new BigDecimal("0.5"))), parse("2^0.5"));
    }

    @Test
    void errors() {
        for (String bad : List.of("", "2+", "(1", "1)", "2 = x", "f(x = 1", "0.", "1.x", ".5", "2 $ 3", "f(x, x) = x"))
            assertThrows(SyntaxException.class, () -> P.statement(bad), bad);
    }

    @Test
    void printingReadsBackAsTheSameTree() {
        for (String s : List.of("2x^2+4x+2", "ω(2x)-(0(x+1)+0^2(2x-1))/2", "-2^2", "(-2)^2", "2^3^2",
                "(2^3)^2", "1/2x", "1/(2x)", "1-(2-3)", "2·-3", "x(y+1)", "-(2x)", "2^-1", "(1+2)(3+4)",
                "2·3", "x^2y", "0.50x", "1.5^2", "-0.25"))
            assertEquals(parse(s), parse(Printer.print(parse(s))), s + " printed as " + Printer.print(parse(s)));
    }
}
