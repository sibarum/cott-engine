# Stage 5: ^ with a whole exponent that is not negative

`a^n` for a whole `n ≥ 0`, written `^` or as a superscript, `7²`. A whole number to a power is that number multiplied
`n` times. A pair to a power is each side to that power, as cott-lean's `T.power` defines it:

```
(a/b)^n = a^n/b^n       never reduced: (2/4)^2 is 4/16
```

`T.power` takes natural exponents only, and its comment says the engine refuses a negative one rather than reduce. So
a negative exponent is refused, and so is an exponent that is a pair or not whole. `^` groups to the right, so `2^3^2`
is `2^9`, and a sign in front is outside it, so `-2^2` is `-4`.

## integer

| input | answer | forms | approximations | steps | rung |
|---|---|---|---|---|---|
| 2^3 | 8 | as written: 8 | decimal: 8 | power: 2^3 → 8 | exact |
| 7² | 49 | | | power: 7^2 → 49 | exact |
| 2^1 | 2 | | | power: 2^1 → 2 | exact |
| 10^20 | 100000000000000000000 | | decimal: 100000000000000000000 | power: 10^20 → 100000000000000000000 | exact |
| 2^(1 + 2) | 8 | | | add: 2^(1 + 2) → 2^3; power: 2^3 → 8 | exact |
| (1 + 1)^3 | 8 | | | add: (1 + 1)^3 → 2^3; power: 2^3 → 8 | exact |
| 2^3^2 | 512 | | | power: 2^3^2 → 2^9; power: 2^9 → 512 | exact |
| (2^3)^2 | 64 | | | power: (2^3)^2 → 8^2; power: 8^2 → 64 | exact |
| 2·3^2 | 18 | | | power: 2·3^2 → 2·9; multiply: 2·9 → 18 | exact |
| 1 + 2^2 | 5 | | | power: 1 + 2^2 → 1 + 4; add: 1 + 4 → 5 | exact |
| -2^2 | -4 | | | power: -2^2 → -4 | exact |
| 2x^2 | 2x^2 | | | | |

## integer

Pairs to a power, each side raised.

| input | answer | projections | approximations | steps |
|---|---|---|---|---|
| (1/2)^2 | 1/4 | ray: 1/4; ratio: 1/4 | decimal: 0.25 | power: (1/2)^2 → 1/4 |
| (2/4)^2 | 4/16 | ray: 1/4; ratio: 1/4 | decimal: 0.25 | power: (2/4)^2 → 4/16 |
| (2/3)^3 | 8/27 | | | power: (2/3)^3 → 8/27 |
| (1/(-2))^3 | 1/(-8) | ray: 1/(-8); ratio: -1/8 | | power: (1/(-2))^3 → 1/(-8) |
| 1/2^2 | 1/4 | | | power: 1/2^2 → 1/4 |
| (1/0)^2 | 1/0 | ray: 1/0; ratio: ω | — | power: (1/0)^2 → 1/0 |
| ω^2 | 1/0 | | — | power: ω^2 → 1/0 |
| (2/0)^2 | 4/0 | ray: 1/0; ratio: ω | — | power: (2/0)^2 → 4/0 |
| (0/0)^2 | 0/0 | ray: 0/0; ratio: 0ω | — | power: (0/0)^2 → 0/0 |
| (1/2 + 1/2)^2 | 16/16 | | | add: (1/2 + 1/2)^2 → (4/4)^2; power: (4/4)^2 → 16/16 |

## integer

An exponent of zero. `T.power` raises each side, and the integers' `0^0` is `1`, so every pair to the power `0` is `1/1`,
`ω` and `0ω` included; a whole number to the power `0` is `1`. These are listed for you to check, since they are where a
power touches zero.

