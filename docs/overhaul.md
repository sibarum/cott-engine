# The 0.2.0 overhaul

Draft, 2026-11-28. Two parts: what goes, and the shape of what replaces it.

The engine today is about 5,550 lines of main code and 3,670 of tests. About 1,300 lines of main code are kept,
some of them trimmed. Everything else is deleted and rebuilt one operation at a time, each operation tested to the
end before the next one is started.

---

## Part 1: what goes

### Kept

| file | lines | what changes |
|---|---:|---|
| `algebra/Level.java` | 51 | moves to `sibarum.cott.number` |
| `algebra/IntegerLevel.java` | 95 | moves; throws a size-limit refusal instead of `CalculatorException` |
| `algebra/DecimalLevel.java` | 128 | the same |
| `algebra/IeeeLevel.java` | 115 | moves |
| `algebra/NumberType.java` | 50 | moves |
| `algebra/SizeLimit.java` | 54 | moves |
| `algebra/Rung.java` | 31 | moves to `sibarum.cott.analysis`; every form and feature carries one |
| `calculator/Mode.java`, `Modeset.java` | 81 | move to `sibarum.cott.session`; only `NUMBER_TYPE` and `SIZE_LIMIT` are left for now |
| `notation/Parser.java` | 361 | loses the constructors (`Q(1, 2)` …) and the `_0`/`_1` names; keeps everything else |
| `notation/Expr.java` | 56 | loses `Construct`; also becomes the tree the answers are written in (Part 2) |
| `notation/Statement.java` | 25 | unchanged |
| `notation/Substitution.java` | 80 | loses its `Construct` case |
| `notation/Printer.java` | 65 | writes common notation only |
| `notation/SyntaxException.java` | 16 | unchanged |
| `cott-engine-api`, `cott-engine-windows` | 86 | unchanged |

Tests kept: `ParserTest`, `EquationTest` and `LevelTest`, which needs its exception type changed. `ConstructorTest` goes
along with the constructors.

### Deleted

| what | lines | why |
|---|---:|---|
| `traction/*`: `T`, `T2`, `TC`, `CC`, `CTC`, `Dial`, `Spin`, `Winding`, `DivZero`, `Quotient`, `RationalTrig` | ~790 | The old flat-pair model. It is kept today only as a host for citations and as the input to `projection/*`. `DivZero` has no users. |
| `projection/*`: `Projection`, `Projections`, `QuotientProjection`, `Display`, `Classical`, `Rational`, `Angle` | ~220 | These work only on a flat `T`. Projections come back as fields of an `Analysis`. |
| `algebra/Evaluator.java` | 764 | Every operation and mode in one class, with values passed as `Object`. Rebuilt one operation at a time. |
| `algebra/Readings.java` | 517 | Readings as strings keyed by name, in constructor notation. This is where the display problem comes from. |
| `algebra/Simplifier.java`, `Rewriter.java`, `Chebyshev.java` | ~890 | Three overlapping simplifiers that return only the end result, with no steps. One rewriter that records its steps replaces them. |
| `algebra/Logs.java`, `Base.java` | ~200 | Come back with logarithms and trig. Kept in git history as a reference. |
| `algebra/Form.java`, `Cancellation.java` | ~85 | Modes from the experiments. They come back only if an operation needs them; `Cancellation` probably returns with zero-scale values, as the setting for erase-or-track. |
| `algebra/Pair.java`, `TractionAlgebra.java` | ~95 | Replaced by the typed `Value` in Part 2. Algebras are added back as operations need them. |
| `calculator/Calculator.java`, `Result.java`, `CalculatorException.java` | ~400 | The god class and its string result. Replaced by `Session` and `Answer`. |
| `calculator/Trig.java`, `Limits.java`, `Escapes.java` | ~205 | Trig comes back as its own stage. Escapes go with the notation. |
| `calculator/Repl.java` | 142 | Rewritten as a thin printer of an `Analysis`. It becomes the quickest way to check each stage by hand. |
| `traction/Lean.java` + `CitationTest` | ~155 | **Depends on question 1 below.** If citations stay, both move to the new packages. |
| every other test | ~3,300 | They check printed strings or the old types. |

The README is rewritten from scratch once stage 3 lands. Until then it says only what the engine does.

### What breaks downstream

Both front ends stop compiling until they move to the new API:

