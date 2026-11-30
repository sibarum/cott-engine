# Stage 12: orders of zero, c·0^(a/b)

A zero raised to a pair is cott-lean's `Z(c, (a, b))` (`CottLean/T/ZeroScale.lean`, `T/ZeroOver.lean`): the value
`c·0^(a/b)`, a **coefficient** `c` and an **order** of zero `(a, b)`. The order is an unquotiented pair of integers, so
`0^(2/4)` is not `0^(1/2)`, and its bottom may be `0`: `0^ω` has the order `1/0`, and `0^(0/0)` is `0^Ω`.

```
0^(a/b)            = Z(1, (a, b))              zeroPow, ω and Ω included
ω^(a/b)            = Z(1, (−a, b))             monoPow on ω = Z(1, (−1, 1)): 0^(−1, 2) = ω^(1, 2)
Z(c, q) · Z(d, r)  = Z(c·d, q + r)             (a, b) + (c, d) = (ad + cb, bd), fraction + on the orders
k · Z(c, q)        = Z(k·c, q)                 k is Z(k, 0)
−Z(c, q)           = Z(−c, q)                  −0 = (−1)·0, the sign in the coefficient
Z(c, q)^n          = Z(c^n, n·q)               a whole n: Z's own product, n times
Z(1, (a, b))^(r/s) = Z(1, (a·r, b·s))          monoPow, coefficient 1 only
```

Only a pair exponent makes an order: `0^2` is still the ratio pair's power, `0`. `sqrt(0)` is `0^(1/2)`. A coefficient
is a number or a ratio pair of the number type, multiplied in the engine's own arithmetic (`ZOver`).

Nothing reduces. `0^(1/2)·0^(1/2)` is `0^(4/4)`, not `0^1`, and `(0^(1/2))^(2/1)` is `0^(2/2)`, apart from it.
`0^(1/2)·0^(-1/2)` is `0^(0/4)`, not `1`: the reciprocal law holds only through the ratio. `0^ω·0^ω` is `0^Ω`, as two
scales over `0` add to `0 : 0`, and `0^Ω` takes every order it meets.

Two quotients read the value, each with what it identifies:

- **ratio** (`Z.ratio`): the order by its value `a/b`, any non-zero multiple. None at a bottom of `0`.
- **direction** (`Z.direction`): positive multiples only, the half-plane kept in the coefficient's sign, so
  `0^(-1/-1)` reads `-0^1` where the ratio reads `0^1`. At a bottom of `0` the order is dropped and the coefficient
  takes the sign opposite `a`'s: `0^ω` reads `-1`, `0^(-1/0)` reads `1`. None for `0^Ω`.