| input | answer | forms | steps |
|---|---|---|---|
| 2^0 | 1 | as written: 1 | power: 2^0 → 1 |
| 0^0 | 1 | as written: 1 | power: 0^0 → 1 |
| 0^2 | 0 | | power: 0^2 → 0 |
| (1/2)^0 | 1/1 | as written: 1/1 | power: (1/2)^0 → 1/1 |
| ω^0 | 1/1 | as written: 1/1 | power: ω^0 → 1/1 |
| (0/0)^0 | 1/1 | as written: 1/1 | power: (0/0)^0 → 1/1 |

## integer

Where the Integer number type keeps only the value, as in stages 1 and 2. An Integer cannot tell `(-1)^2` from `1^2`,
which is the case of keeping `(-1)(-1)` as `(-1)^2`. Keeping it is the invariant-tracking switch, which comes with
zero-scale values (stage 11+), not a ruling made here.

| input | answer | steps |
|---|---|---|
| (-1)^2 | 1 | power: (-1)^2 → 1 |
| (-2)^2 | 4 | power: (-2)^2 → 4 |
| (-1)^3 | -1 | power: (-1)^3 → -1 |
| (-1)^0 | 1 | power: (-1)^0 → 1 |
| 1^5 | 1 | power: 1^5 → 1 |
| (-1/2)^2 | 1/4 | power: (-1/2)^2 → 1/4 |

## integer

Refused.

| input | answer |
|---|---|
| 2^-1 | refused: a negative exponent is not in the engine yet |
| 2^(1 - 2) | refused: a negative exponent is not in the engine yet |
| 0^-1 | refused: a negative exponent is not in the engine yet |
| 2^(1/2) | refused: an exponent that is a pair is not in the engine yet |
| 2^(4/2) | refused: an exponent that is a pair is not in the engine yet |
| 2^ω | refused: an exponent that is a pair is not in the engine yet |
| 2^0.5 | refused: a decimal is not an Integer |

## integer small

| input | answer | rung |
|---|---|---|
| 2^63 | 9223372036854775808 | exact |
| 2^64 | refused: more than 64 bits | |
| (1/2)^64 | refused: more than 64 bits | |

## integer

An exponent too large to multiply out is refused before anything is computed, unless the base is `0`, `1` or `−1`.

| input | answer | rung |
|---|---|---|
| 1^99999999999999999999 | 1 | exact |
| 0^99999999999999999999 | 0 | exact |
| (-1)^99999999999999999999 | -1 | exact |
| 2^99999999999999999999 | refused: past the size limit | |

## decimal

A Decimal exponent is taken when its value is whole, as `2.0`.

| input | answer | approximations | steps | rung |
|---|---|---|---|---|
| 0.5^2 | 0.25 | decimal: 0.25 | power: 0.5^2 → 0.25 | exact |
| 1.5^2 | 2.25 | | power: 1.5^2 → 2.25 | exact |
| 0.1^3 | 0.001 | | power: 0.1^3 → 0.001 | exact |
| 2^2.0 | 4 | | power: 2^2.0 → 4 | exact |
| (0.5/2)^2 | 0.25/4 | decimal: 0.0625 | power: (0.5/2)^2 → 0.25/4 | exact |
| 2^0.5 | refused: an exponent that is not whole is not in the engine yet | | | |
| 2^-1 | refused: a negative exponent is not in the engine yet | | | |

## decimal small

| input | answer | approximations | rung |
|---|---|---|---|
| 1.1^20 | 6.727499949325600 | decimal: 6.727499949325600 | up to error |

## ieee64

| input | answer | approximations | steps | rung |
|---|---|---|---|---|
| 2^10 | 1024 | decimal: 1024 | power: 2^10 → 1024 | up to error |
| 0.1^2 | 0.010000000000000002 | | power: 0.1^2 → 0.010000000000000002 | up to error |
| (1/2)^2 | 1/4 | decimal: 0.25 | power: (1/2)^2 → 1/4 | up to error |
| 2^1024 | refused: past the largest double | | | |
| 2^0.5 | refused: an exponent that is not whole is not in the engine yet | | | |

## default

| input | answer |
|---|---|
| 2^ | refused: expression ends too soon |
| 2^i | refused: an exponent with i in it is not in the engine yet |
