package sibarum.cott.analysis;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The features of the graph of an answer with one free variable, so far a polynomial: where it crosses the axes and
 * where it turns. Asymptotes, blow-ups and holes join it with rational functions (stage 7).
 *
 * @param variable       the free variable, along the horizontal axis
 * @param zeroEverywhere whether it is {@code 0} for every value of the variable, so crosses the axis everywhere
 * @param xIntercepts    where it is {@code 0}, in order along the axis; none listed when {@code zeroEverywhere}
 * @param yIntercept     its value where the variable is {@code 0}
 * @param extrema        where it turns, in order along the axis
 */
public record Graph(String variable, boolean zeroEverywhere, List<Coordinate> xIntercepts, Optional<Coordinate> yIntercept,
                    List<Extremum> extrema) {

    public Graph {
        xIntercepts = List.copyOf(xIntercepts);
        extrema = List.copyOf(extrema);
    }

    /** Each feature as plain text, {@code name: text}, {@code —} where there is none. */
    public List<String> features() {
        String x = zeroEverywhere ? "every " + variable
                : xIntercepts.isEmpty() ? "—" : xIntercepts.stream().map(Coordinate::text).collect(Collectors.joining(", "));
        String turns = extrema.isEmpty() ? "—" : extrema.stream()
                .map(e -> e.kind().label() + " (" + e.x().text() + ", " + e.y().text() + ")").collect(Collectors.joining(", "));
        return List.of("x-intercepts: " + x, "y-intercept: " + yIntercept.map(Coordinate::text).orElse("—"),
                "extrema: " + turns);
    }
}
