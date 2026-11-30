# Stage 4: +, −, ×, / and ω over Decimal and IEEE 64-bit

Stages 1–3 over the other two number types. The operations are the same: `/` makes a pair and never divides it, by zero
as by anything else, and a pair's `+`, `×` and `/` are cott-lean's `T`, as over Integer. What changes is the numbers in
the pair, and how much of each answer is kept.

- **Decimal** keeps every digit up to the size limit's (16 small, 34 medium, 1000 large), and its scale as written, so
  `1.5 - 0.5` is `1.0`. Past the limit a result is rounded half to even, and the answer is up to error.
- **IEEE 64-bit** is the double: each `+`, `−` and `×` is the IEEE operation, rounded, so every answer is up to error.
  IEEE's own division is never used, so there is no `∞` and no `NaN`: `1/0` is the pair `1/0`, `ω`, as everywhere. A
  result past the largest double is refused. IEEE keeps `-0` apart from `0`, as its level always has.

A pair's ray and ratio need a greatest common divisor. A Decimal has one, at the finer of the two scales, so `0.5/2` has
the ray `1/4`. A double is already rounded, so an IEEE pair has no ray or ratio, only its name and its decimal.

The decimal of a pair is to the Decimal's digit limit over Decimal, and to 16 digits otherwise.

## decimal

| input | answer | forms | projections | approximations | steps | rung |
|---|---|---|---|---|---|---|
| 1 + 2 | 3 | as written: 3 | — | decimal: 3 | add: 1 + 2 → 3 | exact |
| 0.1 + 0.2 | 0.3 | | | decimal: 0.3 | add: 0.1 + 0.2 → 0.3 | exact |
| 1.5 - 0.5 | 1.0 | | | decimal: 1.0 | subtract: 1.5 - 0.5 → 1.0 | exact |
| 0.5 - 1.25 | -0.75 | | | | subtract: 0.5 - 1.25 → -0.75 | exact |
| 2·0.5 | 1.0 | | | | multiply: 2·0.5 → 1.0 | exact |
| 0.1·0.1 | 0.01 | | | | multiply: 0.1·0.1 → 0.01 | exact |
| 2(0.5 + 1) | 3.0 | | | | add: 2(0.5 + 1) → 2·1.5; multiply: 2·1.5 → 3.0 | exact |
| -0.5 | -0.5 | | | | — | exact |
| --0.5 | 0.5 | | | | negate: --0.5 → 0.5 | exact |
| -0 | 0 | | | | negate: -0 → 0 | exact |
| 1/2 | 1/2 | as written: 1/2 | ray: 1/2; ratio: 1/2; coefficient: 1; D: 1; offset: 1 | decimal: 0.5 | — | exact |
| 2/4 | 2/4 | | ray: 1/2; ratio: 1/2; coefficient: 2; D: 2; offset: 2 | decimal: 0.5 | — | exact |
| 0.5/2 | 0.5/2 | | ray: 1/4; ratio: 1/4; coefficient: 0.5; D: 1.5; offset: 0.5 | decimal: 0.25 | — | exact |
| 1.5/0.5 | 1.5/0.5 | | ray: 3/1; ratio: 3; coefficient: 0.5; D: -1.0; offset: 1.5 | decimal: 3 | — | exact |
| 1/3 | 1/3 | | | decimal: 0.3333333333333333333333333333333333 | — | exact |
| 1/3 + 1/3 | 6/9 | | ray: 2/3; ratio: 2/3; coefficient: 3; D: 3; offset: 6 | decimal: 0.6666666666666666666666666666666667 | add: 1/3 + 1/3 → 6/9 | exact |
| (1/3)·3 | 3/3 | | ray: 1/1; ratio: 1; coefficient: 3; D: 0; offset: 3 | decimal: 1 | multiply: 1/3·3 → 3/3 | exact |
| 1/0 | 1/0 | as written: 1/0; named: ω | ray: 1/0; ratio: ω; germ: 1/1·0^(-1/1); coefficient: 1; D: -1; offset: 1 | — | — | exact |
| 2.5/0 | 2.5/0 | as written: 2.5/0 | ray: 1/0; ratio: ω; germ: 2.5/1·0^(-1/1); coefficient: 2.5; D: -2.5; offset: 2.5 | — | — | exact |
| 0/0 | 0/0 | as written: 0/0; named: 0ω | ray: 0/0; ratio: 0ω; germ: 1/1·0^(0/1); D: 0; offset: 0 | — | — | exact |
| ω | ω | as written: ω | ray: 1/0; ratio: ω; germ: 1/1·0^(-1/1); coefficient: 1; D: -1; offset: 1 | — | — | exact |
| ω + 0.5 | 1.0/0 | as written: 1.0/0; named: ω | | | add: ω + 0.5 → 1.0/0 | exact |
| 0·ω | 0/0 | as written: 0/0; named: 0ω | | | multiply: 0·ω → 0/0 | exact |

