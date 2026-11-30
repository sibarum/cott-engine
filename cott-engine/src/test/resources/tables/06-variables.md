# Stage 6: variables, definitions, functions, and the graph of a polynomial

A name that is not defined is a free variable. An expression with one is evaluated as far as it goes: every part with
no variable in it is worked out, with its steps, and the rest is left as written. It has no value, so no
approximations, and an answer with exactly one free variable has a graph.

`a = 3` defines a value and `f(x) = x^2 + 1` a function. Both are kept as written and put in where they are used, each
use a step: `substitute` for a value, `apply` for a function.

The graph is worked out from the expression's polynomial, its coefficients collected by `+`, `−`, `×`, `/` by a
number, and `^` by a whole number, all as in stages 1–5. A quadratic's features come from the usual formulas, in pair
arithmetic, never reduced:

```
roots     (-b ± √D)/(2a)    D = b² − 4ac; √D worked out where D is a square, written √D where it is not
vertex    (-b/(2a), -D/(4a))
line      root -c/b
```

**Table format, new in this stage:**

- `input` may hold several lines, joined by `; `, typed in order at one session. The last line's answer is checked.
- `answer` may be `defined: <the definition as written>`.
- `graph` is the graph's features, `—` where there is no graph: `x-intercepts`, in order along the line, `y-intercept`,
  and `extrema`, each `min (x, y)` or `max (x, y)`. A coordinate found numerically is written `≈` and its double.

## integer

A free variable. The parts with no variable are worked out; the rest is as written.

| input | answer | forms | approximations | steps | rung |
|---|---|---|---|---|---|
| x | x | as written: x | — | — | exact |
| 2x^2 + 4x + 2 | 2x^2 + 4x + 2 | as written: 2x^2 + 4x + 2 | — | — | exact |
| x + 2·3 | x + 6 | as written: x + 6 | — | multiply: x + 2·3 → x + 6 | exact |
| (1 + 2)x | 3x | | — | add: (1 + 2)x → 3x | exact |
| x^(1 + 1) | x^2 | | — | add: x^(1 + 1) → x^2 | exact |
| x + y | x + y | as written: x + y | — | — | exact |
| 2x/4 | 2x/4 | | — | — | exact |

## integer

The polynomial, as a second form where it is written differently: collected, highest power first. The first form is
always what was written.

| input | answer | forms |
|---|---|---|
| (x + 1)^2 | (x + 1)^2 | as written: (x + 1)^2; polynomial: x^2 + 2x + 1 |
| 2(x + 3) | 2(x + 3) | as written: 2(x + 3); polynomial: 2x + 6 |
| 1 + x | 1 + x | as written: 1 + x; polynomial: x + 1 |
| x + x | x + x | as written: x + x; polynomial: 2x |
| x/2 + 1 | x/2 + 1 | as written: x/2 + 1; polynomial: (1/2)x + 1 |
| x^2 + 2x + 1 | x^2 + 2x + 1 | as written: x^2 + 2x + 1 |

## integer

The graph of a quadratic, every feature exact.

| input | graph |
|---|---|
| x^2 - 1 | x-intercepts: -2/2, 2/2; y-intercept: -1; extrema: min (0/2, -4/4) |
| x^2 + x - 6 | x-intercepts: -6/2, 4/2; y-intercept: -6; extrema: min (-1/2, -25/4) |
| x^2 - 2x + 1 | x-intercepts: 2/2; y-intercept: 1; extrema: min (2/2, 0/4) |
| 2x^2 + 4x + 2 | x-intercepts: -4/4; y-intercept: 2; extrema: min (-4/4, 0/8) |
| -x^2 + 4 | x-intercepts: 4/(-2), -4/(-2); y-intercept: 4; extrema: max (0/(-2), -16/(-4)) |
| x^2 - 2 | x-intercepts: (0 - √8)/2, (0 + √8)/2; y-intercept: -2; extrema: min (0/2, -8/4) |
| x^2 + x - 1 | x-intercepts: (-1 - √5)/2, (-1 + √5)/2; y-intercept: -1; extrema: min (-1/2, -5/4) |
| x^2 + 1 | x-intercepts: —; y-intercept: 1; extrema: min (0/2, 4/4) |
| (x + 1)^2 | x-intercepts: -2/2; y-intercept: 1; extrema: min (-2/2, 0/4) |
| t^2 - 1 | x-intercepts: -2/2, 2/2; y-intercept: -1; extrema: min (0/2, -4/4) |

## integer

A line, and a constant.

| input | graph |
|---|---|
| 2x + 1 | x-intercepts: -1/2; y-intercept: 1; extrema: — |
| x + 2·3 | x-intercepts: -6/1; y-intercept: 6; extrema: — |
| 2(x + 3) | x-intercepts: -6/2; y-intercept: 6; extrema: — |
| x/2 + 1 | x-intercepts: -2/1; y-intercept: 1; extrema: — |
| x | x-intercepts: 0/1; y-intercept: 0; extrema: — |

## integer

A cubic and above. Roots and extrema are found numerically, to the nearest double, except an extremum's `x`, which is
the root of a quadratic and exact. These digits are to be checked when it is built.

