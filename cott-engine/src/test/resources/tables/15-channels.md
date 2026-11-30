# Stage 15: the hidden channels of the ratio and D

cott-lean's `T/Channels.lean`. A reading keeps one number of the two in a pair, so it has a **hidden channel**: what can
change about the pair without changing the reading. The ratio's is a **coefficient**, `6/2 = 2·(3/1)` (`Q_scaleBy`).
`D = q − p`'s is an **offset** along the diagonal, `(695, 700) = (0, 5) + 695·(1, 1)` (`D_shiftBy`, `eq_shiftBy_D`).

A pair `p/q` over a real number type now has three more projections after its ray and ratio, each a quotient:

- **coefficient**: the `k` with the pair `k` times the ratio's own pair, so `6/2` is `2` times `3/1` and `1/(-2)` is
  `-1` times `-1/2`. The ratio and the coefficient together give back the pair. `0/0` has none, and nor does a number
  type with no gcd, as it has no ray.
- **D**: `q − p`.
- **offset**: `p`, so the pair is `(0, D)` shifted by the offset. D and the offset together give back the pair.

A complex ratio pair has none of these: cott-lean's channels are over the reals.

The channels' maps are built in, as keywords, and work on the coordinates, not through the pair's `+` and `·`:

```
scale(k, x) = (k·p, k·q)        scaleBy: keeps the ratio, moves the coefficient
shift(t, x) = (p + t, q + t)    shiftBy: keeps D, moves the offset
```

`scale(2, 3/1)` is `6/2`, where `2·(3/1)` is `6/1`. A whole number `n` is the pair `n/1`, and the answer is a pair.
`k` and `t` are numbers; a pair there, or anything with no rule, is left as written.

The channels cross unequally. A coefficient acts on D as a coefficient, `D(k·x) = k·D(x)` (`D_scaleBy`), but an offset's
effect on the ratio is not a function of the ratio (`shiftBy_not_function_of_Q`): `3/1` and `6/2` both read `3`, and
shifted by `1` read `2` and `7/3`. They do not commute: scaling after a shift is a larger shift after scaling
(`scaleBy_shiftBy`).

## integer

| input | answer | projections |
|---|---|---|
| 6/2 | 6/2 | ray: 3/1; ratio: 3; coefficient: 2; D: -4; offset: 6 |
| 3/1 | 3/1 | ray: 3/1; ratio: 3; coefficient: 1; D: -2; offset: 3 |
| 695/700 | 695/700 | ray: 139/140; ratio: 139/140; coefficient: 5; D: 5; offset: 695 |
| 1/-2 | 1/(-2) | ray: 1/(-2); ratio: -1/2; coefficient: -1; D: -3; offset: 1 |
| -2/-4 | -2/(-4) | ray: -1/(-2); ratio: 1/2; coefficient: -2; D: -2; offset: -2 |
| -3/0 | -3/0 | ray: -1/0; ratio: ω; germ: -3/1·0^(-1/1); coefficient: -3; D: 3; offset: -3 |
| 0/5 | 0/5 | ray: 0/1; ratio: 0; germ: 1/5·0^(1/1); coefficient: 5; D: 5; offset: 0 |
| 0/0 | 0/0 | ray: 0/0; ratio: 0ω; germ: 1/1·0^(0/1); D: 0; offset: 0 |

## integer

The maps.

| input | answer | projections | steps |
|---|---|---|---|
| scale(2, 3/1) | 6/2 | ray: 3/1; ratio: 3; coefficient: 2; D: -4; offset: 6 | scale: scale(2, 3/1) → 6/2 |
| 2·(3/1) | 6/1 | | |
| scale(-1, 1/2) | -1/(-2) | | scale: scale(-1, 1/2) → -1/(-2) |
| scale(0, 1/2) | 0/0 | | |
| scale(3, 2) | 6/3 | | scale: scale(3, 2) → 6/3 |
| shift(695, 0/5) | 695/700 | | shift: shift(695, 0/5) → 695/700 |
| shift(1, 3/1) | 4/2 | ray: 2/1; ratio: 2; coefficient: 2; D: -2; offset: 4 | shift: shift(1, 3/1) → 4/2 |
| shift(1, 6/2) | 7/3 | ray: 7/3; ratio: 7/3; coefficient: 1; D: -4; offset: 7 | shift: shift(1, 6/2) → 7/3 |
| shift(-3, 3) | 0/(-2) | | |
| shift(1, 1/0) | 2/1 | | |

## integer

`example_695_700`: `(695, 700)` is `(0, 1)` scaled by `5` and shifted by `695`, or scaled by `5` after a shift of
`695/5 = 139`: the ratio sees the offset only per unit of coefficient (`Q_shiftBy_scaleBy`). Scaling after a shift is a
larger shift after scaling (`scaleBy_shiftBy`), so the order matters.

| input | answer | steps |
|---|---|---|
| shift(695, scale(5, 0/1)) | 695/700 | scale: shift(695, scale(5, 0/1)) → shift(695, 0/5); shift: shift(695, 0/5) → 695/700 |
| scale(5, shift(139, 0/1)) | 695/700 | shift: scale(5, shift(139, 0/1)) → scale(5, 139/140); scale: scale(5, 139/140) → 695/700 |
| scale(5, shift(695, 0/1)) | 3475/3480 | |
| scale(2, shift(1, 3/1)) | 8/4 | |
| shift(2, scale(2, 3/1)) | 8/4 | |

## integer

What has no rule is left as written.

| input | answer | projections |
|---|---|---|
| shift(1/2, 2/3) | shift(1/2, 2/3) | — |
| scale(2, 0^(1/2)) | scale(2, 0^(1/2)) | — |
| shift(x, 2/3) | shift(x, 2/3) | — |
| shift(1) | refused: shift takes two arguments | |

## decimal

| input | answer | projections |
|---|---|---|
| 0.5/2 | 0.5/2 | ray: 1/4; ratio: 1/4; coefficient: 0.5; D: 1.5; offset: 0.5 |
| shift(0.5, 2/3) | 2.5/3.5 | ray: 5/7; ratio: 5/7; coefficient: 0.5; D: 1.0; offset: 2.5 |

## ieee64

A number type with no gcd has no ray, and so no coefficient.

| input | answer | projections |
|---|---|---|
| 6/2 | 6/2 | D: -4; offset: 6 |

## integer

A complex pair has none of the three.

| input | projections |
|---|---|
| (2 + i)/(1 + i) | — |
