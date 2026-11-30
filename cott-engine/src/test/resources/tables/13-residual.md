# Stage 13: sums of zero orders, and the residual

A sum of zero orders keeps every order. Dropping one, as cott-lean's `Residual.add` does when it keeps only the lower
order (`add_of_lt`), is a quotient, and the engine keeps the sum unquotiented: `1 + 0^(1/2)` is a value with two terms,
written in the order they were written. A number or a ratio pair is a term at the order `0/1`.

Terms whose orders are the same pair add their coefficients, `0^(1/2) + 0^(1/2) = 2·0^(1/2)`, with fraction `+` on ratio
coefficients (`add_of_ne`). Two orders with one ratio but different pairs, `0^(1/2)` and `0^(2/4)`, stay apart. A
product distributes over the terms, as `·` does over `+` on values (`value_mul_add`), and so does a whole power; a sign
goes to each term. A quotient by a zero order is left as written.

**What a cancellation leaves.**

The **cancellation** setting says what an exact cancellation of two terms at one order leaves:

- `erase`, the default: `0`, as every stage before this one has it. `1 − 1` is `0`, and `0^(1/2) − 0^(1/2)` is
  `0·0^(1/2)`.
- `keep`: the residual, cott-lean's `T/Residual.lean`. `x − x = (1 − 1)·x = 0·x`, one order up with `x` kept
  (`add_neg_self`, `cancel_eq`): `1 − 1` is `0^(1/1)`, `2 − 2` is `2·0^(1/1)`, and the residual joins the sum at its
  own order, `(a, b) + (1, 1)`.

A cancellation is exact where `a·d + b·c = 0` and no coordinate of either side is `0` (`add_of_cancel`, `WF`), so
`0 − 0` is `0` and `ω − ω` is `0/0` in both. When two different pairs cancel, the residual keeps the first: `6/2 − 3`
and `3 − 6/2` leave `6/2·0^(1/1)` and `3·0^(1/1)`, one value written two ways (`value_cancel_either`).

So `+` counts exact cancellations and is neither associative nor commutative there: `(1 + 1) − 2` is `2·0^(1/1)` while
`1 + (1 − 2)` is `0^(1/1)`, and `−1 + 1` is `-0^(1/1)` (`add_not_assoc`, `add_not_comm`). The **standard part**, the
coefficient at the order `0` (`st`), does not see any of it: every residual reads `0`. It is shown for a sum whose
orders are all whole and not negative.

## integer

Sums, under `erase`.

| input | answer | projections | steps |
|---|---|---|---|
| 1 + 0^(1/2) | 1 + 0^(1/2) | — | — |
| 0^(1/2) + 1 | 0^(1/2) + 1 | — | — |
| 0^(1/2) + 0^(1/2) | 2·0^(1/2) | ratio: 2·0^(1/2); direction: 2·0^(1/2); log scale: ln\|4\|; log turn: 0; polar scale: -1/0; polar turn: 0 | add: 0^(1/2) + 0^(1/2) → 2·0^(1/2) |
| 0^(1/2) + 0^(2/4) | 0^(1/2) + 0^(2/4) | — | — |
| 0^(1/2) - 0^(1/2) | 0·0^(1/2) | | subtract: 0^(1/2) - 0^(1/2) → 0·0^(1/2) |
| 1 + 0^(1/2) - 1 | 0 + 0^(1/2) | — | subtract: 1 + 0^(1/2) - 1 → 0 + 0^(1/2) |
| 1 + 0^(1/1) | 1 + 0^(1/1) | standard part: 1; under ⊗: 1/1; under ⊚: 1/1; under +: 1/1; under *: 1/2 | — |
| 0^(1/1) + 0^(-1/1) | 0^(1/1) + 0^(-1/1) | under ⊗: 0/0; under ⊚: 2/0 | — |
| -(1 + 0^(1/2)) | -1 - 0^(1/2) | — | negate: -(1 + 0^(1/2)) → -1 - 0^(1/2) |
| 2(1 + 0^(1/2)) | 2 + 2·0^(1/2) | — | multiply: 2(1 + 0^(1/2)) → 2 + 2·0^(1/2) |
| (1 + 0^(1/1))^2 | 1 + 2·0^(1/1) + 0^(2/1) | standard part: 1; under ⊗: 2/0; under ⊚: 2/2; under +: 2/1; under *: 1/4 | power: (1 + 0^(1/1))^2 → 1 + 2·0^(1/1) + 0^(2/1) |
| (1 + 0^(1/2))/2 | (1 + 0^(1/2))/2 | — | — |
| 1 - 1 | 0 | | subtract: 1 - 1 → 0 |

