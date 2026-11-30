# Stage 3: /, including by 0, over Integer

`a / b` makes a pair, the ratio of `a` to `b`, and the pair is never reduced: `2/4` is the pair `2/4`, `1/0` is `ω`, and
`0/0` is `0ω`. Once there is a pair, `+`, `−`, `×` and a sign work on it, cross-multiplying as cott-lean's `T` does:

```
a/b + c/d = (ad + bc)/bd      a/b · c/d = ac/bd      a/b ÷ c/d = ad/bc      −(a/b) = (−a)/b
```

A whole number meeting a pair is the pair `n/1`. Two whole numbers that never meet a `/` stay whole numbers, as in
stages 1 and 2.

The first form is the pair as reached, written `p/q`. Two more readings come after it:

- **named**, a form: the pair's own name, when it has one and was not written that way. `1/0` is `ω`, `-1/0` is `-ω`,
  `0/0` is `0ω`. These are the same pair, so the form is exact.
- **ray** and **ratio**, projections, each a quotient. *ray* divides out the common factor and keeps the signs where they
  are, so `2/4` is `1/2` and `1/(-2)` stays `1/(-2)`. *ratio* also lets the sign move, and writes the result as an
  ordinary number: `1/(-2)` is `-1/2`, `6/3` is `2`, any `p/0` is `ω`, and `0/0` is kept apart as `0ω`.

The decimal is to 16 significant digits, up to error where it does not end. A pair over `0` has no decimal.

## integer

| input | answer | forms | projections | approximations | steps |
|---|---|---|---|---|---|
| 1/2 | 1/2 | as written: 1/2 | ray: 1/2; ratio: 1/2; coefficient: 1; D: 1; offset: 1 | decimal: 0.5 | — |
| 2/4 | 2/4 | as written: 2/4 | ray: 1/2; ratio: 1/2; coefficient: 2; D: 2; offset: 2 | decimal: 0.5 | — |
| 6/3 | 6/3 | as written: 6/3 | ray: 2/1; ratio: 2; coefficient: 3; D: -3; offset: 6 | decimal: 2 | — |
| 1/3 | 1/3 | | ray: 1/3; ratio: 1/3; coefficient: 1; D: 2; offset: 1 | decimal: 0.3333333333333333 | — |
| 2/3 | 2/3 | | | decimal: 0.6666666666666667 | — |
| 0/5 | 0/5 | | ray: 0/1; ratio: 0; germ: 1/5·0^(1/1); coefficient: 5; D: 5; offset: 0 | decimal: 0 | — |
| -1/2 | -1/2 | | ray: -1/2; ratio: -1/2; coefficient: 1; D: 3; offset: -1 | decimal: -0.5 | — |
| 1/-2 | 1/(-2) | | ray: 1/(-2); ratio: -1/2; coefficient: -1; D: -3; offset: 1 | decimal: -0.5 | — |
| -2/-4 | -2/(-4) | | ray: -1/(-2); ratio: 1/2; coefficient: -2; D: -2; offset: -2 | decimal: 0.5 | — |
| (4 + 2)/3 | 6/3 | | | | add: (4 + 2)/3 → 6/3 |
| 12/(2·3) | 12/6 | | | | multiply: 12/(2·3) → 12/6 |
| 1/2/3 | 1/6 | | | | divide: 1/2/3 → 1/6 |
| 1/(2/3) | 3/2 | | | | divide: 1/(2/3) → 3/2 |
| (1/2)/(3/4) | 4/6 | | ray: 2/3; ratio: 2/3; coefficient: 2; D: 2; offset: 4 | | divide: 1/2/(3/4) → 4/6 |

## integer

By zero. Each of these is a pair like any other; the name is a form, and `ω`'s ratio is `ω`.

| input | answer | forms | projections | approximations | steps |
|---|---|---|---|---|---|
| 1/0 | 1/0 | as written: 1/0; named: ω | ray: 1/0; ratio: ω; germ: 1/1·0^(-1/1); coefficient: 1; D: -1; offset: 1 | — | — |
| 2/0 | 2/0 | as written: 2/0 | ray: 1/0; ratio: ω; germ: 2/1·0^(-1/1); coefficient: 2; D: -2; offset: 2 | — | — |
| -1/0 | -1/0 | as written: -1/0; named: -ω | ray: -1/0; ratio: ω; germ: -1/1·0^(-1/1); coefficient: -1; D: 1; offset: -1 | — | — |
| 0/0 | 0/0 | as written: 0/0; named: 0ω | ray: 0/0; ratio: 0ω; germ: 1/1·0^(0/1); D: 0; offset: 0 | — | — |
| ω | ω | as written: ω | ray: 1/0; ratio: ω; germ: 1/1·0^(-1/1); coefficient: 1; D: -1; offset: 1 | — | — |
| 1/(1 - 1) | 1/0 | | | | subtract: 1/(1 - 1) → 1/0 |

