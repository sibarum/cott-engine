package sibarum.cott.value;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * A real number in a logarithm's coordinates, kept as written: a polynomial with rational coefficients in the
 * {@link Atom atoms}, {@code ln N}, a point's turn, and {@code π}. Nothing in it is worked out to digits.
 */
public record LogTerm(Map<Monomial, Rational> terms) {

    /** What a coordinate holds that is not a rational: each a real number, never written out in digits. */
    public sealed interface Atom {
        /** How it sorts and prints in plain text. */
        String key();

        /** {@code ln N}, the natural logarithm of a positive {@code N}. Its base cancels in any ratio of two scales. */
        record Ln(BigDecimal n) implements Atom {
            public Ln {
                if (n.signum() <= 0) throw new IllegalArgumentException("ln of " + n);
                n = n.stripTrailingZeros();
            }

            @Override
            public String key() {
                return "ln|" + n.toPlainString() + "|";
            }
        }

        /** The turn of the point {@code q + p·i}, off the eighths, where it is irrational. */
        record Turn(BigDecimal p, BigDecimal q) implements Atom {
            public Turn {
                p = p.signum() == 0 ? BigDecimal.ZERO : p.stripTrailingZeros();
                q = q.signum() == 0 ? BigDecimal.ZERO : q.stripTrailingZeros();
            }

            @Override
            public String key() {
                return "turn(" + q.toPlainString() + "," + p.toPlainString() + ")";
            }
        }

        /** {@code π}, only in the turn unit of the classical {@code e}, which counts in radians. */
        record Pi() implements Atom {
            @Override
            public String key() {
                return "π";
            }
        }
    }

    /** A product of atoms, sorted, with repeats: {@code ln|4|·ln|4|}. The empty product is the constant term. */
    public record Monomial(List<Atom> atoms) implements Comparable<Monomial> {
        public static final Monomial ONE = new Monomial(List.of());

        public Monomial {
            List<Atom> sorted = new ArrayList<>(atoms);
            sorted.sort(Comparator.comparing(Atom::key));
            atoms = List.copyOf(sorted);
        }

        Monomial times(Monomial o) {
            List<Atom> out = new ArrayList<>(atoms);
            out.addAll(o.atoms);
            return new Monomial(out);
        }

        @Override
        public int compareTo(Monomial o) {
            if (atoms.size() != o.atoms.size()) return Integer.compare(o.atoms.size(), atoms.size());
            for (int k = 0; k < atoms.size(); k++) {
                int c = atoms.get(k).key().compareTo(o.atoms.get(k).key());
                if (c != 0) return c;
            }
            return 0;
        }
    }

    public LogTerm {
        TreeMap<Monomial, Rational> out = new TreeMap<>();
        terms.forEach((m, c) -> {
            if (c.signum() != 0) out.put(m, c);
        });
        terms = Collections.unmodifiableMap(out);
    }

    public static final LogTerm ZERO = new LogTerm(Map.of());

    public static LogTerm constant(Rational c) {
        return new LogTerm(Map.of(Monomial.ONE, c));
    }

    public static LogTerm constant(long n) {
        return constant(Rational.of(n, 1));
    }

    public static LogTerm atom(Atom a) {
        return new LogTerm(Map.of(new Monomial(List.of(a)), Rational.ONE));
    }

    public boolean isZero() {
        return terms.isEmpty();
    }

    public LogTerm plus(LogTerm o) {
        TreeMap<Monomial, Rational> out = new TreeMap<>(terms);
        o.terms.forEach((m, c) -> out.merge(m, c, Rational::add));
        return new LogTerm(out);
    }

    public LogTerm times(LogTerm o) {
        TreeMap<Monomial, Rational> out = new TreeMap<>();
        terms.forEach((m, c) -> o.terms.forEach((n, d) -> out.merge(m.times(n), c.mul(d), Rational::add)));
        return new LogTerm(out);
    }

    public LogTerm times(Rational k) {
        TreeMap<Monomial, Rational> out = new TreeMap<>();
        terms.forEach((m, c) -> out.put(m, c.mul(k)));
        return new LogTerm(out);
    }

    public LogTerm neg() {
        return times(Rational.ONE.neg());
    }

    /** The constant this is, when it has no atoms. */
    public java.util.Optional<Rational> constant() {
        if (terms.isEmpty()) return java.util.Optional.of(Rational.ZERO);
        if (terms.size() == 1 && terms.containsKey(Monomial.ONE)) return java.util.Optional.of(terms.get(Monomial.ONE));
        return java.util.Optional.empty();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof LogTerm t && terms.equals(t.terms);
    }

    @Override
    public int hashCode() {
        return Objects.hash(terms);
    }
}