- **calculator-vexel-demo** uses `Calculator`, `Result`, `Readings.complex`, `Simplifier`, `Cancellation` and the
  `constructed` flag. Its own plot analysis (`Graph.java`, `Landmarks.java`) is replaced by `Analysis.graph()`.
- **vexelray-cruncher** uses `Calculator`, `Rewriter` and `Substitution`, and has its own `Sampling` and `Reals`.

My suggestion is to move both after stage 3, when there is enough of the API to be worth moving to. Until then they can
stay pinned to the last 0.1 build.

---

## Part 2: the API

### Packages

```
sibarum.cott.notation   Parser, Expr, Statement, Substitution, Printer         (kept)
sibarum.cott.number     Level and the three carriers, NumberType, SizeLimit    (kept)
sibarum.cott.value      Value, Algebra                                          new
sibarum.cott.eval       Evaluator, Operation, one class per operation           new
sibarum.cott.analysis   Analysis and its parts, Rung                            new
sibarum.cott.session    Session, Answer, Mode, Modeset                          new
sibarum.cott.repl       Repl                                                    rewritten
```

### The front door

```java
public final class Session {
    public Session();
    public Session(Mode... modes);

    public Mode mode(Modeset m);
    public void set(Mode m);

    /** One line of input. Never throws for anything the user typed. */
    public Answer enter(String line);

    /** y for a range of x, when the answer has one free variable. */
    public List<Sample> sample(Analysis a, double from, double to, int count);
}

public sealed interface Answer {
    record Defined(String name, Expr definition) implements Answer {}
    record Analyzed(Analysis analysis) implements Answer {}
    /** What was typed is not read, or not evaluated: where, and why, in plain words. */
    record Refused(String reason, OptionalInt position) implements Answer {}
}
```

