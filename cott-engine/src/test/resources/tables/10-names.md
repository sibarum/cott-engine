# Stage 10: `_n`, the named values, and the built-in names

Three things about how a line is written, and nothing new in the arithmetic.

**`_n` is the pair `n/-1`.** `_0` is `0/-1` and `_1` is `1/-1`. `_` goes before a number, whole or decimal, and the
literal is kept as written, as `3` is: it takes no step. A sign turns the top, as on any pair, so `-_n` is `-n/-1`,
whose ratio is `n`, though it is not the pair `n/1`. A pair whose bottom is `-1` has `_n` or `-_n` as its named form,
as `1/0` has `ω`.

**Named values are keywords.** `omega` is `ω`, and `pi` (or `π`) is `π`. `pi` and `e` are kept as written, with no
value, as a free variable has none: the parts without them are worked out, and the rest is left alone. Where the only
name left is `π` or `e`, like terms are collected, as a polynomial in a variable is: `π + π` has the form `2π`. There
is no graph in a named value. `e` is still the base of `e^t`, so `e^(1/4)` is a rotation as in stage 9, and `e·e` is not
collected into `e^2`, which would read back as one. None of the named values can be defined; `e` only by `e = b`.

**Built-in functions are keywords.** `tan`, `atan2`, `sinh`, `arctan`, `floor` and the rest of the list in
`Builtins` are calls wherever they are written, and cannot be defined, so `tan(x)` is never `t·a·n·(x)`. Only `cos`
and `sin` (stage 9) and `sqrt` are evaluated; the others are read and left as written.

**`sqrt(a)` is `a^(1/2)`**, the same operation written another way. It is kept as written, and evaluated, or not,
exactly as `a^(1/2)` is. A pair exponent has no rule yet except on `0` and `ω` (stage 12), so both are left as written.

## integer

`_n`.

| input | answer | forms | projections | approximations | steps |
|---|---|---|---|---|---|
| _0 | _0 | as written: _0 | ray: 0/(-1); ratio: 0; germ: 1/(-1)·0^(1/1); coefficient: -1; D: -1; offset: 0 | decimal: 0 | — |
| _1 | _1 | as written: _1 | ray: 1/(-1); ratio: -1; coefficient: -1; D: -2; offset: 1 | decimal: -1 | — |
| _3 | _3 | as written: _3 | ray: 3/(-1); ratio: -3; coefficient: -1; D: -4; offset: 3 | decimal: -3 | — |
| -_3 | -3/(-1) | as written: -3/(-1); named: -_3 | ray: -3/(-1); ratio: 3; coefficient: -1; D: 2; offset: -3 | decimal: 3 | negate: -_3 → -3/(-1) |
| -_0 | 0/(-1) | as written: 0/(-1); named: _0 | | decimal: 0 | negate: -_0 → 0/(-1) |
| 0/-1 | 0/(-1) | as written: 0/(-1); named: _0 | | | — |
| _0 + 1 | -1/(-1) | as written: -1/(-1); named: -_1 | ray: -1/(-1); ratio: 1; coefficient: -1; D: 0; offset: -1 | decimal: 1 | add: _0 + 1 → -1/(-1) |
| 4·_0 | 0/(-1) | as written: 0/(-1); named: _0 | | decimal: 0 | multiply: 4·_0 → 0/(-1) |
| 4·_2 | 8/(-1) | as written: 8/(-1); named: _8 | | decimal: -8 | multiply: 4·_2 → 8/(-1) |
| _0^2 | 0/1 | | | | power: _0^2 → 0/1 |
| _2/3 | 2/(-3) | | | | divide: _2/3 → 2/(-3) |

## integer

Refused, or, where there is no rule yet, left as written: such a line has no value.

| input | answer |
|---|---|
| _2.5 | refused: a decimal is not an Integer |
| _x | refused: _ is written before a number |
| _(1) | refused: _ is written before a number |
| 2 _0 | refused: two numbers side by side |
| 4_0 | refused: two numbers side by side |

## decimal

| input | answer | forms | approximations |
|---|---|---|---|
| _2.5 | _2.5 | as written: _2.5 | decimal: -2.5 |
| -_2.5 | -2.5/(-1) | as written: -2.5/(-1); named: -_2.5 | decimal: 2.5 |

## ieee64

IEEE keeps `-0`, so `-_0` is not `_0`.

| input | answer | forms |
|---|---|---|
| _0 | _0 | as written: _0 |
| -_0 | -0/(-1) | as written: -0/(-1); named: -_0 |

## integer

`omega`, `pi` and `e`.

| input | answer | forms | approximations | steps | graph |
|---|---|---|---|---|---|
| omega | ω | as written: ω | — | — | |
| -omega | -1/0 | as written: -1/0; named: -ω | — | negate: -ω → -1/0 | |
| pi | π | as written: π | — | — | — |
| π | π | as written: π | — | — | — |
| e | e | as written: e | — | — | — |
| pi + pi | π + π | as written: π + π; polynomial: 2π | — | — | — |
| 2pi·3 | 2π·3 | as written: 2π·3; polynomial: 6π | — | — | — |
| (1 + 2)pi | 3π | as written: 3π | — | add: (1 + 2)π → 3π | — |
| pi - pi | π - π | as written: π - π; polynomial: 0 | — | — | — |
| e + e | e + e | as written: e + e; polynomial: 2e | — | — | — |
| e·e | e·e | as written: e·e | — | — | — |
| pi + e | π + e | as written: π + e | — | — | — |
| pi·x^2 | π·x^2 | | — | — | — |
| e^pi | e^π | as written: e^π | — | — | — |
| e^(1/4) | 2i/2 | | decimal: i | | |

## integer

Named values cannot be defined.

| input | answer |
|---|---|
| pi = 3 | refused: 'pi' is a named value |
| omega = 3 | refused: 'omega' is a named value |
| i = 3 | refused: 'i' is a named value |
| f(pi) = pi | refused: 'pi' is a named value |

## integer

Built-in names: read as calls, left as written where they are not evaluated, and never defined.

| input | answer |
|---|---|
| tan(1/8) | tan(1/8) |
| atan2(1, 2) | atan2(1, 2) |
| sinh(0) | sinh(0) |
| arctan(1) | arctan(1) |
| floor(5/2) | floor(5/2) |
| tan | refused: function 'tan' needs its arguments |
| tan = 2 | refused: 'tan' is built in |
| floor(x) = x | refused: 'floor' is built in |

## integer

`sqrt(a)` is `a^(1/2)`.

| input | answer | graph |
|---|---|---|
| sqrt(4) | sqrt(4) | |
| 4^(1/2) | 4^(1/2) | |
| sqrt(4, 2) | refused: sqrt takes one argument | |
| sqrt(x) | sqrt(x) | — |
| sqrt(1 + 3)x | sqrt(4)x | |

## integer

Altogether.

| input | answer | forms | projections | approximations | steps |
|---|---|---|---|---|---|
| -omega + 2/3 - (4*(_0)+3i) | 3/0 | as written: 3/0 | — | — | negate: -ω + 2/3 - (4·_0 + 3i) → -1/0 + 2/3 - (4·_0 + 3i); add: -1/0 + 2/3 - (4·_0 + 3i) → -3/0 - (4·_0 + 3i); multiply: -3/0 - (4·_0 + 3i) → -3/0 - (0/(-1) + 3i); add: -3/0 - (0/(-1) + 3i) → -3/0 - -3i/(-1); subtract: -3/0 - -3i/(-1) → 3/0 |
