# Stage 17: a quotient with its residual kept

cott-lean's `T/Split.lean`, with `T/Remainder.lean` under it. A quotient forgets something, and written down beside
the quotient's value, what it forgets is the residual. Every pair but `0ω` is its ray scaled by its size,
`p/q = ((p₀, q₀), k)` with `k = gcd(p, q) > 0` (`scale_size_ray`): `2/4` is the ray `1/2` and the size `2`. The ratio
forgets the sign as well, so stage 15's coefficient, `k` with the sign the ratio's own pair leaves, is the size with
that sign. Each operation below keeps beside its answer what it forgot, where it is the whole line.

**`%` and `⌊a/b⌋`.** `a % b` reads the pair `(a, b)` itself, not its ratio: `a % b = a − b·⌊a/b⌋`, floored, with
`b`'s sign (`OrderPair.mod`). It is written as `×` and `/` are, at their precedence and from the left, so
`1 + 14 % 6·2` is `1 + (14 % 6)·2`. It carries the size, `14 % 6` is `2·(7 % 3)` (`mod_split`), and `floor` ignores it
(`floorQuot_split`). Each is the other's residual, `a = b·⌊a/b⌋ + a % b` (`a_eq_floorQuot_mod`): `floor` keeps the
remainder beside it, `%` the floor. The call `mod(a, b)` is the same operation spelled another way, and `mod(a/b)` reads
the pair `a/b`; a number `n` is `n/1`. A pair operand, as `7/2 % 3`, has no rule and is left as written. Where `b = 0`
there is no ratio and no remainder (`mod_eq_none_iff`), and both are left as written.

**Euclid's walk.** `gcd(a, b)` walks `(a, b) ↦ (b, a % b)`, each step written, to `(±k, 0)` on `ω`'s axis, and the
answer is `k`, the size (`euclid`, `euclid_size`). The pair it ends at is kept beside it. `gcd(a/b)` walks the pair as
written. Only whole numbers walk.

**`log_b`.** The size moves the scale, added: `ln N(p, q) = ln N(p₀, q₀) + ln k²` (`logScale_split`), and the turn is
the ray's (`turn_split`). Beside `log_b(z)` for a whole point with a size above `1` and a ray that is not a unit: the
size and the scale split, and the ray's turn where the turn is written out.

**The carry.** The turn is kept in `(−1/2, 1/2]`, so `⊗` adds turns only up to a whole turn. Beside `log(x) + log(y)`
for two whole points in one base, the carry: `turn(x·y) = turn x + turn y − carry` (`turn_otimes_carry`), read in
integers off three half-planes (`T.carry`). `−1 ⊗ −1` carries `1`, `−i ⊗ −i` carries `−1`, `i ⊗ i` carries `0`
(`carry_examples`). It is shown where it is not `0`.

## integer

`%` and `⌊a/b⌋`.

| input | answer | forms | steps |
|---|---|---|---|
| floor(7/3) | 2 | as written: 2; remainder: 1 | floor: floor(7/3) → 2 |
| floor(14/6) | 2 | as written: 2; remainder: 2 | floor: floor(14/6) → 2 |
| floor(-7/3) | -3 | as written: -3; remainder: 2 | floor: floor(-7/3) → -3 |
| floor(5) | 5 | as written: 5; remainder: 0 | floor: floor(5) → 5 |
| 7 % 3 | 1 | as written: 1; floor: 2 | remainder: 7 % 3 → 1 |
| 14 % 6 | 2 | as written: 2; floor: 2 | remainder: 14 % 6 → 2 |
| mod(14/6) | 2 | as written: 2; floor: 2 | mod: mod(14/6) → 2 |
| -7 % 3 | 2 | as written: 2; floor: -3 | remainder: -7 % 3 → 2 |
| 7 % -3 | -2 | as written: -2; floor: -3 | remainder: 7 % (-3) → -2 |
| 2 % 1 | 0 | as written: 0; floor: 2 | |
| 4 % 2 | 0 | as written: 0; floor: 2 | |
| floor(3/0) | floor(3/0) | as written: floor(3/0) | — |
| 3 % 0 | 3 % 0 | as written: 3 % 0 | — |
| floor(0/0) | floor(0/0) | | |
| floor(7/3) + 1 | 3 | as written: 3 | floor: floor(7/3) + 1 → 2 + 1; add: 2 + 1 → 3 |
| (1 + 6) % 3 | 1 | as written: 1; floor: 2 | add: (1 + 6) % 3 → 7 % 3; remainder: 7 % 3 → 1 |
| mod(7) | 0 | as written: 0; floor: 7 | |
| mod(7, 3) | 1 | as written: 1; floor: 2 | mod: mod(7, 3) → 1 |
| 1 + 14 % 6·2 | 5 | | remainder: 1 + 14 % 6·2 → 1 + 2·2; multiply: 1 + 2·2 → 1 + 4; add: 1 + 4 → 5 |
| 14 % 6 % 4 | 2 | | |
| 7/2 % 3 | 7/2 % 3 | | |
| x % 2 | x % 2 | | |
| mod(1, 2, 3) | refused: mod takes a pair or two numbers, mod(a/b) or mod(a, b) | | |
| floor(1, 2) | refused: floor takes one argument | | |

