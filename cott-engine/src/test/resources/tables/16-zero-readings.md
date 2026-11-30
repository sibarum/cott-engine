# Stage 16: the rest of the zero files, as readings

Stages 12–14 built `Z`'s product, sums of orders, the residual, `E` and `B`, and with them a complex coefficient and
`0^Ω`. What is left of cott-lean's zero files is readings: each a quotient of the value, shown as projections. No
value changes.

**A point and an order** (`T/ZeroPoint.lean`). A zero order whose coefficient is a number, real or complex, and not `0`
has two more readings:

- **log** (`ZT.log`): `ln N(c)`, the natural logarithm of the coefficient's squared norm, and its turn, beside the
  order kept whole. The product becomes `+` at both levels (`log_mul`). The turn forgets the winding.
- **polar** (`ZT.polar`), the standard part's: the turn of `c`, and the magnitude as a scale ratio, `ln N(c) : 1` at
  the order `0`, zero's `−1 : 0` at a positive order and `ω`'s `1 : 0` at a negative one. None where the order has no
  value. Scaling by zero keeps the direction and drops the magnitude, so `0·1` and `0·2` read alike
  (`polar_forgets`).

`0·ω·(−1)` and `0²·ω³·(−1)` both read scale `0 : 0` in `L` and keep different orders (`L_forgets_order`).

**In traction's products** (`T/ZeroAlgebra.lean`). On whole orders `(n, 1)` with a real number coefficient, a zero order
or a sum of them reads as a traction pair in each product, where `0` meets one relation. In the rows of `qtimes` the
unit is traction's `0 = 0/1` and `Z`'s zero goes to traction's `ω = 1/0` (`toUnit`, `gauss_zero`):

```
under ⊗   ω² = −1, ω⁻¹ = −ω      0^(2/1) reads 0/(-1), the −1 (gauss_two); 0^(4/1) reads 0/1 (gauss_four)
under ⊚   ω² = 1,  ω⁻¹ = ω       0^(2/1) reads 0/1 (split_two)
under +   ω² = 0                  0^(2/1) reads 0/0; a negative order has none
under *   0·0 = 0, unit 1/1       c reads c/c, c·0^n reads 0/c for n ≥ 1; a negative order has none
```

Each relation is what that product loses of `Z`. A sum reads as its terms' readings added coordinatewise, `⊕`
(uncited: `toUnit` is linear in the coefficient). The `+` and `*` rows are the file's prose, with no Lean definition.

**`B` as a direction** (`zeroRatio_arg`). `E(q, 0) / E(p, 0)` is `B(p, q) = log_p q`. The point
`E(q, 0) + i·E(p, 0) = −0·(ln q + i·ln p)` turns by the turn of `ln q + i·ln p` and half a turn more, from
`ln 0 = −ω`. It keeps the quadrant that `B`'s ratio loses. It is exact on the axes and the diagonals, and otherwise
written `turn(ln q + ln p·i) + 1/2`. Here `ln q` is written `ln|q²|`, as `L` writes scales; the factor `2` does not
move the turn.

**Germ** (`T/ZeroOver.lean`). A ratio pair with a literal `0` in it reads that `0` as `Z`'s zero, `1·0¹`: `0/q` reads
`(1/q)·0^(1/1)`, `p/0` reads `(p/1)·0^(-1/1)`, and `0/0` reads `1`, `(1/1)·0^(0/1)` (`germ_zero_zero`). It is a
reading only: `0/0` stays `0ω`, and `0/2·3/0` is still traction's `0/0`. The germs multiplied are `3/2`
(`germ_zero_two_mul_three_zero`).

## integer

A point and an order.