## decimal small

Sixteen digits. A result with more is rounded, and the answer says so.

| input | answer | approximations | steps | rung |
|---|---|---|---|---|
| 1/3 | 1/3 | decimal: 0.3333333333333333 | — | exact |
| 12345678901234567 | 12345678901234567 | decimal: 12345678901234570 | — | up to error |
| 0.1234567890123456 + 0.00000000000000001 | 0.1234567890123456 | decimal: 0.1234567890123456 | add: 0.1234567890123456 + 0.00000000000000001 → 0.1234567890123456 | up to error |

## ieee64

| input | answer | forms | projections | approximations | steps | rung |
|---|---|---|---|---|---|---|
| 1 + 2 | 3 | as written: 3 | — | decimal: 3 | add: 1 + 2 → 3 | up to error |
| 0.1 + 0.2 | 0.30000000000000004 | | | decimal: 0.30000000000000004 | add: 0.1 + 0.2 → 0.30000000000000004 | up to error |
| 9007199254740992 + 1 | 9007199254740992 | | | | add: 9007199254740992 + 1 → 9007199254740992 | up to error |
| 2·0.1 | 0.2 | | | | multiply: 2·0.1 → 0.2 | up to error |
| -0 | -0 | | | decimal: -0 | — | up to error |
| 0 - 0 | 0 | | | | subtract: 0 - 0 → 0 | up to error |
| -0 + 0 | 0 | | | | add: -0 + 0 → 0 | up to error |
| 1/2 | 1/2 | as written: 1/2 | D: 1; offset: 1 | decimal: 0.5 | — | up to error |
| 2/4 | 2/4 | | D: 2; offset: 2 | decimal: 0.5 | — | up to error |
| 1/3 + 1/3 | 6/9 | | D: 3; offset: 6 | decimal: 0.6666666666666667 | add: 1/3 + 1/3 → 6/9 | up to error |
| 0.1/1 | 0.1/1 | | D: 0.9; offset: 0.1 | decimal: 0.1 | — | up to error |
| 1/0 | 1/0 | as written: 1/0; named: ω | germ: 1/1·0^(-1/1); D: -1; offset: 1 | — | — | up to error |
| 0/0 | 0/0 | as written: 0/0; named: 0ω | germ: 1/1·0^(0/1); D: 0; offset: 0 | — | — | up to error |
| ω + 1 | 1/0 | as written: 1/0; named: ω | | | add: ω + 1 → 1/0 | up to error |
| 1/-0 | 1/(-0) | as written: 1/(-0); named: ω | germ: 1/1·0^(-1/1); D: -1; offset: 1 | — | — | up to error |
| 100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000·10 | refused: past the largest double | | | | | |
| 2100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000 | refused: past the largest double | | | | | |

## default

Nothing that stages 1–3 build is refused over any number type now. What is left is refused the same way in each; a
variable is answered since stage 6, left as written, and `i` since stage 8.

| input | answer |
|---|---|
| i | i |
| x + 1 | x + 1 |