cott-lean gives a zero order no quotient yet, and no rule for a coefficient other than `1` to a pair power. (Its sum is
stage 13's, `13-residual.md`.) Those are left as written, not refused: the line has no value, and everything around them is still worked out.

## integer

Entry: a zero, or `ω`, raised to a pair.

| input | answer | forms | projections | approximations | steps |
|---|---|---|---|---|---|
| 0^(1/2) | 0^(1/2) | as written: 0^(1/2); coefficient: 1; order: 1/2 | ratio: 0^(1/2); direction: 0^(1/2); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | — | — |
| 0^(2/4) | 0^(2/4) | as written: 0^(2/4); coefficient: 1; order: 2/4 | ratio: 0^(1/2); direction: 0^(1/2); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | — | — |
| 0^(-1/-1) | 0^(-1/(-1)) | as written: 0^(-1/(-1)); coefficient: 1; order: -1/(-1) | ratio: 0^1; direction: -0^1; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | — | — |
| 0^(0/1) | 0^(0/1) | | ratio: 1; direction: 1; log scale: 0; log turn: 0; polar scale: 0/1; polar turn: 0; under ⊗: 0/1; under ⊚: 0/1; under +: 0/1; under *: 1/1 | — | — |
| 0^(0/-1) | 0^(0/(-1)) | | ratio: 1; direction: -1; log scale: 0; log turn: 0; polar scale: 0/1; polar turn: 0 | — | — |
| 0^ω | 0^(1/0) | as written: 0^(1/0); coefficient: 1; order: 1/0 | direction: -1; log scale: 0; log turn: 0 | — | power: 0^ω → 0^(1/0) |
| 0^(-1/0) | 0^(-1/0) | | direction: 1; log scale: 0; log turn: 0 | — | — |
| 0^(0/0) | 0^(0/0) | as written: 0^(0/0); coefficient: 1; order: 0/0 | log scale: 0; log turn: 0 | — | — |
| ω^(1/2) | 0^(-1/2) | | ratio: 0^(-1/2); direction: 0^(-1/2); log scale: 0; log turn: 0; polar scale: 1/0; polar turn: 0 | — | power: ω^(1/2) → 0^(-1/2) |
| (1/0)^(1/2) | 0^(-1/2) | | | | |
| sqrt(0) | 0^(1/2) | | | — | power: sqrt(0) → 0^(1/2) |
| sqrt(ω) | 0^(-1/2) | | | — | power: sqrt(ω) → 0^(-1/2) |
| 0^(1 + 1/2) | 0^(3/2) | | ratio: 0^(3/2); direction: 0^(3/2); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | — | add: 0^(1 + 1/2) → 0^(3/2) |
| 0^2 | 0 | | | decimal: 0 | power: 0^2 → 0 |

## integer

The product: coefficients multiply, orders add with fraction `+`, never reduced.

| input | answer | projections | steps |
|---|---|---|---|
| 0^(1/2)·0^(1/2) | 0^(4/4) | ratio: 0^1; direction: 0^1; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | multiply: 0^(1/2)·0^(1/2) → 0^(4/4) |
| 0^(1/2)·0^(-1/2) | 0^(0/4) | ratio: 1; direction: 1; log scale: 0; log turn: 0; polar scale: 0/1; polar turn: 0 | multiply: 0^(1/2)·0^(-1/2) → 0^(0/4) |
| 0^(1/1)·ω^(1/1) | 0^(0/1) | ratio: 1; direction: 1; log scale: 0; log turn: 0; polar scale: 0/1; polar turn: 0; under ⊗: 0/1; under ⊚: 0/1; under +: 0/1; under *: 1/1 | power: 0^(1/1)·ω^(1/1) → 0^(1/1)·0^(-1/1); multiply: 0^(1/1)·0^(-1/1) → 0^(0/1) |
| 0^(1/0)·0^(1/0) | 0^(0/0) | log scale: 0; log turn: 0 | multiply: 0^(1/0)·0^(1/0) → 0^(0/0) |
| 0^(1/0)·0^(-1/0) | 0^(0/0) | log scale: 0; log turn: 0 | multiply: 0^(1/0)·0^(-1/0) → 0^(0/0) |
| 0^(0/0)·0^(1/2) | 0^(0/0) | log scale: 0; log turn: 0 | multiply: 0^(0/0)·0^(1/2) → 0^(0/0) |
| 0^(0/0)·3 | 3·0^(0/0) | log scale: ln\|9\|; log turn: 0 | multiply: 0^(0/0)·3 → 3·0^(0/0) |
| 0^(1/1)·0^(1/0) | 0^(1/0) | direction: -1; log scale: 0; log turn: 0 | multiply: 0^(1/1)·0^(1/0) → 0^(1/0) |
| 3·0^(1/2) | 3·0^(1/2) | ratio: 3·0^(1/2); direction: 3·0^(1/2); log scale: ln\|9\|; log turn: 0; polar scale: -1/0; polar turn: 0 | — |
| 2·0^(1/3)·3·0^(1/3) | 6·0^(6/9) | ratio: 6·0^(2/3); direction: 6·0^(2/3); log scale: ln\|36\|; log turn: 0; polar scale: -1/0; polar turn: 0 | multiply: 2·0^(1/3)·3·0^(1/3) → 6·0^(1/3)·0^(1/3); multiply: 6·0^(1/3)·0^(1/3) → 6·0^(6/9) |
| (2 + 3)·0^(1/2) | 5·0^(1/2) | | add: (2 + 3)·0^(1/2) → 5·0^(1/2) |
| 0·0^(1/2) | 0·0^(1/2) | ratio: 0·0^(1/2); direction: 0·0^(1/2) | — |
| (1/2)0^(1/2) | 1/2·0^(1/2) | ratio: 1/2·0^(1/2); direction: 1/2·0^(1/2) | — |
| (1 + i)0^(1/2) | (1 + i)·0^(1/2) | | — |
| -0^(1/2) | -0^(1/2) | ratio: -0^(1/2); direction: -0^(1/2); log scale: 0; log turn: 1/2; polar scale: -1/0; polar turn: 1/2 | — |
| -(3·0^(1/2)) | -3·0^(1/2) | | negate: -(3·0^(1/2)) → -3·0^(1/2) |
| -0^(-1/-1) | -0^(-1/(-1)) | ratio: -0^1; direction: 0^1; log scale: 0; log turn: 1/2; polar scale: -1/0; polar turn: 1/2 | — |

## integer

Powers: a whole power is the product taken that many times; a pair power multiplies the order coordinatewise, on a
coefficient of `1` only.

| input | answer | projections | steps |
|---|---|---|---|
| (0^(1/2))^2 | 0^(4/4) | ratio: 0^1; direction: 0^1; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | power: (0^(1/2))^2 → 0^(4/4) |
| (0^(1/2))^(2/1) | 0^(2/2) | ratio: 0^1; direction: 0^1; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | power: (0^(1/2))^(2/1) → 0^(2/2) |
| (0^(1/2))^3 | 0^(12/8) | ratio: 0^(3/2); direction: 0^(3/2); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | power: (0^(1/2))^3 → 0^(12/8) |
| (2·0^(1/2))^2 | 4·0^(4/4) | ratio: 4·0^1; direction: 4·0^1; log scale: ln\|16\|; log turn: 0; polar scale: -1/0; polar turn: 0 | power: (2·0^(1/2))^2 → 4·0^(4/4) |
| (0^(1/2))^0 | 0^(0/1) | ratio: 1; direction: 1; log scale: 0; log turn: 0; polar scale: 0/1; polar turn: 0; under ⊗: 0/1; under ⊚: 0/1; under +: 0/1; under *: 1/1 | power: (0^(1/2))^0 → 0^(0/1) |
| (0^(1/2))^(-1/1) | 0^(-1/2) | ratio: 0^(-1/2); direction: 0^(-1/2); log scale: 0; log turn: 0; polar scale: 1/0; polar turn: 0 | power: (0^(1/2))^(-1/1) → 0^(-1/2) |
| (0^(1/2))^(1/2 + 1) | 0^(3/4) | ratio: 0^(3/4); direction: 0^(3/4); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | add: (0^(1/2))^(1/2 + 1) → (0^(1/2))^(3/2); power: (0^(1/2))^(3/2) → 0^(3/4) |
| (0^ω)^(1/2) | 0^(1/0) | direction: -1; log scale: 0; log turn: 0 | power: (0^ω)^(1/2) → (0^(1/0))^(1/2); power: (0^(1/0))^(1/2) → 0^(1/0) |

## integer

What has no rule is left as written: the line has no value, and the parts around it are still worked out.

| input | answer | forms | projections | approximations |
|---|---|---|---|---|
| 1 + 2 + 0^(1/2) | 3 + 0^(1/2) | as written: 3 + 0^(1/2) | — | — |
| 0^(1/2)/2 | 0^(1/2)/2 | | — | — |
| 2/0^(1/2) | 2/0^(1/2) | | — | — |
| 0^(1/2)/0^(1/2) | 0^(1/2)/0^(1/2) | | — | — |
| (3·0^(1/2))^(1/2) | (3·0^(1/2))^(1/2) | | — | — |
| 2^(0^(1/2)) | 2^0^(1/2) | | — | — |
| cos(0^(1/2)) | cos(0^(1/2)) | | — | — |
| log(0^(1/2)) | log(0^(1/2)) | | — | — |
| log_(0^(1/2))(2) | log_(0^(1/2))(2) | | — | — |
| 0^(1/2)·log(2) | 0^(1/2)·log(2) | | — | — |
| log(2) + 0^(1/2) | log(2) + 0^(1/2) | | — | — |
| x·0^(1/2) | x·0^(1/2) | as written: x·0^(1/2) | — | — |
| x^(1/2) | x^(1/2) | as written: x^(1/2) | — | — |

## decimal

A decimal exponent makes an order where its two sides are whole.

| input | answer | forms | projections |
|---|---|---|---|
| 0^(1/2) | 0^(1/2) | as written: 0^(1/2); coefficient: 1; order: 1/2 | ratio: 0^(1/2); direction: 0^(1/2); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 |
| 0^(2.0/4) | 0^(2/4) | | ratio: 0^(1/2); direction: 0^(1/2); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 |
| 0.5·0^(1/2) | 0.5·0^(1/2) | as written: 0.5·0^(1/2); coefficient: 0.5; order: 1/2 | ratio: 0.5·0^(1/2); direction: 0.5·0^(1/2); log scale: ln\|0.25\|; log turn: 0; polar scale: -1/0; polar turn: 0 |
| 0^(0.5/1) | 0^(0.5/1) | as written: 0^(0.5/1) | — |

## ieee64

| input | answer | forms | projections |
|---|---|---|---|
| 0^(1/2) | 0^(1/2) | as written: 0^(1/2); coefficient: 1; order: 1/2 | ratio: 0^(1/2); direction: 0^(1/2); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 |
| 2.5·0^(1/2) | 2.5·0^(1/2) | | ratio: 2.5·0^(1/2); direction: 2.5·0^(1/2); log scale: ln\|6.25\|; log turn: 0; polar scale: -1/0; polar turn: 0 |
| 0^(1/2)·0^(1/2) | 0^(4/4) | | ratio: 0^1; direction: 0^1; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 |
| 0^(0.5/1) | 0^(0.5/1) | | — |