## keep

The residual.

| input | answer | projections | steps |
|---|---|---|---|
| 1 - 1 | 0^(1/1) | ratio: 0^1; direction: 0^1; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0; under ⊗: 1/0; under ⊚: 1/0; under +: 1/0; under *: 0/1 | subtract: 1 - 1 → 0^(1/1) |
| 2 - 2 | 2·0^(1/1) | ratio: 2·0^1; direction: 2·0^1; log scale: ln\|4\|; log turn: 0; polar scale: -1/0; polar turn: 0; under ⊗: 2/0; under ⊚: 2/0; under +: 2/0; under *: 0/2 | subtract: 2 - 2 → 2·0^(1/1) |
| 1/2 - 2/4 | 1/2·0^(1/1) | | subtract: 1/2 - 2/4 → 1/2·0^(1/1) |
| 6/2 - 3 | 6/2·0^(1/1) | | subtract: 6/2 - 3 → 6/2·0^(1/1) |
| 3 - 6/2 | 3·0^(1/1) | | subtract: 3 - 6/2 → 3·0^(1/1) |
| -1 + 1 | -0^(1/1) | | add: -1 + 1 → -0^(1/1) |
| (1 + 1) - 2 | 2·0^(1/1) | | add: 1 + 1 - 2 → 2 - 2; subtract: 2 - 2 → 2·0^(1/1) |
| 1 + (1 - 2) | 0^(1/1) | | subtract: 1 + (1 - 2) → 1 + -1; add: 1 + -1 → 0^(1/1) |
| 1 - 1 + 1 | 0^(1/1) + 1 | standard part: 1; under ⊗: 1/1; under ⊚: 1/1; under +: 1/1; under *: 1/2 | subtract: 1 - 1 + 1 → 0^(1/1) + 1 |
| 1 + 2 | 3 | | add: 1 + 2 → 3 |
| 0 - 0 | 0 | | subtract: 0 - 0 → 0 |
| ω - ω | 0/0 | | subtract: ω - ω → 0/0 |
| (1 + i) - (1 + i) | (1 + i)·0^(1/1) | | subtract: 1 + i - (1 + i) → (1 + i)·0^(1/1) |

## keep

A residual is a term like any other: it meets the others at its own order.

| input | answer | projections | steps |
|---|---|---|---|
| (1 - 1) - (1 - 1) | 0^(2/1) | ratio: 0^2; direction: 0^2; log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0; under ⊗: 0/(-1); under ⊚: 0/1; under +: 0/0; under *: 0/1 | subtract: 1 - 1 - (1 - 1) → 0^(1/1) - (1 - 1); subtract: 0^(1/1) - (1 - 1) → 0^(1/1) - 0^(1/1); subtract: 0^(1/1) - 0^(1/1) → 0^(2/1) |
| 1 + 0^(1/1) - 0^(1/1) | 1 + 0^(2/1) | standard part: 1; under ⊗: 0/0; under ⊚: 0/2; under +: 0/1; under *: 1/2 | subtract: 1 + 0^(1/1) - 0^(1/1) → 1 + 0^(2/1) |
| 3 - 3 + 0^(1/1) | 4·0^(1/1) | | subtract: 3 - 3 + 0^(1/1) → 3·0^(1/1) + 0^(1/1); add: 3·0^(1/1) + 0^(1/1) → 4·0^(1/1) |
| 0^(1/2) - 0^(1/2) | 0^(3/2) | ratio: 0^(3/2); direction: 0^(3/2); log scale: 0; log turn: 0; polar scale: -1/0; polar turn: 0 | subtract: 0^(1/2) - 0^(1/2) → 0^(3/2) |
| (1 - 1)(2 - 2) | 2·0^(2/1) | | |
| (1 - 1)/(2 - 2) | 0^(1/1)/(2·0^(1/1)) | — | |

## decimal keep

| input | answer | steps |
|---|---|---|
| 0.5 - 0.5 | 0.5·0^(1/1) | subtract: 0.5 - 0.5 → 0.5·0^(1/1) |
| 0.5 - 1/2 | 0.5·0^(1/1) | subtract: 0.5 - 1/2 → 0.5·0^(1/1) |
| 0.5 - 0.25 | 0.25 | subtract: 0.5 - 0.25 → 0.25 |

## ieee64 keep

| input | answer | steps |
|---|---|---|
| 0.5 - 0.5 | 0.5·0^(1/1) | subtract: 0.5 - 0.5 → 0.5·0^(1/1) |
