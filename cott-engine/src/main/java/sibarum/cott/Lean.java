package sibarum.cott;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The cott-lean declarations a piece of the engine follows. A name is written as cott-lean declares it, in full
 * ({@code T.mod_split}) or by its last part where that is unambiguous enough to find ({@code mod_split}).
 *
 * <p>Citations are added where convenient, not everywhere: the tables are the reference for what the engine answers,
 * and a citation says where in cott-lean a rule comes from. {@code CitationTest} checks each one against cott-lean's
 * {@code declarations.txt}, so a renamed or dropped declaration is noticed.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.FIELD})
public @interface Lean {

    String[] value();
}
