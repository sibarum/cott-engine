# Stage 1: +, − and a sign, over Integer

`a + b`, `a − b` and `−a` over the Integer number type. The answer is the value, and each operation records one step.
A step rewrites the whole expression, so read in order the steps go from what was typed to the answer. Operations run
innermost first, left to right.

A step is recorded only when it changes what is written. `-3` is how a negative number is written, so it takes no step,
and nor does the `-3` that `-(1 + 2)` reaches. `--3 → 3` and `-0 → 0` do change it, so each takes one.

`a − b` is its own operation, with its own step. It is not rewritten as `a + (−b)`.

## integer

| input | answer | forms | approximations | steps | rung |
|---|---|---|---|---|---|
| 1 + 2 | 3 | as written: 3 | decimal: 3 | add: 1 + 2 → 3 | exact |
| 5 - 3 | 2 | as written: 2 | decimal: 2 | subtract: 5 - 3 → 2 | exact |
| 5 − 3 | 2 | | | subtract: 5 - 3 → 2 | exact |
| 3 - 5 | -2 | as written: -2 | decimal: -2 | subtract: 3 - 5 → -2 | exact |
| -3 | -3 | as written: -3 | decimal: -3 | — | exact |
| −3 | -3 | | | — | exact |
| +3 | 3 | | | — | exact |
| -(3) | -3 | | | — | exact |
| 1 + 2 + 3 | 6 | | | add: 1 + 2 + 3 → 3 + 3; add: 3 + 3 → 6 | exact |
| 10 - 4 - 3 | 3 | | | subtract: 10 - 4 - 3 → 6 - 3; subtract: 6 - 3 → 3 | exact |
| 10 - (4 - 3) | 9 | | | subtract: 10 - (4 - 3) → 10 - 1; subtract: 10 - 1 → 9 | exact |
| 2 + -3 | -1 | | | add: 2 + -3 → -1 | exact |
| -3 + 2 | -1 | | | add: -3 + 2 → -1 | exact |
| 2 - -3 | 5 | | | subtract: 2 - -3 → 5 | exact |
| -(1 + 2) | -3 | | | add: -(1 + 2) → -3 | exact |
| -(5 - 2) + 1 | -2 | | | subtract: -(5 - 2) + 1 → -3 + 1; add: -3 + 1 → -2 | exact |
| (1 + 2) - (3 - 4) | 4 | | | add: 1 + 2 - (3 - 4) → 3 - (3 - 4); subtract: 3 - (3 - 4) → 3 - -1; subtract: 3 - -1 → 4 | exact |
| 123456789012345678901234567890 + 1 | 123456789012345678901234567891 | | decimal: 123456789012345678901234567891 | | exact |

## integer

Where the Integer number type keeps only the value. An Integer has one zero and no record of how many signs it passed
through, so these erase. Keeping them is the invariant-tracking switch, which comes with zero-scale values (stage 8+),
not a ruling made here.

| input | answer | steps | rung |
|---|---|---|---|
| --3 | 3 | negate: --3 → 3 | exact |
| -(-3) | 3 | negate: --3 → 3 | exact |
| ---3 | -3 | negate: ---3 → -3 | exact |
| -0 | 0 | negate: -0 → 0 | exact |
| 3 - 3 | 0 | subtract: 3 - 3 → 0 | exact |
| 0 - 0 | 0 | subtract: 0 - 0 → 0 | exact |
| -3 + 3 | 0 | add: -3 + 3 → 0 | exact |
| -(3 - 3) | 0 | subtract: -(3 - 3) → -0; negate: -0 → 0 | exact |
| 0 + 0 | 0 | add: 0 + 0 → 0 | exact |
| 7 + 0 | 7 | add: 7 + 0 → 7 | exact |
| 0 - 7 | -7 | subtract: 0 - 7 → -7 | exact |

## integer small

The size limit counts the bits of the magnitude, so it is the same on both sides of zero. A value past it is refused
where it is reached, even if a later operation would bring it back.

| input | answer | rung |
|---|---|---|
| 18446744073709551614 + 1 | 18446744073709551615 | exact |
| 18446744073709551615 + 1 | refused: more than 64 bits | |
| -18446744073709551615 | -18446744073709551615 | exact |
| -18446744073709551615 - 1 | refused: more than 64 bits | |
| 18446744073709551615 + 1 - 1 | refused: more than 64 bits | |
| 18446744073709551615 - 1 + 1 | 18446744073709551615 | exact |

## decimal

Decimal and IEEE come in stage 4, which runs this table in each of them. Until then they refuse.

| input | answer |
|---|---|
| 1 + 2 | refused: + over Decimal is not in the engine yet |
| 5 - 3 | refused: − over Decimal is not in the engine yet |
| -0.5 | refused: a sign − over Decimal is not in the engine yet |

## ieee64

| input | answer |
|---|---|
| 1 + 2 | refused: + over IEEE 64-bit is not in the engine yet |

## default

What stage 1 still refuses. The operands are evaluated first, so the first refusal reached is the one given.

| input | answer |
|---|---|
| 2·3 + 1 | refused: × is not in the engine yet |
| 1 + 2x | refused: × is not in the engine yet |
| 1 + x | refused: 'x' is a variable |
| 0.5 + 1 | refused: a decimal is not an Integer |
| 1 + ω | refused: ω is not in the engine yet |
| 1 - 2^3 | refused: ^ is not in the engine yet |
| 1 + 1/2 | refused: / is not in the engine yet |
| 1 + | refused: expression ends too soon |
| 1 - - | refused: expression ends too soon |