## integer

Euclid's walk.

| input | answer | forms | steps |
|---|---|---|---|
| gcd(2, 4) | 2 | as written: 2; walk ends: 2/0 | walk: gcd(2, 4) → gcd(4, 2); walk: gcd(4, 2) → gcd(2, 0); gcd: gcd(2, 0) → 2 |
| gcd(1, 2) | 1 | as written: 1; walk ends: 1/0 | walk: gcd(1, 2) → gcd(2, 1); walk: gcd(2, 1) → gcd(1, 0); gcd: gcd(1, 0) → 1 |
| gcd(4, -6) | 2 | as written: 2; walk ends: -2/0 | walk: gcd(4, -6) → gcd(-6, -2); walk: gcd(-6, -2) → gcd(-2, 0); gcd: gcd(-2, 0) → 2 |
| gcd(14/6) | 2 | as written: 2; walk ends: 2/0 | walk: gcd(14/6) → gcd(6/2); walk: gcd(6/2) → gcd(2/0); gcd: gcd(2/0) → 2 |
| gcd(3/0) | 3 | as written: 3; walk ends: 3/0 | gcd: gcd(3/0) → 3 |
| gcd(0, 0) | 0 | as written: 0; walk ends: 0/0 | gcd: gcd(0, 0) → 0 |
| gcd(_0) | 1 | as written: 1; walk ends: -1/0 | |

## integer

`log_b` and the size.

| input | answer | forms |
|---|---|---|
| log(6 + 2i) | log(6 + 2i) | as written: log(6 + 2i); size: 2; scale split: ln\|10\| + ln\|4\|; ray turn: turn(3 + i); scale: ln\|40\|/0; turn: turn(6 + 2i)/1 |
| log_4(6 + 2i) | log_4(6 + 2i) | as written: log_4(6 + 2i); size: 2; scale split: ln\|10\| + ln\|4\|; ray turn: turn(3 + i); scale: ln\|40\|/ln\|16\|; turn: turn(6 + 2i)/0 |
| log(4 + 4i) | log(4 + 4i) | as written: log(4 + 4i); size: 4; scale split: ln\|2\| + ln\|16\|; scale: ln\|32\|/0; turn: 0.125/1 |
| log(3 + i) | log(3 + i) | as written: log(3 + i); scale: ln\|10\|/0; turn: turn(3 + i)/1 |
| log(8) | log(8) | as written: log(8); scale: ln\|64\|/0; turn: 0/1 |
| log(6 + 2i) + 1 | log(6 + 2i) + 1 | |

## integer

The carry.

| input | answer | forms |
|---|---|---|
| log(-1) + log(-1) | log(-1) + log(-1) | as written: log(-1) + log(-1); carry: 1; scale: 0/0; turn: 1/1 |
| log(-i) + log(-i) | log(-i) + log(-i) | as written: log(-i) + log(-i); carry: -1; scale: 0/0; turn: -0.5/1 |
| log(i) + log(i) | log(i) + log(i) | as written: log(i) + log(i); scale: 0/0; turn: 0.5/1 |
| log(3 + 4i) + log(-1 + i) | log(3 + 4i) + log(-1 + i) | as written: log(3 + 4i) + log(-1 + i); carry: 1; scale: 0/0; turn: (turn(3 + 4i) + 0.375)/1 |
| log(-1) + ln(-1) | log(-1) + ln(-1) | as written: log(-1) + ln(-1); carry: 1; scale: 0/0; turn: 1/1 |
| log_2(-1) + log_2(-1) | log_2(-1) + log_2(-1) | as written: log_2(-1) + log_2(-1); carry: 1; scale: 0/(ln\|4\|ln\|4\|); turn: 0/0 |
| log_2(-1) + log_3(-1) | log_2(-1) + log_3(-1) | as written: log_2(-1) + log_3(-1); scale: 0/(ln\|4\|ln\|9\|); turn: 0/0 |

## decimal

| input | answer | forms |
|---|---|---|
| floor(-2.5) | -3 | as written: -3; remainder: 0.5 |
| 2.5 % 1 | 0.5 | as written: 0.5; floor: 2 |
| 5.0 % 2.0 | 1.0 | as written: 1.0; floor: 2 |
| gcd(2.5, 5) | gcd(2.5, 5) | |
| gcd(4.0, 6) | 2 | as written: 2; walk ends: 2/0 |

## ieee64

| input | answer | forms |
|---|---|---|
| floor(7/2) | 3 | as written: 3; remainder: 1 |
| -7 % 2 | 1 | as written: 1; floor: -4 |
