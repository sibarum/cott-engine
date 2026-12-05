# Stage 11: the logarithm, log_b(z)

`log_b(z)` is cott-lean's logarithm as a pair (`CottLean/T/LogPair.lean`, `T/Bases.lean`): two coordinates, a
**scale** and a **turn**, each a ratio kept unreduced, each over the base's own unit:

```
L(q + p·i) = (ln N : 1,  turn : 1)              N = p² + q², the turn in (−1/2, 1/2]
log_b z    = (scale ÷ scale unit,  turn ÷ turn unit)     (a : b) ÷ (c : d) = (a·d : b·c)
```

`log(z)` and `ln(z)` are `log_e(z)`, with `e` the base `e = b` set: by default `1` over Integer and Decimal, whose scale
unit is `0 : 1`, so every scale is over `0`, and the classical `e` over IEEE. A base is held by its units. `1` is a
whole turn, `-1` and `i` count half and quarter turns, and `0` and `ω` have a scale unit over `0` and the turn unit
`0 : 0` (`Base.zero`, `Base.omega`). Any other base is its own logarithm (`Base.ofPoint`), so `log_2(8)` is
`ln 64 : ln 4`. `log(0)` is `−1 : 0` with no turn (`Lzero`).

The answer is kept as written. Its coordinates are two forms, `scale` and `turn`. In them `ln|N|` is the natural
logarithm of the point's squared norm `N`, and `turn(3 + 4i)` is a turn off the eighths, where it is irrational. Neither
is worked out to digits. Their base cancels in any ratio of two scales.

- **ratio** is each coordinate's quotient by every non-zero multiple, exact where there is one. Each `ln N` is written
  over a coprime basis of the numbers in it, so `ln 256 : ln 16` is `8 ln 2 : 4 ln 2`, ratio `2`. A coordinate over `0`
  has the ratio `ω`, and `0 : 0` the ratio `0ω`, as a pair has.
- **decimal** comes from the ratio where it is exact, and otherwise from doubles.

`L` has its own arithmetic. `+` is the logarithm of the product, each coordinate a fraction `+` (`Lmul`, `pairPlus`).
The rest is uncited:

- a sign turns each coordinate's top;
- a number or a ratio pair multiplies each coordinate by the ratio pair's `×`, so `3·log_2(4)` is `3 ln 16 : ln 4`, and
  a logarithm over one turns that pair over;
- `log(a/b)` is `log(a) − log(b)`, which gives `L(ω) = (1 : 0, 0 : 1)` (`Lomega`).

There is no product of two logarithms in cott-lean, so `log(2)·log(3)` is left as written, with no value. So is a
logarithm beside a number.

## integer

A base other than a named one is its own logarithm.

| input | answer | forms | projections | approximations | steps |
|---|---|---|---|---|---|
| log_4(16) | log_4(16) | as written: log_4(16); scale: ln\|256\|/ln\|16\|; turn: 0/0 | scale ratio: 2; turn ratio: 0ω | scale: 2 | — |
| log_2(8) | log_2(8) | as written: log_2(8); scale: ln\|64\|/ln\|4\|; turn: 0/0 | scale ratio: 3; turn ratio: 0ω | scale: 3 | — |
| log_4(8) | log_4(8) | as written: log_4(8); scale: ln\|64\|/ln\|16\|; turn: 0/0 | scale ratio: 3/2; turn ratio: 0ω | scale: 1.5 | — |
| log_2(1/8) | log_2(1/8) | as written: log_2(1/8); scale: -ln\|64\|/ln\|4\|; turn: 0/0 | scale ratio: -3; turn ratio: 0ω | scale: -3 | — |
| log_2(3) | log_2(3) | as written: log_2(3); scale: ln\|9\|/ln\|4\|; turn: 0/0 | turn ratio: 0ω | scale: 1.584962500721156 | — |
| log_6(36) | log_6(36) | as written: log_6(36); scale: ln\|1296\|/ln\|36\|; turn: 0/0 | scale ratio: 2; turn ratio: 0ω | scale: 2 | — |
| log_2(1 + 3) | log_2(4) | | scale ratio: 2; turn ratio: 0ω | | add: log_2(1 + 3) → log_2(4) |
| log_(1 + i)(2i) | log_(1 + i)(2i) | as written: log_(1 + i)(2i); scale: ln\|4\|/ln\|2\|; turn: 0.25/0.125 | scale ratio: 2; turn ratio: 2 | scale: 2; turn: 2 | — |
| log_2(1) | log_2(1) | as written: log_2(1); scale: 0/ln\|4\|; turn: 0/0 | scale ratio: 0; turn ratio: 0ω | scale: 0 | — |

