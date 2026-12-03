package sibarum.cott;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.AnnotatedElement;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Every {@link Lean} citation names a declaration cott-lean has: in full, or by its last parts. Citations are added
 * where convenient, so nothing here asks that a rule be cited, only that what is cited exists.
 *
 * <p>The declarations are cott-lean's {@code declarations.txt}, found through the system property
 * {@code cott.lean.declarations}, which the build points at the sibling checkout.
 */
class CitationTest {

    @Test
    void everyCitationIsALeanDeclaration() throws Exception {
        Set<String> declarations = declarations();
        List<String> dangling = new ArrayList<>();
        int citations = 0;
        for (Class<?> c : classes()) {
            for (AnnotatedElement e : elements(c)) {
                Lean lean = e.getAnnotation(Lean.class);
                if (lean == null) continue;
                for (String name : lean.value()) {
                    citations++;
                    if (!declared(name, declarations)) dangling.add(name + "  (cited by " + describe(c, e) + ")");
                }
            }
        }
        assertTrue(citations > 10, "only " + citations + " citations found: is the class scan working?");
        if (!dangling.isEmpty())
            fail("cited, but not declared in cott-lean:\n  " + String.join("\n  ", dangling));
    }

    /** {@code name} as declared, or as the last parts of a declaration: {@code mod_split} for {@code T.mod_split}. */
    private static boolean declared(String name, Set<String> declarations) {
        if (declarations.contains(name)) return true;
        String tail = "." + name;
        return declarations.stream().anyMatch(d -> d.endsWith(tail));
    }

    private static Set<String> declarations() throws IOException {
        String prop = System.getProperty("cott.lean.declarations");
        Path path = Path.of(prop != null ? prop : "../../cott-lean/declarations.txt");
        if (!Files.exists(path))
            fail("cott-lean's declarations.txt is not at " + path.toAbsolutePath()
                    + ". Check out cott-lean beside this repository, or set -Dcott.lean.declarations.");
        return new HashSet<>(Files.readAllLines(path, StandardCharsets.UTF_8).stream()
                .map(String::strip).filter(s -> !s.isEmpty()).toList());
    }

    /** Every class compiled beside {@link Lean}. */
    private static List<Class<?>> classes() throws IOException, URISyntaxException, ClassNotFoundException {
        Path root = Path.of(Lean.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        List<Class<?>> out = new ArrayList<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (Path f : files.filter(p -> p.toString().endsWith(".class")).toList()) {
                String name = root.relativize(f).toString().replace('\\', '.').replace('/', '.');
                out.add(Class.forName(name.substring(0, name.length() - ".class".length()), false,
                        CitationTest.class.getClassLoader()));
            }
        }
        return out;
    }

    private static List<AnnotatedElement> elements(Class<?> c) {
        List<AnnotatedElement> out = new ArrayList<>();
        out.add(c);
        out.addAll(Arrays.asList(c.getDeclaredFields()));
        out.addAll(Arrays.asList(c.getDeclaredMethods()));
        out.addAll(Arrays.asList(c.getDeclaredConstructors()));
        return out;
    }

    private static String describe(Class<?> c, AnnotatedElement e) {
        return e instanceof Class<?> ? c.getName() : c.getName() + "." + e;
    }
}
