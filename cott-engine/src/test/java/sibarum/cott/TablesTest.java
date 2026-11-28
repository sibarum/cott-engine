package sibarum.cott;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import sibarum.cott.analysis.Analysis;
import sibarum.cott.analysis.Approximation;
import sibarum.cott.analysis.Form;
import sibarum.cott.analysis.Projection;
import sibarum.cott.analysis.Step;
import sibarum.cott.notation.Printer;
import sibarum.cott.session.Answer;
import sibarum.cott.session.Mode;
import sibarum.cott.session.Modeset;
import sibarum.cott.session.Session;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Runs every table in {@code src/test/resources/tables}: Markdown files, one per operation or stage, written to be read
 * and agreed with before the code they test is merged.
 *
 * <p>A {@code ## heading} names the modes the tables under it run in, by key ({@code ## decimal small}), or
 * {@code ## default}. Each table row is typed at a new session in those modes. The header row names the columns, and a
 * table has only the columns it checks:
 *
 * <ul>
 *   <li>{@code input}: the line typed, or several joined by {@code ; }, typed in order; the last one's answer is
 *       checked. Required.</li>
 *   <li>{@code answer}: the first form, as written in plain text; {@code defined: <definition>}, a definition as
 *       written; or {@code refused: <words>}, a refusal whose reason contains those words.</li>
 *   <li>{@code forms}, {@code projections}, {@code approximations}: every one, each as {@code name: text}, joined by
 *       {@code ; }. Approximations are written with their digits.</li>
 *   <li>{@code steps}: every step, each as {@code rule: before → after}, joined by {@code ; }.</li>
 *   <li>{@code rung}: the answer's rung, by its label.</li>
 *   <li>{@code graph}: the graph's features, joined by {@code ; }, as {@link sibarum.cott.analysis.Graph#features}
 *       writes them; {@code —} where there is no graph.</li>
 * </ul>
 *
 * <p>An empty cell is not checked; {@code —} says there are none. A {@code |} inside a cell is written {@code \|}.
 */
class TablesTest {

    private static final Map<String, Function<Analysis, String>> COLUMNS = Map.of(
            "forms", a -> joined(a.forms(), (Form f) -> f.name() + ": " + Printer.print(f.math())),
            "projections", a -> joined(a.projections(), (Projection p) -> p.name() + ": " + Printer.print(p.math())),
            "approximations", a -> joined(a.approximations(), (Approximation x) -> x.name() + ": " + x.digits()),
            "steps", a -> joined(a.steps(), (Step s) ->
                    s.rule() + ": " + Printer.print(s.before()) + " → " + Printer.print(s.after())),
            "rung", a -> a.rung().label(),
            "graph", a -> a.graph().map(g -> String.join("; ", g.features())).orElse("—"));

    @TestFactory
    Stream<DynamicNode> tables() throws IOException, URISyntaxException {
        Path dir = Path.of(Objects.requireNonNull(TablesTest.class.getResource("/tables")).toURI());
        try (Stream<Path> files = Files.list(dir)) {
            List<Path> sorted = files.filter(p -> p.toString().endsWith(".md")).sorted().toList();
            assertTrue(!sorted.isEmpty(), "no tables in " + dir);
            List<DynamicNode> out = new ArrayList<>();
            for (Path file : sorted) out.add(DynamicContainer.dynamicContainer(file.getFileName().toString(), rows(file)));
            return out.stream();
        }
    }

    private static Stream<DynamicNode> rows(Path file) throws IOException {
        List<DynamicNode> out = new ArrayList<>();
        List<Mode> modes = List.of();
        List<String> header = null;
        int number = 0;
        for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            number++;
            String line = raw.strip();
            if (line.startsWith("## ")) {
                modes = modes(line.substring(3).strip(), file, number);
                header = null;
            } else if (!line.startsWith("|")) {
                header = null;
            } else if (header == null) {
                header = cells(line);
                if (!header.contains("input")) fail(file.getFileName() + ":" + number + ": a table needs an input column");
                for (String h : header)
                    if (!h.equals("input") && !h.equals("answer") && !COLUMNS.containsKey(h))
                        fail(file.getFileName() + ":" + number + ": no column '" + h + "'");
            } else if (!line.matches("\\|[\\s\\-:|]*")) {
                List<String> row = cells(line);
                List<String> columns = header;
                List<Mode> in = modes;
                String where = file.getFileName() + ":" + number;
                String input = row.get(columns.indexOf("input"));
                out.add(DynamicTest.dynamicTest(label(in) + " " + input, () -> check(where, in, columns, row)));
            }
        }
        return out.stream();
    }

    private static void check(String where, List<Mode> modes, List<String> columns, List<String> row) {
        assertEquals(columns.size(), row.size(), where + ": the row has " + row.size() + " cells, the header " + columns.size());
        String input = row.get(columns.indexOf("input"));
        Session session = new Session(modes.toArray(Mode[]::new));
        Answer answer = null;
        for (String line : input.split("; ")) answer = session.enter(line);
        for (int i = 0; i < columns.size(); i++) {
            String column = columns.get(i), expected = row.get(i);
            if (column.equals("input") || expected.isEmpty()) continue;
            if (column.equals("answer") && expected.startsWith("defined:")) {
                Answer.Defined d = assertInstanceOf(Answer.Defined.class, answer, where + ": " + answer);
                String params = d.params().isEmpty() ? "" : "(" + String.join(", ", d.params()) + ")";
                assertEquals(expected.substring("defined:".length()).strip(),
                        d.name() + params + " = " + Printer.print(d.definition()), where + ": answer");
                continue;
            }
            if (column.equals("answer") && expected.startsWith("refused:")) {
                Answer.Refused r = assertInstanceOf(Answer.Refused.class, answer, where + ": " + answer);
                String words = expected.substring("refused:".length()).strip();
                assertTrue(r.reason().contains(words), where + ": refused with '" + r.reason() + "', not '" + words + "'");
                continue;
            }
            Analysis a = assertInstanceOf(Answer.Analyzed.class, answer, where + ": " + answer).analysis();
            String actual = column.equals("answer") ? Printer.print(a.forms().getFirst().math()) : COLUMNS.get(column).apply(a);
            assertEquals(expected, actual, where + ": " + column);
        }
    }

    private static List<Mode> modes(String heading, Path file, int number) {
        if (heading.equals("default")) return List.of();
        List<Mode> out = new ArrayList<>();
        for (String key : heading.split("\\s+")) {
            out.add(Arrays.stream(Modeset.values()).flatMap(s -> s.mode(key).stream()).findFirst()
                    .orElseThrow(() -> new AssertionError(file.getFileName() + ":" + number + ": no mode '" + key + "'")));
        }
        return out;
    }

    private static String label(List<Mode> modes) {
        return modes.isEmpty() ? "[default]" : modes.stream().map(Mode::key).collect(Collectors.joining(" ", "[", "]"));
    }

    /** The cells of a table row, unescaped and stripped. */
    private static List<String> cells(String line) {
        String inner = line.substring(1, line.endsWith("|") && !line.endsWith("\\|") ? line.length() - 1 : line.length());
        return Arrays.stream(inner.split("(?<!\\\\)\\|", -1)).map(c -> c.replace("\\|", "|").strip()).toList();
    }

    private static <T> String joined(List<T> items, Function<T, String> each) {
        return items.isEmpty() ? "—" : items.stream().map(each).collect(Collectors.joining("; "));
    }
}