## integer

`log(z)` is `log_e(z)`, and `e` is `1` by default: a whole turn, whose scale unit is `0 : 1`. So the scale is always over
`0`, and the turn is in whole turns.

| input | answer | forms | projections | approximations |
|---|---|---|---|---|
| log(2) | log(2) | as written: log(2); scale: ln\|4\|/0; turn: 0/1 | scale ratio: ω; turn ratio: 0 | turn: 0 |
| ln(2) | ln(2) | as written: ln(2); scale: ln\|4\|/0; turn: 0/1 | scale ratio: ω; turn ratio: 0 | turn: 0 |
| log_e(2) | log_e(2) | as written: log_e(2); scale: ln\|4\|/0; turn: 0/1 | scale ratio: ω; turn ratio: 0 | turn: 0 |
| log_1(2) | log_1(2) | as written: log_1(2); scale: ln\|4\|/0; turn: 0/1 | scale ratio: ω; turn ratio: 0 | turn: 0 |
| log(1) | log(1) | as written: log(1); scale: 0/0; turn: 0/1 | scale ratio: 0ω; turn ratio: 0 | turn: 0 |
| log(-1) | log(-1) | as written: log(-1); scale: 0/0; turn: 0.5/1 | scale ratio: 0ω; turn ratio: 1/2 | turn: 0.5 |
| log(i) | log(i) | as written: log(i); scale: 0/0; turn: 0.25/1 | scale ratio: 0ω; turn ratio: 1/4 | turn: 0.25 |
| log(-i) | log(-i) | as written: log(-i); scale: 0/0; turn: -0.25/1 | scale ratio: 0ω; turn ratio: -1/4 | turn: -0.25 |
| log(1 + i) | log(1 + i) | as written: log(1 + i); scale: ln\|2\|/0; turn: 0.125/1 | scale ratio: ω; turn ratio: 1/8 | turn: 0.125 |
| log(-1 - i) | log(-1 - i) | as written: log(-1 - i); scale: ln\|2\|/0; turn: -0.375/1 | scale ratio: ω; turn ratio: -3/8 | turn: -0.375 |
| log(3 + 4i) | log(3 + 4i) | as written: log(3 + 4i); scale: ln\|25\|/0; turn: turn(3 + 4i)/1 | scale ratio: ω | turn: 0.1475836176504333 |
| log(3 - 4i) | log(3 - 4i) | as written: log(3 - 4i); scale: ln\|25\|/0; turn: turn(3 - 4i)/1 | scale ratio: ω | turn: -0.1475836176504333 |

## integer

`0` and `ω`: `log(0)` is `Lzero`, `−1 : 0` with no turn, and `log(ω)`, through `log(1) − log(0)`, is `Lomega`, `1 : 0`.

| input | answer | forms | projections |
|---|---|---|---|
| log(0) | log(0) | as written: log(0); scale: -1/0; turn: 0/1 | scale ratio: ω; turn ratio: 0 |
| log(ω) | log(ω) | as written: log(ω); scale: 1/0; turn: 0/1 | scale ratio: ω; turn ratio: 0 |
| log(1/0) | log(1/0) | as written: log(1/0); scale: 1/0; turn: 0/1 | scale ratio: ω; turn ratio: 0 |
| log(0/0) | log(0/0) | as written: log(0/0); scale: 0/0; turn: 0/1 | scale ratio: 0ω; turn ratio: 0 |
| log(_0) | log(_0) | as written: log(_0); scale: -1/0; turn: -0.5/1 | scale ratio: ω; turn ratio: -1/2 |

## integer

A named base is held by its units (`T/Bases.lean`): `-1` counts half turns and `i` quarter turns, and `0` and `ω` have
a scale unit over `0` and no turn. So `log_ω(z)` is `0 : 1` for every `z` (`logBase_omega`).
Base `0`'s L pair, `0 : −1` for every `z` (`logBase_zero`), multiplies the `ln` away; since stage 14 `log_0(z)` is
cott-lean's `E` instead, which keeps it (`14-zero-log.md`). `e = b` sets the base `log(z)` uses.

