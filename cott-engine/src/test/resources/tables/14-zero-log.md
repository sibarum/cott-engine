# Stage 14: the logarithm in base 0, E

`log_0(z)` is cott-lean's `E = log₀ Z` (`CottLean/T/ZeroAlgebra.lean`). With `ln 0 = −ω`, zero's scale unit, and
`0·ω = 1`, the logarithm in base `0` of a coefficient is `log₀ c = −0·ln c`, so for a zero order `c·0^q`:

```
E(c, q) = q + log₀ c = q − 0·ln c
```

The answer is kept as written, as stage 11's logarithms are, and `E` is its form: the order as the pair it is, never
read through its ratio, and `ln c` kept as written, `ln|c|`. `log_0(0^(1/2))` is `1/2`, `log_0(5)` is `−0·ln|5|`, and
`log_0(0)` is `1` (`logZero_zero`): a coefficient `0` moves into the order, `E(0, q) = q + 1` (`E_zero`). `log(z)` with
`e = 0` is `log_0(z)`. This replaces stage 11's base-`0` L pair, `0 : −1` for every `z`, which multiplies the `ln` away.

`E` has `Z`'s operations turned into its own:

```
E(a, m) + E(b, n) = E(ab, m + n)        E_add: Z's product is E's +
E(0, m) + E(b, n) = E(b, m + n + 1)     E_add_zero: the other coefficient is kept
k·E(p, q)         = E(p^k, k·q)          E_nsmul, a whole k ≥ 0: Z's power
E(p, q) + r       = E(p, q + r)          E_add_C: Z times 0^r
E(q, 0) / E(p, 0) = log_p(q)             E_eq_B_mul: the 0 of the ratio cancels, B(p, q)
```

`E` is held on coefficients that are positive or `0` (`E_injective`). cott-lean's `ln` reads a negative coefficient by
its magnitude, which would lose the sign, so a negative or complex coefficient is left as written. So is `E − E`
(`Z` has no reciprocal), `E·E` (a product of two `E`s multiplies logarithms, which is not `E`'s operation), a sign, a sum
of zero orders, and `E` over anything but another `E` at the order `0`.

## integer

| input | answer | forms |
|---|---|---|
| log_0(5) | log_0(5) | as written: log_0(5); E: -0·ln\|5\| |
| log_0(0) | log_0(0) | as written: log_0(0); E: 1 |
| log_0(1) | log_0(1) | as written: log_0(1); E: 0 |
| log_0(0^(1/2)) | log_0(0^(1/2)) | as written: log_0(0^(1/2)); E: 1/2 |
| log_0(0^(2/4)) | log_0(0^(2/4)) | as written: log_0(0^(2/4)); E: 2/4 |
| log_0(3·0^(1/2)) | log_0(3·0^(1/2)) | as written: log_0(3·0^(1/2)); E: 1/2 - 0·ln\|3\| |
| log_0(0·0^(1/2)) | log_0(0·0^(1/2)) | as written: log_0(0·0^(1/2)); E: 3/2 |
| log_0(1/2) | log_0(1/2) | as written: log_0(1/2); E: 0·ln\|2\| |
| log_0(2/3) | log_0(2/3) | as written: log_0(2/3); E: -0·(ln\|2\| - ln\|3\|) |
| log_0(0^ω) | log_0(0^(1/0)) | as written: log_0(0^(1/0)); E: 1/0 |
| e = 0; log(7) | log(7) | as written: log(7); E: -0·ln\|7\| |
| e = 0; ln(0^(1/2)) | ln(0^(1/2)) | as written: ln(0^(1/2)); E: 1/2 |

## integer

`E`'s own arithmetic.

| input | answer | forms | projections |
|---|---|---|---|
| log_0(2) + log_0(3) | log_0(2) + log_0(3) | as written: log_0(2) + log_0(3); E: -0·ln\|6\| | — |
| log_0(0^(1/2)) + log_0(0^(1/2)) | log_0(0^(1/2)) + log_0(0^(1/2)) | as written: log_0(0^(1/2)) + log_0(0^(1/2)); E: 4/4 | — |
| log_0(0) + log_0(5) | log_0(0) + log_0(5) | as written: log_0(0) + log_0(5); E: 1 - 0·ln\|5\| | — |
| 3log_0(2) | 3log_0(2) | as written: 3log_0(2); E: -0·ln\|8\| | — |
| log_0(2)·3 | log_0(2)·3 | as written: log_0(2)·3; E: -0·ln\|8\| | — |
| log_0(2) + 1/2 | log_0(2) + 1/2 | as written: log_0(2) + 1/2; E: 1/2 - 0·ln\|2\| | — |
| 1 + log_0(2) | 1 + log_0(2) | as written: 1 + log_0(2); E: 1 - 0·ln\|2\| | — |
| log_0(2) - 1 | log_0(2) - 1 | as written: log_0(2) - 1; E: -1 - 0·ln\|2\| | — |
| log_0(8)/log_0(4) | log_0(8)/log_0(4) | as written: log_0(8)/log_0(4); scale: ln\|64\|/ln\|16\|; turn: 0/0 | scale ratio: 3/2; turn ratio: 0ω; direction: turn(ln\|64\| + ln\|16\|·i) + 1/2 |

## integer

What has no rule is left as written.

| input | answer | forms |
|---|---|---|
| log_0(-1) | log_0(-1) | as written: log_0(-1) |
| log_0(i) | log_0(i) | as written: log_0(i) |
| log_0(2) - log_0(2) | log_0(2) - log_0(2) | as written: log_0(2) - log_0(2) |
| 1 - log_0(2) | 1 - log_0(2) | as written: 1 - log_0(2) |
| log_0(2)log_0(3) | log_0(2)log_0(3) | as written: log_0(2)log_0(3) |
| -log_0(2) | -log_0(2) | as written: -log_0(2) |
| log_0(2)/2 | log_0(2)/2 | as written: log_0(2)/2 |
| log_0(0^(1/2))/log_0(4) | log_0(0^(1/2))/log_0(4) | as written: log_0(0^(1/2))/log_0(4) |
| log_0(1 + 0^(1/2)) | log_0(1 + 0^(1/2)) | as written: log_0(1 + 0^(1/2)) |

## decimal

| input | answer | forms |
|---|---|---|
| log_0(0.5) | log_0(0.5) | as written: log_0(0.5); E: -0·ln\|0.5\| |

## ieee64

| input | answer | forms |
|---|---|---|
| log_0(2) | log_0(2) | as written: log_0(2); E: -0·ln\|2\| |
