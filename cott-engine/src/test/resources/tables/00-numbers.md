# Stage 0: a number as written

A line that is one number answers with that number: one form, as written, and one approximation, its digits. Every
other line is refused, with a reason, until the stage that builds it.

## integer

| input | answer | forms | approximations | rung | steps |
|---|---|---|---|---|---|
| 7 | 7 | as written: 7 | decimal: 7 | exact | — |
| 0 | 0 | as written: 0 | decimal: 0 | exact | — |
| 123456789012345678901234567890 | 123456789012345678901234567890 | | decimal: 123456789012345678901234567890 | exact | |
| (7) | 7 | | decimal: 7 | exact | |
| 7² | refused: ^ is not in the engine yet | | | | |
| 0.5 | refused: a decimal is not an Integer | | | | |

## integer small

| input | answer | rung |
|---|---|---|
| 18446744073709551615 | 18446744073709551615 | exact |
| 18446744073709551616 | refused: more than 64 bits | |

## decimal

| input | answer | approximations | rung |
|---|---|---|---|
| 0.5 | 0.5 | decimal: 0.5 | exact |
| 7 | 7 | decimal: 7 | exact |
| 0.50 | 0.50 | decimal: 0.50 | exact |
| 0.0000001 | 0.0000001 | decimal: 1·10^-7 | exact |
| 0.1234567890123456789012345678901234567 | 0.1234567890123456789012345678901234567 | decimal: 0.1234567890123456789012345678901235 | up to error |

## ieee64

| input | answer | approximations | rung |
|---|---|---|---|
| 0.1 | 0.1 | decimal: 0.1 | up to error |
| 7 | 7 | decimal: 7 | up to error |

## default

Lines the engine reads but does not evaluate yet, and lines it cannot read.

| input | answer |
|---|---|
| 1 + 2 | refused: + is not in the engine yet |
| 3 - 1 | refused: − is not in the engine yet |
| -3 | refused: a sign − is not in the engine yet |
| 2·3 | refused: × is not in the engine yet |
| 2x | refused: × is not in the engine yet |
| 1/0 | refused: / is not in the engine yet |
| ω | refused: ω is not in the engine yet |
| i | refused: i is not in the engine yet |
| x | refused: 'x' is a variable |
| x = 2 | refused: definitions are not in the engine yet |
| f(x) = x | refused: functions are not in the engine yet |
| x == 1 | refused: equations are not in the engine yet |
| 2 + | refused: expression ends too soon |
| 1 $ 2 | refused: unexpected character '$' |