| input | answer | forms | projections |
|---|---|---|---|
| log_-1(i) | log_-1(i) | as written: log_-1(i); scale: 0/0; turn: 0.25/0.5 | scale ratio: 0ω; turn ratio: 1/2 |
| log_(-1)(-1) | log_-1(-1) | as written: log_-1(-1); scale: 0/0; turn: 0.5/0.5 | scale ratio: 0ω; turn ratio: 1 |
| log_i(-1) | log_i(-1) | as written: log_i(-1); scale: 0/0; turn: 0.5/0.25 | scale ratio: 0ω; turn ratio: 2 |
| log_0(5) | log_0(5) | as written: log_0(5); E: -0·ln\|5\| | — |
| log_ω(5) | log_ω(5) | as written: log_ω(5); scale: 0/1; turn: 0/0 | scale ratio: 0; turn ratio: 0ω |
| log_omega(3 + 4i) | log_ω(3 + 4i) | as written: log_ω(3 + 4i); scale: 0/1; turn: 0/0 | scale ratio: 0; turn ratio: 0ω |
| e = -1; log(i) | log(i) | as written: log(i); scale: 0/0; turn: 0.25/0.5 | scale ratio: 0ω; turn ratio: 1/2 |
| e = i; log(-1) | log(-1) | as written: log(-1); scale: 0/0; turn: 0.5/0.25 | scale ratio: 0ω; turn ratio: 2 |
| e = 0; log(7) | log(7) | as written: log(7); E: -0·ln\|7\| | — |

## integer

`+` is the logarithm of the product, each coordinate a fraction `+`, never reduced. Two scales over `0` add to `0 : 0`,
as two infinite scales do (`pairPlus_infinite`). A number or a ratio pair multiplies each coordinate by the pair's `×`.

| input | answer | forms | projections | approximations |
|---|---|---|---|---|
| log_2(8) + log_2(4) | log_2(8) + log_2(4) | as written: log_2(8) + log_2(4); scale: (ln\|16\|ln\|4\| + ln\|4\|ln\|64\|)/(ln\|4\|ln\|4\|); turn: 0/0 | scale ratio: 5; turn ratio: 0ω | scale: 5 |
| log_2(8) - log_2(4) | log_2(8) - log_2(4) | as written: log_2(8) - log_2(4); scale: (-ln\|16\|ln\|4\| + ln\|4\|ln\|64\|)/(ln\|4\|ln\|4\|); turn: 0/0 | scale ratio: 1; turn ratio: 0ω | scale: 1 |
| log(i) + log(i) | log(i) + log(i) | as written: log(i) + log(i); scale: 0/0; turn: 0.5/1 | scale ratio: 0ω; turn ratio: 1/2 | turn: 0.5 |
| log(-1) + log(-1) | log(-1) + log(-1) | as written: log(-1) + log(-1); carry: 1; scale: 0/0; turn: 1/1 | scale ratio: 0ω; turn ratio: 1 | turn: 1 |
| log(2) + log(3) | log(2) + log(3) | as written: log(2) + log(3); scale: 0/0; turn: 0/1 | scale ratio: 0ω; turn ratio: 0 | turn: 0 |
| log(0) + log(ω) | log(0) + log(ω) | as written: log(0) + log(ω); scale: 0/0; turn: 0/1 | scale ratio: 0ω; turn ratio: 0 | turn: 0 |
| -log_2(8) | -log_2(8) | as written: -log_2(8); scale: -ln\|64\|/ln\|4\|; turn: 0/0 | scale ratio: -3; turn ratio: 0ω | scale: -3 |
| 3log_2(4) | 3log_2(4) | as written: 3log_2(4); scale: 3ln\|16\|/ln\|4\|; turn: 0/0 | scale ratio: 6; turn ratio: 0ω | scale: 6 |
| log_2(8)/2 | log_2(8)/2 | as written: log_2(8)/2; scale: ln\|64\|/(2ln\|4\|); turn: 0/0 | scale ratio: 3/2; turn ratio: 0ω | scale: 1.5 |
| (1/2)log(i) | (1/2)log(i) | as written: (1/2)log(i); scale: 0/0; turn: 0.25/2 | scale ratio: 0ω; turn ratio: 1/8 | turn: 0.125 |

## integer

What is not in the engine yet, or not a logarithm.

