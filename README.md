# cott-engine

[![Build and check citations](https://github.com/sibarum/cott-engine/actions/workflows/build.yml/badge.svg)](https://github.com/sibarum/cott-engine/actions/workflows/build.yml)

The traction calculator: an ordinary-looking calculator that divides by zero and gives indeterminate
forms a value, without error or contradiction. Under it is traction, the number model formalized and
proven in [cott-lean](https://github.com/sibarum/cott-lean).

## Status: being rebuilt

0.2.0 is a rebuild, planned in [docs/overhaul.md](docs/overhaul.md). Input is ordinary maths notation, and every answer
is an analysis: the exact value, other exact forms, projections, decimal approximations, the steps taken, and, for a
function of one variable, its graph's features. Operations are added one at a time, each fully tested before the next.

What is here now:

- `sibarum.cott.notation`: the parser and the expression tree. It reads `2x^2+4x+2`, `ω(2x)`, `f(x) = x²` and
  `x^2 + y^2 == 1`.
- `sibarum.cott.number`: the number types the values are built on, Integer, Decimal and IEEE 64-bit, each within a
  size limit.
- `sibarum.cott.session`: the modes a session offers a front end.
- `sibarum.cott.analysis`: `Rung`, how much of a value an answer keeps.

The engine evaluates nothing yet: stage 0 of the plan adds the session, the answer and the prompt.
`mvn -o test` builds it and runs the tests.

## History

The 0.1 engine, with its pair notation (`Q(1, 2)`, `C(p, q)`), is in this repository's history before the commit that
deleted it. The history before that, under an earlier and different theory, is kept at the tag
`archive/cott-pre-traction`.
