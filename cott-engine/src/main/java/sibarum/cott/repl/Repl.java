package sibarum.cott.repl;

import sibarum.cott.analysis.Analysis;
import sibarum.cott.analysis.Approximation;
import sibarum.cott.analysis.Form;
import sibarum.cott.analysis.Projection;
import sibarum.cott.analysis.Rung;
import sibarum.cott.analysis.Step;
import sibarum.cott.notation.Printer;
import sibarum.cott.session.Answer;
import sibarum.cott.session.Mode;
import sibarum.cott.session.Modeset;
import sibarum.cott.session.Session;
import sibarum.cott.spi.UnicodeConsole;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

/**
 * The engine at a prompt: a thin printer of each {@link Answer}. {@code :mode} lists and changes the modes,
 * {@code :help} says what there is, and {@code :quit} leaves.
 */
public final class Repl {

    private Repl() {}

    public static void main(String[] args) throws IOException {
        // The console in UTF-8 where its OS needs telling (UnicodeConsole); nothing to do where none is on the class path.
        AutoCloseable console = ServiceLoader.load(UnicodeConsole.class).findFirst().map(UnicodeConsole::utf8).orElse(null);
        try {
            run(System.in, new PrintStream(System.out, true, StandardCharsets.UTF_8));
        } finally {
            if (console != null) {
                try {
                    console.close();
                } catch (Exception ignored) {
                    // the console is the console's to restore; nothing more can be done
                }
            }
        }
    }

    static void run(InputStream input, PrintStream out) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        Session session = new Session();
        out.println("The traction calculator, over " + session.numberType().label() + " numbers. :help, or :quit to leave.");
        out.print("> ");
        for (String line; (line = in.readLine()) != null; out.print("> ")) {
            line = line.replace("﻿", "").strip(); // a piped-in byte-order mark is not part of the line
            if (line.isEmpty()) continue;
            if (line.equals(":quit")) break;
            if (line.equals(":help")) help(out);
            else if (line.equals(":mode") || line.startsWith(":mode ")) mode(session, line.substring(5).strip(), out);
            else print(session.enter(line), out);
        }
    }

    static void print(Answer answer, PrintStream out) {
        switch (answer) {
            case Answer.Refused r -> {
                r.position().ifPresent(p -> out.println(" ".repeat(2 + p) + "^"));
                out.println("! " + r.reason());
            }
            case Answer.Defined d -> out.println(defined(d));
            case Answer.Analyzed a -> analysis(a.analysis(), out);
        }
    }

    /** {@code a = 3}, {@code f(x) = x^2 + 1}: the definition as written. */
    private static String defined(Answer.Defined d) {
        String params = d.params().isEmpty() ? "" : "(" + String.join(", ", d.params()) + ")";
        return d.name() + params + " = " + Printer.print(d.definition());
    }

    private static void analysis(Analysis a, PrintStream out) {
        out.println("= " + Printer.print(a.forms().getFirst().math()));
        List<String[]> rows = new ArrayList<>();
        for (Form f : a.forms().subList(1, a.forms().size())) rows.add(row(f.name(), Printer.print(f.math()), f.rung()));
        for (Projection p : a.projections()) rows.add(row(p.name(), Printer.print(p.math()), p.rung()));
        for (Approximation x : a.approximations()) rows.add(row(x.name(), x.digits(), x.rung()));
        rows.add(new String[]{"rung", a.rung().label()});
        int width = rows.stream().mapToInt(r -> r[0].length()).max().orElse(0);
        for (String[] r : rows) out.println("    " + r[0] + " ".repeat(width - r[0].length() + 3) + r[1]);
        a.graph().ifPresent(g -> {
            out.println("    graph in " + g.variable());
            for (String feature : g.features()) out.println("      " + feature);
        });
        for (Step s : a.steps())
            out.println("    " + s.rule() + ": " + Printer.print(s.before()) + " → " + Printer.print(s.after()));
    }

    /** A reading, with its rung beside it unless it is exact. */
    private static String[] row(String name, String text, Rung rung) {
        return new String[]{name, rung == Rung.EXACT ? text : text + "   (" + rung.label() + ")"};
    }

    private static void help(PrintStream out) {
        out.println("Type a number or an expression in + − × / ^, as 7, 1 + 2 - -3, 2(1 + 2), 2/4, 1/0, 2^3 or (1 + 2i)(3 + 4i). Operations are added one at a time; one with no rule yet is left as written.");
        out.println("cos(t), sin(t) and e^t count t in turns, as cos(1/6); e = -1 or e = i counts in half or quarter turns.");
        out.println("Define a value or a function, as a = 3 or f(x) = x^2 - 1, and use it, as f(2). An expression in one variable, as x^2 - 1 or 1/(x - 1), has a graph.");
        out.println(":mode lists the modes, and :mode <key> changes one, as in :mode decimal.");
        out.println(":help shows this, :quit leaves.");
    }

    /** With no key, every modeset and its modes, the current one marked; with a key, a change of mode. */
    private static void mode(Session session, String key, PrintStream out) {
        if (key.isEmpty()) {
            for (Modeset set : Modeset.values()) {
                out.println(set.label() + ":");
                int width = set.modes().stream().mapToInt(m -> m.key().length()).max().orElse(0);
                for (Mode m : set.modes())
                    out.println((m == session.mode(set) ? "  * " : "    ") + m.key()
                            + " ".repeat(width - m.key().length() + 2) + m.label());
            }
            return;
        }
        for (Modeset set : Modeset.values()) {
            var found = set.mode(key);
            if (found.isPresent()) {
                session.set(found.get());
                out.println(set.label() + ": " + found.get().label());
                return;
            }
        }
        out.println("! no mode '" + key + "'; :mode lists them");
    }
}
