# Stage 9: cos, sin and e^x, in turns, and e = b

`cos(t)` and `sin(t)` take `t` in turns: `cos(1/6)` is the cosine of a sixth of a turn. They are cott-lean's
`cosTurn` and `sinTurn` (`CottLean/T/RationalTrig.lean`), from integers alone, with no π:

1. Halve the turn and split off its quarter turns (`quarterSplit`).
2. Dial what is left down the mediant tree from `(0, ω)` (`Dial`), and keep the upper end, the pair `(p, q)`.
3. Turn that pair by `ω` if the quarter turns were odd, then square it (`Spin`).

The answer is the squared pair, unreduced: `cos` is `(q² − p²)/N` and `sin` is `2pq/N`, with `N = p² + q²`. It is
always exactly on the circle, since `cos² + sin² = 1` holds exactly (`cosTurn_sq_add_sinTurn_sq`). Only its angle can
be off. At a quarter turn the descent lands on the target exactly, and the answer is exact. Anywhere else it is near:
it descends until the bracket is narrower than the number type's digits (`sin²` of its width is `1/(N(L)·N(R))`,
`sin_sq_dial`), or until the next pair would pass the size limit. Such an answer is up to error. Writing the turn
another way, `2/8` for `1/4`, gives the same answer (`cosTurn_scale`).

`e^t` is the rotation by `t`: `cos + i·sin`, which shares the bottom `N`, so it is the ratio pair `(q² − p² + 2pqi)/N`.

`e = b` sets the base, and with it the unit `t` counts in: `e = 1`, the default over Integer and Decimal, counts in
whole turns. `e = -1` counts in half turns and `e = i` in quarter turns. `e = e` counts in radians, which need π, so
it is IEEE's default and IEEE's only. `e = 0` and `e = ω` are bases with no turn (`Base.zero`, `Base.omega`).

## integer

Quarter turns: the descent lands exactly.

| input | answer | steps | rung |
|---|---|---|---|
| cos(0) | 1/1 | cos: cos(0) → 1/1 | exact |
| sin(0) | 0/1 | sin: sin(0) → 0/1 | exact |
| cos(1/4) | 0/2 | cos: cos(1/4) → 0/2 | exact |
| sin(1/4) | 2/2 | sin: sin(1/4) → 2/2 | exact |
| cos(1/2) | -1/1 | | exact |
| sin(1/2) | 0/1 | | exact |
| cos(3/4) | 0/2 | | exact |
| sin(3/4) | -2/2 | | exact |
| cos(1) | 1/1 | | exact |
| cos(-1/4) | 0/2 | | exact |
| sin(-1/4) | -2/2 | | exact |
| cos(5/4) | 0/2 | | exact |
| cos(2/8) | 0/2 | cos: cos(2/8) → 0/2 | exact |
| cos(1 - 3/4) | 0/2 | subtract: cos(1 - 3/4) → cos(1/4); cos: cos(1/4) → 0/2 | exact |

## integer

Anywhere else the answer is a pair exactly on the circle, near the target. Its digits match the cosine to the number
type's digits. These digits are the true values, and are to be checked against the descent's pair when it is built.

| input | approximations | rung |
|---|---|---|
| cos(1/6) | decimal: 0.5 | up to error |
| sin(1/6) | decimal: 0.8660254037844386 | up to error |
| cos(1/8) | decimal: 0.7071067811865475 | up to error |
| cos(1/3) | decimal: -0.5 | up to error |
| sin(1/12) | decimal: 0.5 | up to error |

## integer

Exactly on the circle: the squares of a `cos` and a `sin` of the same turn add up to exactly `1`.

| input | projections | approximations | rung |
|---|---|---|---|
| cos(1/6)^2 + sin(1/6)^2 | | decimal: 1 | up to error |
| cos(1/4)^2 + sin(1/4)^2 | ray: 1/1; ratio: 1 | decimal: 1 | exact |

## integer

`e^t`, the rotation by `t` turns.

| input | answer | approximations | rung |
|---|---|---|---|
| e^0 | 1/1 | decimal: 1 | exact |
| e^(1/4) | 2i/2 | decimal: i | exact |
| e^(1/2) | -1/1 | decimal: -1 | exact |
| e^(3/4) | -2i/2 | decimal: -i | exact |
| e^1 | 1/1 | decimal: 1 | exact |
| e^(1/8) | | decimal: 0.7071067811865475 + 0.7071067811865475i | up to error |

## integer

`e = b`, and what it does to the unit.

| input | answer |
|---|---|
| e = -1 | defined: e = -1 |
| e = -1; cos(1/2) | 0/2 |
| e = -1; e^1 | -1/1 |
| e = i; cos(1) | 0/2 |
| e = i; e^1 | 2i/2 |
| e = 1; cos(1/4) | 0/2 |
| e = 0; cos(1/4) | refused: e = 0 has no turn |
| e = ω; e^(1/4) | refused: e = ω has no turn |
| e = e; cos(1) | refused: radians need π; IEEE 64-bit counts in them |
| e = 2 | refused: e = 2 is not a base |

## integer

With a free variable, as written, and no graph: `cos(x)` is not a polynomial.

| input | answer | graph |
|---|---|---|
| cos(x) | cos(x) | — |
| f(t) = cos(t); f(1/4) | 0/2 | |

## integer

Refused.

| input | answer |
|---|---|
| cos(1/0) | refused: a turn over 0 |
| cos(1/(-4)) | refused: a turn a/b with b > 0 |
| cos(i) | refused: a turn with i in it |
| cos(1/3000) | refused: a turn whose bottom is at most 2000 |
| cos(1, 2) | refused: cos takes one turn |
| e | refused: e is the base of e^t |
| 2^(1/4) | refused: an exponent that is a pair is not in the engine yet |
| cos = 2 | refused: 'cos' |

## decimal

A Decimal turn is the fraction it writes, so `0.25` is `25/100`, and that is a quarter turn.

| input | answer | rung |
|---|---|---|
| cos(0.25) | 0/2 | exact |
| sin(0.5) | 0/1 | exact |

## ieee64

IEEE counts in radians by default (`e = e`), with `StrictMath`, the same double on every machine. With `e = 1` it
counts in turns as a double does, `2π` to a turn, and a quarter turn shows that double's error.

| input | answer | rung |
|---|---|---|
| cos(0) | 1 | up to error |
| cos(1) | 0.5403023058681398 | up to error |
| sin(1) | 0.8414709848078965 | up to error |
| e^1 | 2.7182818284590455 | up to error |
| e = 1; cos(1/4) | 6.123233995736766·10^-17 | up to error |
| e = 1; e^(1/2) | -1 + 1.2246467991473532·10^-16i | up to error |