## integer

`+`, `−`, `×` and a sign, with a pair on either side.

| input | answer | forms | projections | approximations | steps |
|---|---|---|---|---|---|
| 1/2 + 1/2 | 4/4 | as written: 4/4 | ray: 1/1; ratio: 1; coefficient: 4; D: 0; offset: 4 | decimal: 1 | add: 1/2 + 1/2 → 4/4 |
| 1/2 + 1 | 3/2 | | | | add: 1/2 + 1 → 3/2 |
| 1 + 1/2 | 3/2 | | | | add: 1 + 1/2 → 3/2 |
| 6/3 + 1 | 9/3 | | ray: 3/1; ratio: 3; coefficient: 3; D: -6; offset: 9 | | add: 6/3 + 1 → 9/3 |
| 1/2 - 1/3 | 1/6 | | | | subtract: 1/2 - 1/3 → 1/6 |
| 1/2 - 1/2 | 0/4 | | ray: 0/1; ratio: 0; germ: 1/4·0^(1/1); coefficient: 4; D: 4; offset: 0 | decimal: 0 | subtract: 1/2 - 1/2 → 0/4 |
| 1 - 1/2 | 1/2 | | | | subtract: 1 - 1/2 → 1/2 |
| 2·(1/2) | 2/2 | | ray: 1/1; ratio: 1; coefficient: 2; D: 0; offset: 2 | | multiply: 2·(1/2) → 2/2 |
| 2(1/2) | 2/2 | | | | multiply: 2(1/2) → 2/2 |
| (1/2)(2/3) | 2/6 | | | | multiply: (1/2)(2/3) → 2/6 |
| 1/2·3 | 3/2 | | | | multiply: 1/2·3 → 3/2 |
| -(1/2) | -1/2 | | | | negate: -(1/2) → -1/2 |
| -(1/(-2)) | -1/(-2) | | ray: -1/(-2); ratio: 1/2; coefficient: -1; D: -1; offset: -1 | | negate: -(1/(-2)) → -1/(-2) |
| (1 + 1/2)/(1 - 1/2) | 6/2 | | ray: 3/1; ratio: 3; coefficient: 2; D: -4; offset: 6 | | add: (1 + 1/2)/(1 - 1/2) → 3/2/(1 - 1/2); subtract: 3/2/(1 - 1/2) → 3/2/(1/2); divide: 3/2/(1/2) → 6/2 |

## integer

With `ω` and `0ω`. These follow from the cross-multiplying `+` and the componentwise `×`, and are listed because they
look least like ordinary arithmetic.

| input | answer | forms | projections | steps |
|---|---|---|---|---|
| ω + 1 | 1/0 | as written: 1/0; named: ω | | add: ω + 1 → 1/0 |
| ω + ω | 0/0 | as written: 0/0; named: 0ω | | add: ω + ω → 0/0 |
| ω - ω | 0/0 | | | subtract: ω - ω → 0/0 |
| 2ω | 2/0 | as written: 2/0 | ray: 1/0; ratio: ω; germ: 2/1·0^(-1/1); coefficient: 2; D: -2; offset: 2 | multiply: 2ω → 2/0 |
| 0·ω | 0/0 | as written: 0/0; named: 0ω | | multiply: 0·ω → 0/0 |
| ω·0 | 0/0 | | | multiply: ω·0 → 0/0 |
| ω·ω | 1/0 | | | multiply: ω·ω → 1/0 |
| 1/ω | 0/1 | | ray: 0/1; ratio: 0; germ: 1/1·0^(1/1); coefficient: 1; D: 1; offset: 0 | divide: 1/ω → 0/1 |
| -ω | -1/0 | as written: -1/0; named: -ω | | negate: -ω → -1/0 |
| 0/0 + 1 | 0/0 | | | add: 0/0 + 1 → 0/0 |
| 0/0·2 | 0/0 | | | multiply: 0/0·2 → 0/0 |

## integer small

Each side of a pair is held to the size limit.

| input | answer |
|---|---|
| 1/18446744073709551615 | 1/18446744073709551615 |
| (1/4294967296)(1/4294967296) | refused: more than 64 bits |
| 18446744073709551615/2 + 1 | refused: more than 64 bits |

## default

| input | answer |
|---|---|
| 1/x | 1/x |
| 1/i | 1/i |
| 1/ | refused: expression ends too soon |
