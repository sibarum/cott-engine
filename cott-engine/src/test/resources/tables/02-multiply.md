# Stage 2: ×, and a product written by juxtaposition, over Integer

`a × b` over the Integer number type, written `·`, `*`, `×` or `⋅`, or by putting the factors side by side, as `2(3)`.
Both are one operation, and its step says multiply. Steps follow stage 1: innermost first, left to right, each rewriting
the whole expression, and recorded only when it changes what is written.

A product is printed with `·`, except where it was written side by side and the right-hand factor does not start with
a digit: `2(1 + 2)` stays as written, and once the bracket is a number it is `2·3`.

## integer

| input | answer | forms | approximations | steps | rung |
|---|---|---|---|---|---|
| 2·3 | 6 | as written: 6 | decimal: 6 | multiply: 2·3 → 6 | exact |
| 2*3 | 6 | | | multiply: 2·3 → 6 | exact |
| 2×3 | 6 | | | multiply: 2·3 → 6 | exact |
| 2(3) | 6 | | | multiply: 2·3 → 6 | exact |
| (2)(3) | 6 | | | multiply: 2·3 → 6 | exact |
| 2·3·4 | 24 | | | multiply: 2·3·4 → 6·4; multiply: 6·4 → 24 | exact |
| 1 + 2·3 | 7 | | | multiply: 1 + 2·3 → 1 + 6; add: 1 + 6 → 7 | exact |
| (1 + 2)·3 | 9 | | | add: (1 + 2)·3 → 3·3; multiply: 3·3 → 9 | exact |
| 2(1 + 2) | 6 | | | add: 2(1 + 2) → 2·3; multiply: 2·3 → 6 | exact |
| (1 + 2)(3 + 4) | 21 | | | add: (1 + 2)(3 + 4) → 3(3 + 4); add: 3(3 + 4) → 3·7; multiply: 3·7 → 21 | exact |
| 10 - 2·3 | 4 | | | multiply: 10 - 2·3 → 10 - 6; subtract: 10 - 6 → 4 | exact |
| 2·3 - 2·4 | -2 | | | multiply: 2·3 - 2·4 → 6 - 2·4; multiply: 6 - 2·4 → 6 - 8; subtract: 6 - 8 → -2 | exact |
| -2·3 | -6 | | | multiply: -2·3 → -6 | exact |
| 2·-3 | -6 | | | multiply: 2·(-3) → -6 | exact |
| 2(-3) | -6 | | | multiply: 2(-3) → -6 | exact |
| -(2·3) | -6 | | | multiply: -(2·3) → -6 | exact |
| 123456789012345678901234567890·10 | 1234567890123456789012345678900 | | decimal: 1234567890123456789012345678900 | | exact |

## integer

Where the Integer number type keeps only the value, as in stage 1. An Integer cannot tell `(-1)(-1)` from `1·1`, or `7·1`
from `7`, or `3·0` from `0`, so these erase. Keeping them is the invariant-tracking switch, which comes with zero-scale
values (stage 8+), not a ruling made here.

| input | answer | steps | rung |
|---|---|---|---|
| (-1)(-1) | 1 | multiply: -1(-1) → 1 | exact |
| (-2)(-3) | 6 | multiply: -2(-3) → 6 | exact |
| -2·-3 | 6 | multiply: -2·(-3) → 6 | exact |
| 7·1 | 7 | multiply: 7·1 → 7 | exact |
| 1·7 | 7 | multiply: 1·7 → 7 | exact |
| 3·0 | 0 | multiply: 3·0 → 0 | exact |
| 0·3 | 0 | multiply: 0·3 → 0 | exact |
| 0·0 | 0 | multiply: 0·0 → 0 | exact |
| -1·0 | 0 | multiply: -1·0 → 0 | exact |
| -(1·0) | 0 | multiply: -(1·0) → -0; negate: -0 → 0 | exact |
| 3(2 - 2) | 0 | subtract: 3(2 - 2) → 3·0; multiply: 3·0 → 0 | exact |

## integer small

The size limit counts the bits of the magnitude. A product past it is refused where it is reached.

| input | answer | rung |
|---|---|---|
| 4294967295·4294967297 | 18446744073709551615 | exact |
| 4294967296·4294967296 | refused: more than 64 bits | |
| -4294967296·4294967296 | refused: more than 64 bits | |
| 4294967296·4294967296 - 1 | refused: more than 64 bits | |

## decimal

| input | answer |
|---|---|
| 2·3 | refused: × over Decimal is not in the engine yet |
| 2(3) | refused: × over Decimal is not in the engine yet |

## ieee64

| input | answer |
|---|---|
| 2·3 | refused: × over IEEE 64-bit is not in the engine yet |

## default

Two numbers side by side are not a product in common notation, so they are refused rather than multiplied. This is a
change to the parser, which reads `2 3` as `2·3` today.

| input | answer |
|---|---|
| 2 3 | refused: two numbers side by side |
| 2x | refused: 'x' is a variable |
| x(2 + 1) | refused: 'x' is a variable |
| 2·x | refused: 'x' is a variable |
| 2ω | refused: ω is not in the engine yet |
| 2i | refused: i is not in the engine yet |
| 2·3/4 | refused: / is not in the engine yet |
| 2·3^2 | refused: ^ is not in the engine yet |
| 2· | refused: expression ends too soon |
| ·2 | refused: unexpected |
