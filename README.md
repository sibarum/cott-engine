# cott-engine

[![Build and check citations](https://github.com/sibarum/cott-engine/actions/workflows/build.yml/badge.svg)](https://github.com/sibarum/cott-engine/actions/workflows/build.yml)

The traction calculator: an ordinary-looking calculator that divides by zero and gives indeterminate
forms a value, without error or contradiction. Under it is traction, the number model formalized and
proven in [cott-lean](https://github.com/sibarum/cott-lean).

## Status: being rebuilt

0.2.0 is a rebuild, planned in [docs/overhaul.md](docs/overhaul.md). Input is ordinary maths notation, and every answer
is an analysis: the exact value, other exact forms, projections, decimal approximations, the steps taken, and, for a
function of one variable, its graph's features. Operations are added one at a time, each fully tested before the next.

What is here now:

- `sibarum.cott.notation`: the parser and the expression tree. It reads `2x^2+4x+2`, `ω(2x)`, `f(x) = x²` and
  `x^2 + y^2 == 1`.
- `sibarum.cott.number`: the number types the values are built on, Integer, Decimal and IEEE 64-bit, each within a
  size limit.
- `sibarum.cott.session`: `Session`, the front door: one line in, one `Answer` out, never an exception.
- `sibarum.cott.analysis`: `Analysis`, everything said about an expression, its `Graph`, and `Rung`, how much of the value an
  answer keeps.
- `sibarum.cott.eval`: the evaluator and the table of operations: so far `+`, `−`, a sign, `×`, `/` and `^`, over every
  number type.
- `sibarum.cott.repl`: the prompt.

So far the engine adds, subtracts, multiplies, divides (by zero included) and raises to a whole power, in each number
type, showing each step. It keeps definitions, `a = 3` and `f(x) = x^2 + 1`, leaves a free variable as written, and
gives the graph of a polynomial or a quotient of polynomials in one variable: its intercepts, turning points and
asymptotes, and where its value is a pair over 0, a blow-up (`1/x` at 0) or a hole (`x/x` at 0). `i` is the complex pair
`q + pi`: `(1 + 2i)(3 + 4i)` is `-5 + 10i`, and a quotient with `i` stays a pair, `(3 + 4i)/(1 + 2i)`. `cos`, `sin` and
`e^t` count in turns by default (`e = 1`; `e = b` changes the unit) and answer with an exact point on the circle:
`cos(1/4)` is `0/2`, and `cos(1/6)` is a pair within 16 digits of `1/2`. `log_b(z)` is the logarithm as a pair, a
scale and a turn, each over the base's unit and kept as written: `log_4(8)` has the scale `ln|64|/ln|16|`, whose ratio
is `3/2`. `log(b, z)` is `log_b(z)` written another way. `log(z)` and `ln(z)` take the base `e = b` sets. `0^(a/b)` is a coefficient and an order of zero, the order kept
as an unreduced pair: `0^(1/2)·0^(1/2)` is `0^(4/4)`, and `0^ω·0^ω` is `0^(0/0)`.
A sum of them keeps every order, `1 + 0^(1/2)`, and with the cancellation setting on `keep`, `1 − 1` is the residual `0^(1/1)`, the `1` kept one order up. `log_0(z)` is the logarithm in base `0`, `q − 0·ln c` for `c·0^q`. A zero order also shows cott-lean's other readings of it: its log and polar readings, and what it reads as in each of traction's products (`0^(2/1)` is `0/(-1)` under `⊗`). A quotient of two zero logarithms shows its direction, and a pair with a `0` in it shows its germ (`0/2` reads `1/2·0^(1/1)`).
A quotient is an unreduced pair, `2/4`, shown with its name where it has one and its ray and ratio, and with each
reading's hidden channel: the ratio's coefficient (`6/2` is `2` times `3/1`), and `D = q − p` with its offset `p`.
`scale(k, x)` and `shift(t, x)` move a pair along those channels, `scale(2, 3/1)` is `6/2` and `shift(1, 6/2)` is `7/3`. An operation that forgets something keeps it beside
its answer: `floor(7/3)` is `2` with the remainder `1`, `14 % 6` is `2` with the floor `2`, `gcd(2, 4)` walks
Euclid's steps to `2/0`, `log(6 + 2i)` shows its size `2` and its scale split `ln|10| + ln|4|`, and
`log(-1) + log(-1)` shows the whole turn its sum carries. Anything with no
rule yet is left as written, not refused. Each stage's tests are Markdown tables in `cott-engine/src/test/resources/tables`, meant to be read.

```
> 1 + 2 + 3
= 6
    decimal   6
    rung      exact
    add: 1 + 2 + 3 → 3 + 3
    add: 3 + 3 → 6
> 2^-1
! a negative exponent is not in the engine yet
```

`mvn -q compile exec:exec` from the repository's root runs the prompt, and `mvn test` runs the tests. Where the code
cites cott-lean with `@Lean`, `CitationTest` checks each name against cott-lean's `declarations.txt`, so cott-lean
must be checked out beside this repository.

`mvn -Pnative -DskipTests package` builds the prompt as one native executable, `cott-engine/target/cott.exe` on Windows
(`cott` elsewhere), which starts at once and needs no Java to run. It needs GraalVM as `JAVA_HOME`, and on Windows
Visual Studio's C++ build tools. Lines can be piped into it as into the prompt above.

## History

The 0.1 engine, with its pair notation (`Q(1, 2)`, `C(p, q)`), is in this repository's history before the commit that
deleted it. The history before that, under an earlier and different theory, is kept at the tag
`archive/cott-pre-traction`.