| input | answer | projections |
|---|---|---|
| 5·0^(1/1) | 5·0^(1/1) | ratio: 5·0^1; direction: 5·0^1; log scale: ln\|25\|; log turn: 0; polar scale: -1/0; polar turn: 0; under ⊗: 5/0; under ⊚: 5/0; under +: 5/0; under *: 0/5 |
| 5·0^(0/1) | 5·0^(0/1) | ratio: 5; direction: 5; log scale: ln\|25\|; log turn: 0; polar scale: ln\|25\|/1; polar turn: 0; under ⊗: 0/5; under ⊚: 0/5; under +: 0/5; under *: 5/5 |
| 0^(1/2) | 0^(1/2) | ratio: 0^(1/2); direction: 0^(1/2); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 |
| (3 + 4i)·0^(2/1) | (3 + 4i)·0^(2/1) | ratio: (3 + 4i)·0^2; direction: (3 + 4i)·0^2; log scale: ln\|25\|; log turn: turn(3 + 4i); polar scale: -1/0; polar turn: turn(3 + 4i) |
| i·0^(-1/1) | i·0^(-1/1) | ratio: i·0^-1; direction: i·0^-1; log scale: 0; log turn: 1/4; polar scale: 1/0; polar turn: 1/4 |
| -0^(1/1) | -0^(1/1) | ratio: -0^1; direction: -0^1; log scale: 0; log turn: 1/2; polar scale: -1/0; polar turn: 1/2; under ⊗: -1/0; under ⊚: -1/0; under +: -1/0; under *: 0/(-1) |
| 0^ω | 0^(1/0) | direction: -1; log scale: 0; log turn: 0 |
| 0·0^(1/1) | 0·0^(1/1) | ratio: 0·0^1; direction: 0·0^1; under ⊗: 0/0; under ⊚: 0/0; under +: 0/0; under *: 0/0 |
| (2 + i)·0^(1/1)·(1 - i)·0^(1/1) | (3 - i)·0^(2/1) | ratio: (3 - i)·0^2; direction: (3 - i)·0^2; log scale: ln\|10\|; log turn: turn(3 - i); polar scale: -1/0; polar turn: turn(3 - i) |

## integer

`polar_forgets` and `L_forgets_order`: two values, one reading.

| input | answer | projections |
|---|---|---|
| 0^(1/1)·1 | 0^(1/1) | |
| 0^(1/1)·2 | 2·0^(1/1) | ratio: 2·0^1; direction: 2·0^1; log scale: ln\|4\|; log turn: 0; polar scale: -1/0; polar turn: 0; under ⊗: 2/0; under ⊚: 2/0; under +: 2/0; under *: 0/2 |
| 0^(1/1)·0^(-1/1)·(-1) | -0^(0/1) | ratio: -1; direction: -1; log scale: 0; log turn: 1/2; polar scale: 0/1; polar turn: 1/2; under ⊗: 0/(-1); under ⊚: 0/(-1); under +: 0/(-1); under *: -1/(-1) |
| 0^(2/1)·0^(-3/1)·(-1) | -0^(-1/1) | ratio: -0^-1; direction: -0^-1; log scale: 0; log turn: 1/2; polar scale: 1/0; polar turn: 1/2; under ⊗: 1/0; under ⊚: -1/0 |

## integer

In traction's products.

