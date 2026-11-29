package sibarum.cott.analysis;

import sibarum.cott.notation.Expr;
import sibarum.cott.notation.Printer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The features of the graph of an answer with one free variable, a polynomial or a quotient of polynomials: where it
 * crosses the axes, where it turns, the lines it approaches, and where its value is a pair over {@code 0}.
 *
 * @param variable       the free variable, along the horizontal axis
 * @param zeroEverywhere whether it is {@code 0} for every value of the variable, so crosses the axis everywhere
 * @param xIntercepts    where it is {@code 0}, in order along the axis; none listed when {@code zeroEverywhere}
 * @param yIntercept     its value where the variable is {@code 0}
 * @param extrema        where it turns, in order along the axis
 * @param asymptotes     the right side of each line {@code y = …} it approaches far out
 * @param blowUps        where its bottom is {@code 0} and its top is not: a value {@code p/0}
 * @param holes          where its top and bottom are both {@code 0}: a value {@code 0/0}
 */
public record Graph(String variable, boolean zeroEverywhere, List<Coordinate> xIntercepts, Optional<Coordinate> yIntercept,
                    List<Extremum> extrema, List<Expr> asymptotes, List<Coordinate> blowUps, List<Hole> holes) {

    /** A {@code 0/0} point, and the value the curve passes through there. */
    public record Hole(Coordinate x, Coordinate passes) {}

    public Graph {
        xIntercepts = List.copyOf(xIntercepts);
        extrema = List.copyOf(extrema);
        asymptotes = List.copyOf(asymptotes);
        blowUps = List.copyOf(blowUps);
        holes = List.copyOf(holes);
    }

    /** A polynomial's graph: no asymptote, blow-up or hole. */
    public Graph(String variable, boolean zeroEverywhere, List<Coordinate> xIntercepts, Optional<Coordinate> yIntercept,
                 List<Extremum> extrema) {
        this(variable, zeroEverywhere, xIntercepts, yIntercept, extrema, List.of(), List.of(), List.of());
    }

    /**
     * Each feature as plain text, {@code name: text}: the intercepts and extrema always, {@code —} where there are
     * none, and asymptotes, blow-ups and holes only where there are some.
     */
    public List<String> features() {
        String x = zeroEverywhere ? "every " + variable
                : xIntercepts.isEmpty() ? "—" : xIntercepts.stream().map(Coordinate::text).collect(Collectors.joining(", "));
        String turns = extrema.isEmpty() ? "—" : extrema.stream()
                .map(e -> e.kind().label() + " (" + e.x().text() + ", " + e.y().text() + ")").collect(Collectors.joining(", "));
        List<String> out = new ArrayList<>(List.of("x-intercepts: " + x,
                "y-intercept: " + yIntercept.map(Coordinate::text).orElse("—"), "extrema: " + turns));
        if (!asymptotes.isEmpty())
            out.add("asymptotes: " + asymptotes.stream().map(a -> "y = " + Printer.print(a)).collect(Collectors.joining(", ")));
        if (!blowUps.isEmpty())
            out.add("blow-ups: " + blowUps.stream().map(Coordinate::text).collect(Collectors.joining(", ")));
        if (!holes.isEmpty())
            out.add("holes: " + holes.stream().map(h -> "(" + h.x().text() + ", " + h.passes().text() + ")")
                    .collect(Collectors.joining(", ")));
        return out;
    }
}
