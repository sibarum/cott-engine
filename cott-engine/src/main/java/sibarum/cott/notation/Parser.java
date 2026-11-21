package sibarum.cott.notation;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reads the universal notation: {@code 2x^2+4x+2}, {@code ω(2x)-(0(x+1)+0^2(2x-1))/2}, {@code f(x) = x²}.
 *
 * <ul>
 *   <li>Juxtaposition is multiplication, at the same precedence as {@code ·} and {@code /} and left to
 *       right, so {@code 1/2x} is {@code (1/2)·x}. It binds looser than {@code ^}: {@code 2x^2} is
 *       {@code 2·(x^2)}.</li>
 *   <li>{@code ^} is right-associative and binds tighter than a sign: {@code -2^2} is {@code -(2^2)}.
 *       Superscript digits are an exponent: {@code x²} is {@code x^2}.</li>
 *   <li>A run of letters is split into names. A known name is taken whole, longest first; any other
 *       letter is a name of its own. So {@code xy} is {@code x·y} unless {@code xy} has been defined.</li>
 *   <li>A name followed by {@code (} is a call only when it names a function; otherwise it is
 *       multiplication, as in {@code ω(2x)} or {@code x(x+1)}.</li>
 *   <li>{@code ω} is always the constant, never part of a name.</li>
 *   <li>{@code C}, {@code D}, {@code S}, {@code Q}, {@code P}, {@code Z}, {@code E} and {@code B} are constructors, always followed by
 *       {@code (p, q)}: {@code Q(1, 2)}, {@code C(Q(0, 1), Q(1, 2))}. They cannot be defined.</li>
 *   <li>{@code _0}, {@code _1}, {@code i} and {@code e} are named values, as {@code ω} is. In a run of letters each
 *       is a name of its own, as any letter is: {@code 3i}, {@code xi}. {@code i} cannot be defined, and {@code e}
 *       only by {@code e = b}, which sets the base.</li>
 *   <li>A decimal literal is digits, a point and digits: {@code 0.5}, not {@code .5} or {@code 5.}. The
 *       notation only reads it; the arithmetic decides whether it is a value.</li>
 * </ul>
 */
public final class Parser {

    /** The traction algebras, by the letter that constructs a pair of each. */
    public static final Set<String> CONSTRUCTORS = Set.of("C", "D", "S", "Q", "P", "Z", "E", "B", "L");

    /** The named values written with an underscore. */
    public static final Set<String> NAMED = Set.of("_0", "_1");

    private final Set<String> functions;
    private final Set<String> variables;

    /** @param functions the defined function names; @param variables the defined variable names */
    public Parser(Set<String> functions, Set<String> variables) {
        this.functions = Set.copyOf(functions);
        this.variables = Set.copyOf(variables);
    }

    public Parser() {
        this(Set.of(), Set.of());
    }

    // ---- tokens ----

    enum Kind { NUMBER, DECIMAL, WORD, NAME, OMEGA, NAMED, PLUS, MINUS, TIMES, DIVIDE, CARET, LPAREN, RPAREN, COMMA, EQUALS, EQUATION, END }

    record Token(Kind kind, String text, int pos) {}

    private static final String SUPERSCRIPTS = "⁰¹²³⁴⁵⁶⁷⁸⁹";

    static List<Token> tokenize(String s) {
        List<Token> out = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) { i++; continue; }
            int start = i;
            if (Character.isDigit(c)) {
                while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
                if (i < s.length() && s.charAt(i) == '.') {
                    if (++i == s.length() || !Character.isDigit(s.charAt(i)))
                        throw new SyntaxException("a decimal point needs digits after it", i - 1);
                    while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
                    out.add(new Token(Kind.DECIMAL, s.substring(start, i), start));
                } else {
                    out.add(new Token(Kind.NUMBER, s.substring(start, i), start));
                }
            } else if (SUPERSCRIPTS.indexOf(c) >= 0) {
                StringBuilder digits = new StringBuilder();
                while (i < s.length() && SUPERSCRIPTS.indexOf(s.charAt(i)) >= 0)
                    digits.append((char) ('0' + SUPERSCRIPTS.indexOf(s.charAt(i++))));
                out.add(new Token(Kind.CARET, "^", start));
                out.add(new Token(Kind.NUMBER, digits.toString(), start));
            } else if (c == 'ω') {
                out.add(new Token(Kind.OMEGA, "ω", i++));
            } else if (c == '_') {
                i++;
                while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
                String name = s.substring(start, i);
                if (!NAMED.contains(name)) throw new SyntaxException("no named value '" + name + "'", start);
                out.add(new Token(Kind.NAMED, name, start));
            } else if (Character.isLetter(c)) {
                while (i < s.length() && Character.isLetter(s.charAt(i)) && s.charAt(i) != 'ω') i++;
                out.add(new Token(Kind.WORD, s.substring(start, i), start));
            } else {
                Kind k = switch (c) {
                    case '+' -> Kind.PLUS;
                    case '-', '−' -> Kind.MINUS;
                    case '*', '·', '×', '⋅' -> Kind.TIMES;
                    case '/', '÷' -> Kind.DIVIDE;
                    case '^' -> Kind.CARET;
                    case '(' -> Kind.LPAREN;
                    case ')' -> Kind.RPAREN;
                    case ',' -> Kind.COMMA;
                    case '=' -> Kind.EQUALS;
                    default -> throw new SyntaxException("unexpected character '" + c + "'", i);
                };
                if (k == Kind.EQUALS && i + 1 < s.length() && s.charAt(i + 1) == '=') {
                    out.add(new Token(Kind.EQUATION, "==", i));
                    i += 2;
                    continue;
                }
                out.add(new Token(k, String.valueOf(c), i++));
            }
        }
        out.add(new Token(Kind.END, "", s.length()));
        return out;
    }

    /** Splits each run of letters into names: known names whole, longest first, other letters alone. */
    static List<Token> splitWords(List<Token> tokens, Set<String> known) {
        List<Token> out = new ArrayList<>();
        for (Token t : tokens) {
            if (t.kind() != Kind.WORD) { out.add(t); continue; }
            String w = t.text();
            int i = 0;
            while (i < w.length()) {
                int end = i + 1;
                for (int j = w.length(); j > i + 1; j--) {
                    if (known.contains(w.substring(i, j))) { end = j; break; }
                }
                out.add(new Token(Kind.NAME, w.substring(i, end), t.pos() + i));
                i = end;
            }
        }
        return out;
    }

    // ---- entry points ----

    /** One line: {@code name = expr}, {@code name(params) = expr}, {@code expr == expr}, or an expression. */
    public Statement statement(String text) {
        List<Token> raw = tokenize(text);
        Statement equation = equation(raw);
        if (equation != null) return equation;
        int eq = -1;
        for (int i = 0; i < raw.size(); i++) if (raw.get(i).kind() == Kind.EQUALS) { eq = i; break; }
        if (eq < 0) return new Statement.Expression(expression(raw, known(Set.of(), Set.of())));

        List<Token> lhs = raw.subList(0, eq);
        List<Token> rhs = new ArrayList<>(raw.subList(eq + 1, raw.size()));
        if (lhs.isEmpty() || lhs.getFirst().kind() != Kind.WORD)
            throw new SyntaxException("a definition starts with the name it defines", raw.getFirst().pos());
        String name = lhs.getFirst().text();
        if (!(name.equals("e") && lhs.size() == 1)) reserved(name, lhs.getFirst().pos());
        if (lhs.size() == 1) {
            return new Statement.Assign(name, expression(rhs, known(Set.of(name), Set.of())));
        }
        List<String> params = new ArrayList<>();
        int i = 1;
        expectAt(lhs, i++, Kind.LPAREN);
        while (true) {
            Token p = lhs.size() > i ? lhs.get(i) : raw.get(eq);
            if (p.kind() != Kind.WORD) throw new SyntaxException("expected a parameter name", p.pos());
            if (params.contains(p.text())) throw new SyntaxException("parameter '" + p.text() + "' repeats", p.pos());
            reserved(p.text(), p.pos());
            params.add(p.text());
            i++;
            Token sep = lhs.size() > i ? lhs.get(i) : raw.get(eq);
            i++;
            if (sep.kind() == Kind.RPAREN) break;
            if (sep.kind() != Kind.COMMA) throw new SyntaxException("expected ',' or ')'", sep.pos());
        }
        if (i != lhs.size()) throw new SyntaxException("expected '=' after the parameters", lhs.get(i).pos());
        Set<String> bodyFunctions = with(functions, name);
        bodyFunctions.removeAll(params); // a parameter shadows a function of the same name
        Parser body = new Parser(bodyFunctions, with(variables, params));
        return new Statement.Define(name, params, body.expression(rhs, body.known(Set.of(), Set.of())));
    }

    /**
     * {@code left == right}, or null when the line has no {@code ==}. One {@code ==} only, and no {@code =} beside it:
     * an equation defines nothing.
     */
    private Statement equation(List<Token> raw) {
        int at = -1;
        for (int i = 0; i < raw.size(); i++) {
            Token t = raw.get(i);
            if (t.kind() == Kind.EQUATION) {
                if (at >= 0) throw new SyntaxException("an equation has one '=='", t.pos());
                at = i;
            }
        }
        if (at < 0) return null;
        for (Token t : raw) {
            if (t.kind() == Kind.EQUALS) throw new SyntaxException("an equation defines nothing: '=' beside '=='", t.pos());
        }
        if (at == 0) throw new SyntaxException("an equation needs a left side", raw.get(at).pos());
        List<Token> lhs = new ArrayList<>(raw.subList(0, at));
        lhs.add(new Token(Kind.END, "", raw.get(at).pos()));
        List<Token> rhs = new ArrayList<>(raw.subList(at + 1, raw.size()));
        if (rhs.getFirst().kind() == Kind.END) throw new SyntaxException("an equation needs a right side", rhs.getFirst().pos());
        return new Statement.Equation(expression(lhs, known(Set.of(), Set.of())),
                expression(rhs, known(Set.of(), Set.of())));
    }

    /** An expression, with nothing defined by it. */
    public Expr expression(String text) {
        return expression(tokenize(text), known(Set.of(), Set.of()));
    }

    private Set<String> known(Set<String> moreVariables, Set<String> moreFunctions) {
        Set<String> k = new HashSet<>(functions);
        k.addAll(variables);
        k.addAll(moreVariables);
        k.addAll(moreFunctions);
        return k;
    }

    private Expr expression(List<Token> raw, Set<String> known) {
        return new Reader(splitWords(raw, known)).whole();
    }

    private static void reserved(String name, int pos) {
        if (name.equals("e"))
            throw new SyntaxException("'e' is the base, set by e = b, and cannot be a function or a parameter", pos);
        if (name.equals("i"))
            throw new SyntaxException("'i' is a named value, and cannot be defined", pos);
        if (CONSTRUCTORS.contains(name))
            throw new SyntaxException("'" + name + "' is the constructor of a traction algebra, and cannot be defined", pos);
    }

    private static void expectAt(List<Token> ts, int i, Kind k) {
        if (i >= ts.size() || ts.get(i).kind() != k)
            throw new SyntaxException("expected " + k, i < ts.size() ? ts.get(i).pos() : -1);
    }

    private static Set<String> with(Set<String> s, String x) {
        Set<String> out = new HashSet<>(s);
        out.add(x);
        return out;
    }

    private static Set<String> with(Set<String> s, List<String> xs) {
        Set<String> out = new HashSet<>(s);
        out.addAll(xs);
        return out;
    }

    // ---- the grammar ----

    private final class Reader {
        private final List<Token> ts;
        private int i;

        Reader(List<Token> ts) {
            this.ts = ts;
        }

        Expr whole() {
            if (peek().kind() == Kind.END) throw new SyntaxException("empty expression", peek().pos());
            Expr e = additive();
            if (peek().kind() != Kind.END)
                throw new SyntaxException("unexpected '" + peek().text() + "'", peek().pos());
            return e;
        }

        private Token peek() {
            return ts.get(i);
        }

        private Token next() {
            return ts.get(i++);
        }

        private boolean accept(Kind k) {
            if (peek().kind() != k) return false;
            i++;
            return true;
        }

        private void expect(Kind k, String what) {
            if (!accept(k)) throw new SyntaxException("expected " + what, peek().pos());
        }

        Expr additive() {
            Expr left = multiplicative();
            while (true) {
                if (accept(Kind.PLUS)) left = new Expr.Add(left, multiplicative());
                else if (accept(Kind.MINUS)) left = new Expr.Sub(left, multiplicative());
                else return left;
            }
        }

        Expr multiplicative() {
            Expr left = unary();
            while (true) {
                if (accept(Kind.TIMES)) left = new Expr.Mul(left, unary(), false);
                else if (accept(Kind.DIVIDE)) left = new Expr.Div(left, unary());
                else if (startsPrimary()) left = new Expr.Mul(left, power(), true);
                else return left;
            }
        }

        Expr unary() {
            if (accept(Kind.MINUS)) return new Expr.Neg(unary());
            if (accept(Kind.PLUS)) return unary();
            return power();
        }

        Expr power() {
            Expr base = primary();
            if (accept(Kind.CARET)) return new Expr.Pow(base, unary());
            return base;
        }

        private boolean startsPrimary() {
            return switch (peek().kind()) {
                case NUMBER, DECIMAL, NAME, OMEGA, NAMED, LPAREN -> true;
                default -> false;
            };
        }

        Expr primary() {
            Token t = next();
            return switch (t.kind()) {
                case NUMBER -> new Expr.Num(new BigInteger(t.text()));
                case DECIMAL -> new Expr.Decimal(new BigDecimal(t.text()));
                case OMEGA -> new Expr.Omega();
                case NAMED -> new Expr.Named(t.text());
                case NAME -> {
                    if (t.text().equals("i") || t.text().equals("e")) yield new Expr.Named(t.text());
                    if (CONSTRUCTORS.contains(t.text())) {
                        expect(Kind.LPAREN, "'(': " + t.text() + " is a constructor, written " + t.text() + "(p, q)");
                        Expr p = additive();
                        expect(Kind.COMMA, "',': a pair has two coordinates");
                        Expr q = additive();
                        expect(Kind.RPAREN, "')': a pair has two coordinates");
                        yield new Expr.Construct(t.text(), p, q);
                    }
                    if (!functions.contains(t.text())) yield new Expr.Var(t.text());
                    if (peek().kind() != Kind.LPAREN)
                        throw new SyntaxException("function '" + t.text() + "' needs its arguments", peek().pos());
                    next();
                    List<Expr> args = new ArrayList<>();
                    do args.add(additive()); while (accept(Kind.COMMA));
                    expect(Kind.RPAREN, "')'");
                    yield new Expr.Call(t.text(), args);
                }
                case LPAREN -> {
                    Expr e = additive();
                    expect(Kind.RPAREN, "')'");
                    yield e;
                }
                default -> throw new SyntaxException(
                        t.kind() == Kind.END ? "expression ends too soon" : "unexpected '" + t.text() + "'", t.pos());
            };
        }
    }
}