| input | answer |
|---|---|
| log(2)log(3) | log(2)log(3) |
| log_2(4)log_2(4) | log_2(4)log_2(4) |
| log(2) + 1 | log(2) + 1 |
| 1/log(2) | 1/log(2) |
| log(2)^2 | log(2)^2 |
| cos(log(2)) | cos(log(2)) |
| log(log(2)) | log(log(2)) |
| log(1, 2, 3) | refused: log takes one argument, or a base and an argument |
| ln(2, 8) | refused: ln takes one argument |
| log_2(8, 3) | refused: log_b takes one argument |
| e = e; log(2) | log(2) |
| log = 3 | refused: built in |

## integer

`log(b, z)` is `log_b(z)` written another way, the base first: the same operation, kept as it was written. `ln` takes
no base.

| input | answer | forms | projections | steps |
|---|---|---|---|---|
| log(2, 8) | log(2, 8) | as written: log(2, 8); scale: ln\|64\|/ln\|4\|; turn: 0/0 | scale ratio: 3; turn ratio: 0ω | — |
| log(4, 8) | log(4, 8) | as written: log(4, 8); scale: ln\|64\|/ln\|16\|; turn: 0/0 | scale ratio: 3/2; turn ratio: 0ω | — |
| log(1 + 1, 8) | log(2, 8) | | scale ratio: 3; turn ratio: 0ω | add: log(1 + 1, 8) → log(2, 8) |
| log(i, -1) | log(i, -1) | | scale ratio: 0ω; turn ratio: 2 | |
| log(1, 2) | log(1, 2) | | | |
| log(2, 8) + log_2(4) | log(2, 8) + log_2(4) | | scale ratio: 5; turn ratio: 0ω | |
| log(2, -1) + log_2(-1) | log(2, -1) + log_2(-1) | as written: log(2, -1) + log_2(-1); carry: 1; scale: 0/(ln\|4\|ln\|4\|); turn: 0/0 | | |
| log(0, 4) | log(0, 4) | | | |

## integer

A free variable leaves the logarithm as written, with no value.

| input | answer | forms | rung |
|---|---|---|---|
| log_2(x) | log_2(x) | as written: log_2(x) | exact |

## decimal

Over Decimal the number in `ln|N|` is a decimal, and the coprime basis takes its numerator and denominator.

| input | answer | forms | projections | approximations |
|---|---|---|---|---|
| log_10(0.001) | log_10(0.001) | as written: log_10(0.001); scale: ln\|0.000001\|/ln\|100\|; turn: 0/0 | scale ratio: -3; turn ratio: 0ω | scale: -3 |
| log_2.5(6.25) | log_2.5(6.25) | as written: log_2.5(6.25); scale: ln\|39.0625\|/ln\|6.25\|; turn: 0/0 | scale ratio: 2; turn ratio: 0ω | scale: 2 |
| log(0.5) | log(0.5) | as written: log(0.5); scale: ln\|0.25\|/0; turn: 0/1 | scale ratio: ω; turn ratio: 0 | turn: 0 |

## ieee64

Over IEEE the base is the classical `e`, scale unit `2 : 1` (`ln e² = 2`) and turn unit `1 : 2π`, so the turn is in
radians. Its `π` is kept as written, as `pi` is. Every answer over IEEE is up to error.

| input | answer | forms | projections | approximations |
|---|---|---|---|---|
| log(2) | log(2) | as written: log(2); scale: ln\|4\|/2; turn: 0/1 | turn ratio: 0 | scale: 0.6931471805599453; turn: 0 |
| log(-1) | log(-1) | as written: log(-1); scale: 0/2; turn: π/1 | scale ratio: 0 | scale: 0; turn: 3.141592653589793 |
| log(i) | log(i) | as written: log(i); scale: 0/2; turn: 0.5π/1 | scale ratio: 0 | scale: 0; turn: 1.570796326794897 |
| log(3 + 4i) | log(3 + 4i) | as written: log(3 + 4i); scale: ln\|25\|/2; turn: 2turn(3 + 4i)π/1 | — | scale: 1.6094379124341; turn: 0.9272952180016121 |
| log_2(8) | log_2(8) | as written: log_2(8); scale: ln\|64\|/ln\|4\|; turn: 0/0 | scale ratio: 3; turn ratio: 0ω | scale: 3 |
| e = 1; log(i) | log(i) | as written: log(i); scale: 0/0; turn: 0.25/1 | scale ratio: 0ω; turn ratio: 1/4 | turn: 0.25 |