User errors become `Refused`, not exceptions. An operation that has not been built yet is a `Refused` too ("× is not in
the engine yet"). That is how the engine can ship with only `+` and `−` in it and still answer every line.

### The answer

```java
public record Analysis(
        Expr input,                       // as parsed
        Optional<Value<?>> value,         // empty while a variable is still free
        Rung rung,                        // how much of the value the answer holds
        List<Form> forms,                 // alternate exact forms; the first is as written
        List<Projection> projections,     // ray, ratio, classical, angle, ...
        List<Approximation> approximations,
        List<Step> steps,                 // how the value was reached
        Optional<Graph> graph,            // when exactly one variable is free
        List<String> citations) {}        // cott-lean, if question 1 keeps them

public record Form(String name, Expr math, Rung rung) {}           // "as written", "lowest terms", ...
public record Projection(String name, Expr math, Rung rung) {}
public record Approximation(String name, String digits, double re, double im, Rung rung) {}
public record Step(String rule, Expr before, Expr after) {}
```

**Every piece of maths in an answer is an `Expr`, in common notation, never a string.** Front ends typeset the tree
themselves, and calculator-vexel-demo already does this for input. `Printer.print` gives the plain-text version for the
REPL and for tests. No `T(p, q)` reaches a user: the pair is what the engine holds, and the forms and projections are
how it is shown.

What was written is kept: the first form is always the value as written (`2/4`, not `1/2`), and the reduced forms come
after it with their rungs.

### The graph

```java
public record Graph(
        String variable,
        List<Feature.Intercept> xIntercepts,
        Optional<Feature.Intercept> yIntercept,
        List<Feature.Extremum> extrema,
        List<Feature.Asymptote> asymptotes,
        List<Feature.BlowUp> blowUps,          // where the value reaches ω
        List<Feature.Hole> holes) {}           // 0/0 points the curve passes over

/** A coordinate: exact when the engine found it exactly, always with a double for drawing. */
public record Coordinate(Optional<Expr> exact, double approx, Rung rung) {}
```

`Feature` is a sealed set of records over `Coordinate`s. Features are exact where the operations so far can find them
(the roots of a quadratic, say), and otherwise found numerically and marked `UP_TO_ERROR`. The front ends stop
computing landmarks themselves.

### Values

```java
/** N is the number type's carrier: BigInteger, BigDecimal or Double. One evaluation has one N. */
public sealed interface Value<N> {
    record Num<N>(N n) implements Value<N> {}
    record Pair<N>(Algebra algebra, Value<N> p, Value<N> q) implements Value<N> {}  // never reduced
}
```

This is the same model as today's `Pair`, but typed. The evaluator is `Evaluator<N>` over a `Level<N>`, so the
`Object` values, the `instanceof` chains and the unchecked casts are gone, and a missing case is a compile error.
`Algebra` starts empty and gains a constant only when an operation needs it.

### One operation at a time

```java
interface Operation {
    /** The symbol or name it is reached by: "+", "−", "neg", "×", "/", "^", ... */
    String name();
    <N> Value<N> apply(List<Value<N>> args, Context<N> cx);   // cx: the Level, the modes, the step recorder
}
```

The evaluator dispatches to a table of registered operations, and anything not in the table is refused. Adding an
operation means one class, one registration and one table of tests. Each operation records its own `Step`s.

**Tests are tables.** Each operation gets a table with columns for input, value, forms, projections and approximations,
plus the theorem it cites if citations stay. You read the table and agree with it before the operation is merged.

The tables are Markdown files in `cott-engine/src/test/resources/tables`, run by `TablesTest`, whose comment gives the
format. A `## heading` names the modes, and each row is typed at a new session: one line, or several joined by `; `.

**As built so far.** The API above is the target, and it is reached one stage at a time. What is built differs from it
in these ways, each closed by the stage named:

- `Analysis` has no `citations` (when question 1 is decided).
- `Graph` is one record, not a sealed `Feature` set: x-intercepts, y-intercept and extrema over `Coordinate`s, the
  asymptotes as the right side of `y = …`, blow-ups by `x`, and holes as `Hole(x, passes)`. `Session.sample` returns
  `Sample(x, y)` records.
- `Answer.Defined` also carries the parameters, so `f(x) = x^2` can be written back.
- `Value` has `Num` and `Pair(p, q)`, the ratio pair. `i` is not a second `Value` type but a level, `GaussianLevel`,
  whose numbers are complex pairs, so a ratio pair over it is `Q(C, C)`. `Algebra`, and pairs of any type in any
  other, come with the form setting and the other constructions.

What stage 1 settled about the API:

- `Operation.apply(node, operands, cx)` also takes the expression as written, and `Operation.numberTypes()` names the
  number types its table has been run in.
- A step rewrites the whole expression. `Context.rewrite(rule, value)` writes the value in place of the operation
  being applied, and records a step only when that changes what is written, so `-3` takes no step and `--3 → 3` does.
  The first form is the expression as the operations left it.
- The Integer size limit counts the bits of the magnitude, so it is the same on both sides of zero.

What stage 2 settled: a product written side by side is the same operation as `·`, and two numbers side by side
(`2 3`) are refused by the parser, which used to read them as `2·3`.

What stage 3 settled:

- `a/b` is the pair, never reduced, by zero as by anything else; pair arithmetic is cott-lean's `T` (`Ratios`). Pair
  subtraction, `(ad − bc)/bd`, has no Lean definition behind it yet.
- A pair answers with a **named** form where it has a name (`ω`, `-ω`, `0ω`; `_0` and `_1` wait on question 2), and
  two quotient projections: **ray** (the common factor divided out, signs kept) and **ratio** (any non-zero multiple,
  written as an ordinary number). Its decimal is to 16 digits; a pair over 0 has none.
- `ω` is kept as input (question 3) and is the pair `1/0`.
- `Level` gained `signum`, `exact`, `gcd` and `divideOut`, which the projections and the decimal use.
- The printer keeps the bracket on a quotient that is the left factor of a product written side by side: `(1/2)(2/3)`.

What stage 4 settled:

- Every operation so far is built over Integer, Decimal and IEEE, in one table (`04-number-types.md`) rather than the
  stage 1–3 tables rerun, since the digits and rungs differ in each.
- No number type divides: `/` is the pair in each, so IEEE never reaches `∞` or `NaN`, and a result past the largest
  double is refused.
- A Decimal pair has a ray and ratio, from the gcd at the finer scale; an IEEE pair has neither. A pair's decimal is
  to the Decimal's digit limit over Decimal, 16 digits otherwise (`Level.digits`).
- IEEE keeps `-0`, and `1/(-0)` is named `ω`.

What stage 5 settled:

- `a^n` takes a whole `n ≥ 0` only, following cott-lean's `T.power`, which is natural-only: a pair to a power is each
  side to that power, never reduced (`(2/4)^2` is `4/16`). A negative exponent, an exponent that is a pair (`2^(4/2)`
  included) and one that is not whole are refused. A Decimal exponent with a whole value, `2.0`, is taken.
- Exponent zero follows `T.power`: `0^0` is `1`, and every pair to the `0` is `1/1`, `ω` and `0ω` included.
- The Integer number type keeps only the value, so `(-1)^2` is `1`; keeping it is the invariant-tracking switch
  (stage 11+), not a ruling.
- An exponent too large to multiply out is refused before anything is computed, except for a base of `0`, `1` or
  `−1`. IEEE's power past the largest double is refused, as its other operations are.

What stage 6 settled:

- A name that is not defined is a free variable. The evaluator works out every part without one, with its steps, and
  leaves the rest as written; such an answer has no value (`Analysis.value` is empty) and no approximations.
- `a = 3` and `f(x) = …` are kept as written and put in where they are used, each a step (`substitute`, `apply`); a
  function's arguments are put in before they are evaluated. A definition that reaches itself is refused.
- With one free variable, the expression's polynomial is collected in the operations' own arithmetic, pairs never
  reduced, and shown as a second form, `polynomial`, where it is written differently. Collecting drops a term whose
  coefficient is zero, which is where it erases (`x − x`, `(x + 1)(x − 1)`, `1x`, `x^0`): the Integer's regime, the
  invariant-tracking switch (stage 11+), not a ruling.
- The graph's coordinates are the formulas' pairs, unreduced: `x^2 − 1` has x-intercepts `-2/2, 2/2`. A root that is
  not whole is written with `√`, `(0 + √8)/2`, which is output only: `√` is not read or evaluated yet. Above degree 2,
  roots and extrema are found numerically, but a cubic's extremum `x` is exact. There is no graph for a quadratic with
  a pair coefficient, a coefficient over 0, or what is not a polynomial (`1/x`, `2^x`).
- IEEE keeps `-0` in coordinates too: `-b` for a `b` of `0` is `-0`.

What stage 7 settled:

- A quotient by an expression in the variable collects to a pair of polynomials, in the pair arithmetic `/` makes for
  numbers, never reduced: `1/x + 1/x` is `2x/x^2`, shown as a `rational` form where it is written differently. A
  quotient by a number stays a polynomial, its coefficients pairs, as in stage 6.
- The graph's value at each `x` is the pair the expression gives there. A **blow-up** is where the bottom is `0` and
  the top is not; a **hole** is where both are, the value `0/0`, beside the value the curve passes through (the first
  pair of derivatives at that `x` not both `0`). So `1/x + 1/x` and `x/x^2` are holes that pass through a pair over
  `0`, since the engine's own value there is `0/0`. Blow-ups are listed by `x` and not repeated as asymptotes; an
  asymptote is the line far out (`y = 0`, the leading coefficients' pair, or a slanted line).
- A `y` at a turn or at `x = 0` is the expression as written evaluated at that `x`, so `1/x` has `y`-intercept `1/0`.
  At an `x` written with `√` it is found in doubles, from that rounded `x`.
- No graph yet for a quotient by a cubic or above, a bottom of `0`, or a coefficient over `0`.

What stage 8 settled:

- `i` is the complex pair `C(1, 0)`, `q + pi` (cott-lean's Gaussian reading), with the pair sum, the Gaussian product
  and the ring's negative. A line with `i` in it, or in what it uses, is evaluated over the complex pairs
  (`GaussianLevel`, over the number type), so every number in it is `C(0, n)`.
- A complex value is written `q + pi`, and `C(0, n)` as `n`, so a value has one writing: `4i + 3` is `3 + 4i`, a step.
- `/` is the ratio pair as before, with complex pairs inside: `Q(C, C)`, cott-lean's Complex Ratio, never worked out.
  Its decimal is the complex number it divides out to. It has no ray or ratio, since a Gaussian common factor is fixed
  only up to `±1, ±i`. The other nesting, the complex pair outside with ratio parts, is the form setting still to come.
- `i·i = -1`, `i^4 = 1` and `(1 + 2i)(1 - 2i) = 5` keep only the value: the invariant-tracking switch, not a ruling.
- An exponent with `i` in it is refused, and an expression with `i` and a free variable has no graph; a real
  polynomial's roots off the axis are not listed.

What stage 9 settled:

- `cos(t)` and `sin(t)` take `t` in the base's unit and are cott-lean's `cosTurn` and `sinTurn` over Integer and
  Decimal (`Trig`, a port of `quarterSplit`, `dial`, `powWind` and `spinTurn`). The answer is the squared pair,
  unreduced, `(q² − p²)/N` and `2pq/N`: exactly on the circle, exact at quarter turns, and otherwise up to error. The
  descent stops once `N(L)·N(R)` passes `10^(2·digits + 2)`, before the answer's `N` would pass the size limit, or after
  4096 steps. A turn's bottom is positive and at most 2000.
- `e^t` is `(q² − p² + 2pqi)/N`, the ratio pair of a complex pair over `N`, so a line with `e^t` is evaluated over
  the complex pairs.
- `e = b` sets the base: `1` (whole turns, the default over Integer and Decimal), `-1` (half turns), `i` (quarter
  turns), `0` and `ω` (no turn: `cos` refuses), `e` (radians: IEEE's default and IEEE's only). IEEE uses `StrictMath`.
- `cos` and `sin` are built-in names and cannot be defined. `e` alone is refused (until stage 10). There is no
  certificate line for the descent's depth and bracket, which 0.1 showed.

What stage 10 settled (answering questions 2 and 3):

- `_n` is the pair `n/-1`, for a whole or decimal `n`: `_0 = 0/-1`, `_1 = 1/-1`. It is a literal, taking no step, and
  `-_n` is `-n/-1`, whose ratio is `n`. A pair over `-1` has the named form `_n` or `-_n`. `_` before anything but
  a number is refused, and so is a number beside it, `4_0`, as `2 3` is.
- Named values are keywords: `omega` is `ω`, `pi` and `π` are `π`, and `e` and `i` as before. None can be defined;
  `e` only by `e = b`. No `$` or other prefix.
- `pi` and `e` are kept as written, with no value, as a free variable is. Where one of them is the only name left, like
  terms are collected in it (`π + π` has the form `2π`), but not into `e^k`, which reads as the rotation `e^t`. No graph.
- Built-in functions are keywords too (`Builtins.NAMES`: `tan`, `atan2`, `sinh`, `arctan`, `floor`, …): always calls,
  never defined. Only `cos`, `sin` and `sqrt` are evaluated; the rest are refused as not in the engine yet. A built-in
  name may end in digits, `atan2`.
- `sqrt(a)` is `a^(1/2)`: `^` applied to `a` and the pair `1/2`, kept as written. Both are refused until `^` takes a
  pair exponent.

What stage 11 settled (the logarithm; James's answers of 2026-11-30):

- `log_b(z)` is cott-lean's `logBase`: the pair `(scale ÷ scale unit, turn ÷ turn unit)`, with `L(q + pi) = (ln N : 1,
  turn : 1)` and `N = p² + q²`. `log(z)` and `ln(z)` are `log_e(z)`, `e` being the base `e = b` set (`1` over Integer
  and Decimal, so every scale is over `0`; the classical `e` over IEEE). `log_e(z)` is `log(z)`.
- The base after `log_` is a number, a name, `ω` or a bracketed expression: `log_2`, `log_-1`, `log_i`, `log_(1 + i)`.
  `1`, `-1`, `i`, `0`, `ω` and `e` name `Base`s by their units, as `e = b` does; any other value is its own `L`
  (`Base.ofPoint`). The `_` is log's only right after `log`, so `x_0` is still `x·_0`. `log(a, b)` is refused.
- The answer is kept as written, with no step for the logarithm itself. A new value, `Value.Log`, holds two
  coordinates, each a ratio of reals kept as written (`LogTerm`: rational coefficients over `ln N`, a point's turn and
  `π`). They are the `scale` and `turn` forms, written with `ln|N|` and `turn(3 + 4i)` so as not to read as `log(z)`.
  A turn is exact at the eighths and an atom elsewhere. `log(0)` is `Lzero`, `-1/0` with turn `0/1`.
- Each coordinate's ratio projection is exact where the top is a rational multiple of the bottom. Each `ln N` is
  written over a coprime basis of the integers in it, found by gcds, with no factoring, so `log_4(8)` has ratio `3/2`
  and `log_2(3)` has none. The decimal approximation comes from the ratio, or else from doubles (`atan2/2π` for a
  turn). Over IEEE the classical `e`'s turn unit is `1 : 2π`, with `π` an atom.
- There is no separate log arithmetic: `L` has its own `+` (`Lmul`, each coordinate a fraction `+`) and its own
  sign. A number or a ratio pair times `L` multiplies each coordinate by the pair's `×`. `L / k` turns `k` over. `log`
  of a ratio pair `a/b` is `L(a) − L(b)`, which gives `Lomega` for `1/0`. The sign, the multiple and `L(a/b)` are
  uncited. `L × L` has no Lean definition and is refused (James: "refuse it for now"). So are `L + n`, `n / L`, `L^n`,
  a log as a turn, and the log of a log.

What stage 12 settled (orders of zero; James's answers of 2026-11-30):

- `0^(a/b)` with a pair exponent is cott-lean's `zeroPow`, `Z(1, (a, b))`: a coefficient and an order of zero, the
  order an unquotiented pair of integers, `ω` and `Ω` included. `ω^(a/b)` is `Z(1, (−a, b))` (`monoPow`). Only a pair
  exponent makes one: `0^2` is still the ratio pair's power, and no literal `0` is read as `1·0¹` (`germ` is not used).
  `sqrt(0)` is `0^(1/2)`. A new value, `Value.ZeroOrder`, holds the coefficient, a number or a ratio pair of the number
  type (`ZOver`), and the order.
- Its product is `Z`'s: coefficients multiply in the engine's own arithmetic, orders add with fraction `+`, never
  reduced, so `0^(1/2)·0^(1/2)` is `0^(4/4)` and `0^ω·0^ω` is `0^(0/0)`. A number `k` is `Z(k, 0)`, the sign is in the
  coefficient (`−0 = (−1)·0`), a whole power is the product (`Z.pow_def`), and a pair power multiplies the order
  coordinatewise on a coefficient of `1` (`monoPow`).
- It is written `c·0^(a/b)`, the order always as a pair. Its forms are `coefficient` and `order`, and its projections
  cott-lean's two quotients, `ratio` and `direction`. It has no decimal.
- **Nothing is refused** (James: "Nothing should ever be refused. It just doesn't evaluate/simplify."). A zero order
  has no sum or quotient in cott-lean yet, so `+`, `−` and `/` with one, a coefficient other than `1` to a pair power,
  and a zero order as an exponent, a turn or a logarithm's argument are left as written: the operation stands with its
  operands' values in it, and the line has no value, as with a free variable (`Unevaluated`). A pair exponent in an
  expression with a free variable no longer refuses the line, so `x^(1/2)` is left as written.
- Every earlier refusal that only meant "not built yet" is converted too: a negative, pair or non-whole exponent, `i` in
  an exponent or a turn, a turn over `0` or below it, `cos` or `log` in a base with no rule for it (`e = 0`, `ω`, and `e`
  over Integer or Decimal), the built-ins not evaluated (`tan`, `floor`, …), and every log refusal of stage 11. Still
  refused: syntax errors, argument counts, size limits, a definition that reaches itself or names a built-in, `e = b`
  for no base, a decimal typed over Integer (an open choice), and equations.

What stage 13 settled (sums of zero orders and the residual; James's answers of 2026-11-30):

- A sum of zero orders keeps every order (James: "All orders should be kept. Dropping the lowest one is a quotient."),
  so cott-lean's `Residual.add`, which keeps only the lower order, is not followed there. A new value, `Value.ZeroSum`,
  holds two terms or more in the order they were written; a number or a ratio pair is a term at the order `0/1`.
- Terms whose orders are the same pair add their coefficients (James: `0^(1/2) + 0^(1/2) = 2*(0^(1/2))`), with
  fraction `+` on ratio coefficients. Orders with one ratio and different pairs stay apart. A product and a whole power
  of a sum distribute over its terms (`value_mul_add`, on values), and a sign goes to each term. Division by a zero
  order is left as written (James).
- A new modeset, **Cancellation**: `erase` (the default, every earlier stage) or `keep`. Under `keep` an exact
  cancellation of two well-formed terms at one order leaves the residual `0·x`, the first term one order up
  (`add_neg_self`, `cancel_eq`, `WF`), which then joins the sum at its own order. Under `erase` it leaves a coefficient
  of `0`. Nothing changes in tables 01–12 but two stage 12 rows, which now sum.
- A sum whose orders are all whole and not negative shows its standard part (`st`). James also asked whether
  `0^(1/2)` is `0·e^(iπ/2)`; settled in stage 17 as a quotient, with nothing built.

What stage 14 settled (the logarithm in base 0; James's answers of 2026-11-30):

- `log_0(z)`, and `log(z)` with `e = 0`, is cott-lean's `E = log₀ Z` (James chose it over `log_0(z) = 0^z`, which
  carries `+` to `·`, the law of `0^z`): `E(c, q) = q − 0·ln c`, kept as written with `E` as its form, the order the
  pair as written and `ln c` as `ln|c|`. It replaces stage 11's base-`0` L pair. A new value, `Value.ZeroLog`, holds
  the zero order it is the logarithm of. `log_0(0) = 1` (`logZero_zero`).
- `E + E` is `Z`'s product (`E_add`, and `E_add_zero` at a coefficient `0`), `k·E` its whole power (`E_nsmul`),
  `E + r` its order shifted (`E_add_C`), and `E(q, 0)/E(p, 0)` is `log_p(q)` (`E_eq_B_mul`). Everything else is left
  as written, among it a negative or complex coefficient, since cott-lean's `ln` reads one by its magnitude
  (the recommended option; James did not choose between them).

What stage 15 settled (the hidden channels, cott-lean's `T/Channels.lean`; James's answers of 2026-11-30):

- A real ratio pair shows each reading with its hidden channel, as projections after the ray and ratio: the
  **coefficient**, the `k` with the pair `k` times the ratio's own pair (`Q_scaleBy`; none for `0/0` or without a
  gcd), **D** `= q − p`, and the **offset** `p`, so the pair is `(0, D)` shifted by it (`eq_shiftBy_D`). Each reading
  with its channel gives back the pair. A complex pair has none of them.
- `scale(k, x) = (k·p, k·q)` and `shift(t, x) = (p + t, q + t)` are built in as keywords, on the coordinates rather
  than through `+` and `·`, so `scale(2, 3/1)` is `6/2` where `2·(3/1)` is `6/1`. A whole number is `n/1`; `k` and `t`
  are numbers, and anything else is left as written.

What stage 16 settled (the rest of the zero files; James's answers of 2026-11-30):

- What was left of `ZeroScale`, `ZeroPoint`, `ZeroOver`, `ZeroAlgebra`, `Residual` and `ResidualProjection` is
  readings, all built as projections; no value changes. Complex coefficients and `0^Ω` already worked from stage 12.
- A zero order with a number coefficient other than `0` reads **log** (`ZT.log`: `ln N(c)` and the turn, the order
  kept whole) and **polar** (`ZT.polar`: the turn, and the scale ratio `ln N(c) : 1`, `−1 : 0` or `1 : 0` by the
  order's sign; none where `b = 0`). Turns are in turns, not `Real.Angle`'s radians.
- A zero order or sum with whole orders `(n, 1)` and real number coefficients reads **under ⊗, ⊚, + and \*** as a
  traction pair (`toUnit`; `Z`'s zero to traction's `ω` in the `qtimes` rows, to traction's `0` under `*`). A sum's
  image is its terms' added coordinatewise (uncited); the `+` and `*` rows follow the file's prose, with no Lean
  definition. `+` and `*` give no image for a negative order.
- `E(q, 0)/E(p, 0)` keeps a mark, `Value.Log.zeroRatio`, and reads its **direction** (`zeroRatio_arg`): the turn of
  `ln q + i·ln p` plus half a turn, exact on the axes and diagonals. Any operation on it drops the mark.
- A ratio pair with a `0` in it reads its **germ** (`ZeroOver.germ`), the `0` as `Z`'s zero: `0/2` is `1/2·0^(1/1)`,
  `0/0` is `1/1·0^(0/1)`. James chose a projection only; stage 12's choice that no literal `0` is read as `1·0¹`
  stands for values.

What stage 17 settled (cott-lean's `T/Split.lean`; James's answers of 2026-12-03):

- **Citations come back where convenient** (James: "Lean citations where convenient"), which settles open question 1.
  `@Lean` names the cott-lean declarations a class or method follows, in full or by its last parts. `CitationTest`
  checks each one against cott-lean's `declarations.txt` but does not require a citation anywhere. The tables are
  still the reference for what the engine answers. The first run found two names that had drifted in the javadoc,
  `Residual.add_of_cancel` and `Residual.add_of_ne`, which are `Residual.R.…`.
- **`0^(1/2)` and `0·e^(iπ/2)`**: James confirmed it is a quotient. `0^(1/2)` squares to `0^(4/4)`, and reaches `0¹`
  only through the ratio quotient (cott-lean's commit on `0^Ω`). The value stays `0^(1/2)`, so nothing is built for it.
- **A quotient with its residual kept.** Each operation that forgets something keeps it beside the answer, as a
  form, where that operation is the whole line (`Context.beside`). Inside a larger expression its answer is just an
  operand.
- `floor(x)`, `mod(a, b)`/`mod(a/b)` and `gcd(a, b)`/`gcd(a/b)` are evaluated. `mod` reads the pair `(a, b)`, not
  its ratio: it is floored with `b`'s sign and carries the size (`OrderPair.mod`, `mod_split`). `floor` ignores the
  size (`floorQuot_split`). Each keeps the other beside it (`a_eq_floorQuot_mod`), and both are left as written at
  `b = 0`. `gcd` writes Euclid's walk as its steps and keeps the pair it ends at, `(±k, 0)` (`euclid_size`). Only
  whole numbers walk. `ceil`, `round` and `lcm` have no rule in cott-lean and stay as written.
- `log_b(z)` for a whole point with size `k > 1` and a ray that is not a unit keeps the size and the scale split
  `ln N₀ + ln k²` beside it (`logScale_split`), and the ray's turn where the turn is written out (`turn_split`).
- `log(x) + log(y)` in one base, for two whole points that are not `0`, keeps beside it the carry `⊗` drops
  (`T.carry`, `turn_otimes_carry`), but only where the carry is not `0`.
- **Stage 15's coefficient stays as it is.** cott-lean's size is `k = gcd > 0`, and the ratio forgets the sign as a
  further residual. The coefficient is that size with the sign the ratio's own pair leaves, so the two agree and no
  row changes.

Two spellings, after stage 17 (James asked for them on 2026-12-04, as an experiment):

- **`a % b`** is the remainder, a new `Expr.Mod`, written as `×` and `/` are: at their precedence, from the left. It
  is the same operation as the call `mod(a, b)`, which stays as another spelling, and its step is `remainder`. A pair
  operand (`7/2 % 3`) has no rule and is left as written, and a remainder is not a polynomial.
- **`log(b, z)`** is `log_b(z)`: the base first, then the argument, at the same operands, kept as written. `ln` takes
  no base. For the carry, `log(b, z)` and `log_b(z)` with one `b` written are in one base.

### Stages

| stage | adds | done when |
|---|---|---|
| 0 ✓ | skeleton: `Session`, `Answer`, `Analysis` of a bare integer, REPL, table-test harness | `7` answers with one form and one approximation |
| 1 ✓ | `+`, `−`, unary `−` over Integer | its table passes |
| 2 ✓ | `×`, juxtaposition | the same |
| 3 ✓ | `/`, including by `0`: unreduced pairs, lowest terms, projections, `ω` | the same; **the front ends move here** |
| 4 ✓ | Decimal and IEEE carriers through stages 1–3 | the stage 1–3 tables pass in each carrier |
| 5 ✓ | `^` with whole exponents | its table passes |
| 6 ✓ | variables, definitions, functions; `Graph` for polynomials | intercepts and extrema of quadratics are exact |
| 7 ✓ | rational functions: asymptotes, blow-ups, holes | the same |
| 8 ✓ | `i` | its table passes |
| 9 ✓ | trig in turns with `e = b` | its table passes |
| 10 ✓ | `_n`, named values and built-in names as keywords, `sqrt` | its table passes |
| 11 ✓ | the logarithm, `log_b(z)`, `log`, `ln`, and `L`'s own `+` and multiple | its table passes |
| 12 ✓ | orders of zero, `0^(a/b)`: `Z`'s product, powers and readings; no rule is left as written | its table passes |
| 13 ✓ | sums of zero orders, every order kept; the cancellation setting, erase or keep the residual | its table passes |
| 14 ✓ | the logarithm in base 0, `E = log₀ Z`, and `B` | its table passes |
| 15 ✓ | the hidden channels: the ratio's coefficient, `D` and its offset; `scale(k, x)` and `shift(t, x)` | its table passes |
| 16 ✓ | the rest of the zero files, as readings: `ZT`'s log and polar, the traction-product images, `B`'s direction, germ | its table passes |
| 17 ✓ | a quotient with its residual kept: `floor`, `mod`, `gcd` as Euclid's walk, the size in `log_b`, the turn's carry; `@Lean` citations | its table passes |

---

## Open questions

1. ~~**Citations.**~~ Settled in stage 17: `@Lean` where convenient, checked by `CitationTest`; the tables stay the reference.
2. ~~**`_0` and `_1`.**~~ Settled in stage 10: `_n = n/-1`.
3. ~~**`ω` as input.**~~ Settled in stage 10: `ω` or `omega`.
4. **When the front ends move.** After stage 3 is my suggestion; earlier means writing against an API that is still
   changing.