| input | answer | projections |
|---|---|---|
| 0^(2/1) | 0^(2/1) | ratio: 0^2; direction: 0^2; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0; under ⊗: 0/(-1); under ⊚: 0/1; under +: 0/0; under *: 0/1 |
| 0^(3/1) | 0^(3/1) | ratio: 0^3; direction: 0^3; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0; under ⊗: -1/0; under ⊚: 1/0; under +: 0/0; under *: 0/1 |
| 0^(4/1) | 0^(4/1) | ratio: 0^4; direction: 0^4; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0; under ⊗: 0/1; under ⊚: 0/1; under +: 0/0; under *: 0/1 |
| 0^(-1/1) | 0^(-1/1) | ratio: 0^-1; direction: 0^-1; log scale: 0; log turn: 0; polar scale: 1/0; polar turn: 0; under ⊗: -1/0; under ⊚: 1/0 |
| 0^(2/2) | 0^(2/2) | ratio: 0^1; direction: 0^1; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 |
| 1 + 0^(1/1) | 1 + 0^(1/1) | standard part: 1; under ⊗: 1/1; under ⊚: 1/1; under +: 1/1; under *: 1/2 |
| 3·0^(1/1) + 2·0^(2/1) | 3·0^(1/1) + 2·0^(2/1) | standard part: 0; under ⊗: 3/(-2); under ⊚: 3/2; under +: 3/0; under *: 0/5 |
| (1 + 0^(1/1))^2 | 1 + 2·0^(1/1) + 0^(2/1) | standard part: 1; under ⊗: 2/0; under ⊚: 2/2; under +: 2/1; under *: 1/4 |
| 0^(1/1) + 0^(-1/1) | 0^(1/1) + 0^(-1/1) | under ⊗: 0/0; under ⊚: 2/0 |
| 1 + 0^(1/2) | 1 + 0^(1/2) | — |

## integer

`B` as a direction.

| input | answer | projections |
|---|---|---|
| log_0(8)/log_0(4) | log_0(8)/log_0(4) | scale ratio: 3/2; turn ratio: 0ω; direction: turn(ln\|64\| + ln\|16\|·i) + 1/2 |
| log_0(4)/log_0(4) | log_0(4)/log_0(4) | scale ratio: 1; turn ratio: 0ω; direction: -3/8 |
| log_0(1/4)/log_0(4) | log_0(1/4)/log_0(4) | scale ratio: -1; turn ratio: 0ω; direction: -1/8 |
| log_0(1)/log_0(4) | log_0(1)/log_0(4) | scale ratio: 0; turn ratio: 0ω; direction: -1/4 |
| log_0(4)/log_0(1/4) | log_0(4)/log_0(1/4) | scale ratio: -1; turn ratio: 0ω; direction: 3/8 |
| log_4(8) | log_4(8) | scale ratio: 3/2; turn ratio: 0ω |
| log_0(8)/log_0(4) + 1 | log_0(8)/log_0(4) + 1 | |

## integer

Germ.

| input | answer | projections |
|---|---|---|
| 0/2 | 0/2 | ray: 0/1; ratio: 0; germ: 1/2·0^(1/1); coefficient: 2; D: 2; offset: 0 |
| 3/0 | 3/0 | ray: 1/0; ratio: ω; germ: 3/1·0^(-1/1); coefficient: 3; D: -3; offset: 3 |
| 0/0 | 0/0 | ray: 0/0; ratio: 0ω; germ: 1/1·0^(0/1); D: 0; offset: 0 |
| _0 | _0 | ray: 0/(-1); ratio: 0; germ: 1/(-1)·0^(1/1); coefficient: -1; D: -1; offset: 0 |
| 2/3 | 2/3 | ray: 2/3; ratio: 2/3; coefficient: 1; D: 1; offset: 2 |
| 0/2·3/0 | 0/0 | ray: 0/0; ratio: 0ω; germ: 1/1·0^(0/1); D: 0; offset: 0 |
| (1/2·0^(1/1))·(3/1·0^(-1/1)) | 3/2·0^(0/1) | ratio: 3/2; direction: 3/2 |

## decimal

| input | answer | projections |
|---|---|---|
| 0.5·0^(1/1) | 0.5·0^(1/1) | ratio: 0.5·0^1; direction: 0.5·0^1; log scale: ln\|0.25\|; log turn: 0; polar scale: -1/0; polar turn: 0; under ⊗: 0.5/0; under ⊚: 0.5/0; under +: 0.5/0; under *: 0/0.5 |
| 0.0/2.5 | 0.0/2.5 | |

## ieee64

| input | answer | projections |
|---|---|---|
| log_0(8)/log_0(4) | log_0(8)/log_0(4) | scale ratio: 3/2; turn ratio: 0ω; direction: turn(ln\|64\| + ln\|16\|·i) + 1/2 |
