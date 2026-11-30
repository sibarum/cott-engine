# Stage 7: a quotient of polynomials, and where its graph blows up or has a hole

A quotient by an expression in the variable is a pair of polynomials, collected in the same pair arithmetic as `/`
makes for numbers, never reduced:

```
P₁/Q₁ + P₂/Q₂ = (P₁Q₂ + P₂Q₁)/(Q₁Q₂)      so 1/x + 1/x is 2x/x^2, not 2/x
P₁/Q₁ · P₂/Q₂ = (P₁P₂)/(Q₁Q₂)
```

So at each `x` the graph's value is the pair the expression itself gives there, and where the bottom is `0` it is a pair
over `0`:

- a **blow-up** is where the bottom is `0` and the top is not: the value is `p/0`, which is `ω` as a ratio.
- a **hole** is where both are `0`: the value is `0/0`. Beside it is the value the curve passes through, the first
  `P⁽ᵏ⁾/Q⁽ᵏ⁾` at that `x` with either side not `0`, which may itself be over `0` (`1/x + 1/x` passes through `4/0` at
  its hole: the curve blows up there, but the engine's own value is `0/0`).
- an **asymptote** is the line the curve approaches far out: `y = 0` when the top's degree is lower, the leading
  coefficients' pair when the degrees are equal, and a slanted line when the top's is one higher.

The coordinates come as in stage 6: a root of a line or a quadratic is its formula's pair, unreduced. A `y`, at a turn
or where `x` is `0`, is the expression as written evaluated at that `x`. A `y` at an `x` written with `√` is found
numerically. A quotient by a cubic or above has no graph yet.

**Table format, new in this stage:** the `graph` cell goes on, after `extrema`, with `asymptotes`, `blow-ups` (each an
`x`) and `holes` (each `(x, passes)`), each only where there is one.

## integer

The form the quotient is collected to, where it is written differently.

| input | answer | forms |
|---|---|---|
| 1/x | 1/x | as written: 1/x |
| (x + 1)/(x - 1) | (x + 1)/(x - 1) | as written: (x + 1)/(x - 1) |
| 1/x + 1/x | 1/x + 1/x | as written: 1/x + 1/x; rational: 2x/x^2 |
| x/(x + 1) + 1 | x/(x + 1) + 1 | as written: x/(x + 1) + 1; rational: (2x + 1)/(x + 1) |
| x/(1 + 1) | x/2 | as written: x/2; polynomial: (1/2)x |
| 2/(2x) | 2/(2x) | as written: 2/(2x) |

## integer

Blow-ups.

| input | graph |
|---|---|
| 1/x | x-intercepts: —; y-intercept: 1/0; extrema: —; asymptotes: y = 0; blow-ups: 0/1 |
| 1/(x - 1) | x-intercepts: —; y-intercept: 1/(-1); extrema: —; asymptotes: y = 0; blow-ups: 1/1 |
| (x + 1)/(x - 1) | x-intercepts: -1/1; y-intercept: 1/(-1); extrema: —; asymptotes: y = 1/1; blow-ups: 1/1 |
| 1/(x^2 - 1) | x-intercepts: —; y-intercept: 1/(-1); extrema: max (0/(-2), 4/(-4)); asymptotes: y = 0; blow-ups: -2/2, 2/2 |
| 1/(x^2 - 2) | x-intercepts: —; y-intercept: 1/(-2); extrema: max (0/(-2), 4/(-8)); asymptotes: y = 0; blow-ups: (0 - √8)/2, (0 + √8)/2 |
| (x^2 + 1)/x | x-intercepts: —; y-intercept: 1/0; extrema: max (-2/2, 16/(-8)), min (2/2, 16/8); asymptotes: y = (1/1)x; blow-ups: 0/1 |

## integer

No blow-up: the bottom is never `0`.

| input | graph |
|---|---|
| 1/(x^2 + 1) | x-intercepts: —; y-intercept: 1/1; extrema: max (0/(-2), 4/4); asymptotes: y = 0 |
| x/(x^2 + 1) | x-intercepts: 0/1; y-intercept: 0/1; extrema: min (2/(-2), 8/(-16)), max (-2/(-2), -8/(-16)); asymptotes: y = 0 |
| (x + 1)/(x^2 + 1) | x-intercepts: -1/1; y-intercept: 1/1; extrema: min ((2 + √8)/(-2), ≈-0.20710678118654752), max ((2 - √8)/(-2), ≈1.2071067811865477); asymptotes: y = 0 |

The last row's `y` digits are each the expression evaluated in doubles at a rounded `x`, so the second is 2 off in the last digit from
`(1 + √2)/2`, which is `1.2071067811865475` as a double.

## integer

Holes: `0/0` where the top and the bottom are both `0`.

| input | graph |
|---|---|
| x/x | x-intercepts: —; y-intercept: 0/0; extrema: —; asymptotes: y = 1/1; holes: (0/1, 1/1) |
| (x^2 - 1)/(x - 1) | x-intercepts: -2/2; y-intercept: -1/(-1); extrema: —; asymptotes: y = (1/1)x + 1/1; holes: (1/1, 2/1) |
| x/x^2 | x-intercepts: —; y-intercept: 0/0; extrema: —; asymptotes: y = 0; holes: (0/2, 2/0) |
| 1/x + 1/x | x-intercepts: —; y-intercept: 0/0; extrema: —; asymptotes: y = 0; holes: (0/2, 4/0) |
| (x^2 - 2)/(x^2 - 2) | x-intercepts: —; y-intercept: -2/(-2); extrema: —; asymptotes: y = 1/1; holes: ((0 - √8)/2, ≈1), ((0 + √8)/2, ≈1) |

## integer

Where collecting erases a term that cancels, as in stage 6: `1/x - 1/(x + 1)` is `(1·(x + 1) - 1·x)/(x(x + 1))`, whose
top collects to `1`. The Integer's regime, and the invariant-tracking switch (stage 11+), not a ruling.

| input | forms | graph |
|---|---|---|
| 1/x - 1/(x + 1) | as written: 1/x - 1/(x + 1); rational: 1/(x^2 + x) | x-intercepts: —; y-intercept: 1/0; extrema: max (1/(-2), 4/(-1)); asymptotes: y = 0; blow-ups: -2/2, 0/2 |

## integer

No graph yet.

| input | answer | graph |
|---|---|---|
| 1/(x^3 - x) | 1/(x^3 - x) | — |
| (x + y)/x | (x + y)/x | — |
| x/0 + 1 | x/0 + 1 | — |
| 1/x^-1 | refused: a negative exponent is not in the engine yet | |

## ieee64

| input | graph | rung |
|---|---|---|
| 1/x | x-intercepts: —; y-intercept: 1/0; extrema: —; asymptotes: y = 0; blow-ups: -0/1 | up to error |