| input | graph |
|---|---|
| x^3 - x | x-intercepts: ≈-1, ≈0, ≈1; y-intercept: 0; extrema: max ((0 - √12)/6, ≈0.3849001794597505), min ((0 + √12)/6, ≈-0.3849001794597505) |
| x^3 - 2 | x-intercepts: ≈1.2599210498948732; y-intercept: -2; extrema: — |

## integer

No graph: more than one free variable, or not a polynomial. A quotient by a variable has a graph since stage 7
(`07-rational.md`); a coefficient over 0 still has none.
A quadratic with a pair for a coefficient has no graph yet either, since its `√D` would be the root of a pair.

| input | answer | graph |
|---|---|---|
| x + y | x + y | — |
| 2^x | 2^x | — |
| x^x | x^x | — |
| x^2/2 - 1 | x^2/2 - 1 | — |
| x/0 + 1 | x/0 + 1 | — |

## integer

Where collecting the polynomial erases what was written: a term that cancels, a factor of one, `(-x)(-x)` as `x^2`, a
power of zero. As in stages 1, 2 and 5 this is the Integer's regime, and keeping them is the invariant-tracking switch
(stage 11+), not a ruling. The first form keeps what was written either way.

| input | forms | graph |
|---|---|---|
| (x + 1)(x - 1) | as written: (x + 1)(x - 1); polynomial: x^2 - 1 | x-intercepts: -2/2, 2/2; y-intercept: -1; extrema: min (0/2, -4/4) |
| (-x)(-x) | as written: -x(-x); polynomial: x^2 | x-intercepts: 0/2; y-intercept: 0; extrema: min (0/2, 0/4) |
| 1x | as written: 1x; polynomial: x | x-intercepts: 0/1; y-intercept: 0; extrema: — |
| 0x^2 + x | as written: 0x^2 + x; polynomial: x | x-intercepts: 0/1; y-intercept: 0; extrema: — |
| x^0 | as written: x^0; polynomial: 1 | x-intercepts: —; y-intercept: 1; extrema: — |
| x - x | as written: x - x; polynomial: 0 | x-intercepts: every x; y-intercept: 0; extrema: — |

## integer

Definitions. A value or a function is kept as written and put in where it is used.

| input | answer | steps |
|---|---|---|
| a = 3 | defined: a = 3 | |
| a = 1/0 | defined: a = 1/0 | |
| f(x) = x^2 + 1 | defined: f(x) = x^2 + 1 | |
| a = 3; a + 1 | 4 | substitute: a + 1 → 3 + 1; add: 3 + 1 → 4 |
| a = 1 + 2; 2a | 6 | substitute: 2a → 2(1 + 2); add: 2(1 + 2) → 2·3; multiply: 2·3 → 6 |
| a = 3; ax | 3x | substitute: a·x → 3x |
| a = 1; a = 2; a | 2 | substitute: a → 2 |
| f(x) = x^2 + 1; f(3) | 10 | apply: f(3) → 3^2 + 1; power: 3^2 + 1 → 9 + 1; add: 9 + 1 → 10 |
| f(x) = x^2 + 1; f(1/2) | 5/4 | apply: f(1/2) → (1/2)^2 + 1; power: (1/2)^2 + 1 → 1/4 + 1; add: 1/4 + 1 → 5/4 |
| f(x) = x^2; f(1 + 1) | 4 | apply: f(1 + 1) → (1 + 1)^2; add: (1 + 1)^2 → 2^2; power: 2^2 → 4 |
| f(x) = x^2; g(x) = f(x) + 1; g(2) | 5 | apply: g(2) → f(2) + 1; apply: f(2) + 1 → 2^2 + 1; power: 2^2 + 1 → 4 + 1; add: 4 + 1 → 5 |
| h(x, y) = x - y; h(5, 2) | 3 | apply: h(5, 2) → 5 - 2; subtract: 5 - 2 → 3 |
| f(x) = x^2 + 1; f(x) | x^2 + 1 | apply: f(x) → x^2 + 1 |
| f(x) = x^2 + 1; f(2t) | (2t)^2 + 1 | apply: f(2t) → (2t)^2 + 1 |

## integer

A function's graph is its body's.

| input | graph |
|---|---|
| f(x) = x^2 - 1; f(x) | x-intercepts: -2/2, 2/2; y-intercept: -1; extrema: min (0/2, -4/4) |
| a = 2; x^2 - a | x-intercepts: (0 - √8)/2, (0 + √8)/2; y-intercept: -2; extrema: min (0/2, -8/4) |

## integer

Refused.

| input | answer |
|---|---|
| a = a + 1 | refused: a is defined in terms of itself |
| f(x) = f(x) + 1 | refused: f is defined in terms of itself |
| h(x, y) = x + y; h(1) | refused: h takes 2 arguments |
| x^-1 | refused: a negative exponent is not in the engine yet |
| x^(1/2) | refused: an exponent that is a pair is not in the engine yet |
| x^2 + y^2 == 1 | refused: equations are not in the engine yet |
| i = 2 | refused: 'i' |

## ieee64

The same features over IEEE, each up to error. IEEE keeps `-0`, so `-b` for a `b` of `0` is `-0`.

| input | graph | rung |
|---|---|---|
| x^2 - 1 | x-intercepts: -2/2, 2/2; y-intercept: -1; extrema: min (-0/2, -4/4) | up to error |
