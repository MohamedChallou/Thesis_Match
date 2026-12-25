package org.hhu.chatgpt.web.form;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Set;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.hhu.chatgpt.domain.model.TagCatalog;
import org.hhu.chatgpt.domain.model.VeranstaltungCatalog;

/** Alle Werte müssen aus dem angegebenen Katalog der Domäne stammen. */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AusKatalog.Validator.class)
public @interface AusKatalog {

    Katalog value();

    String message() default "Bitte nur Einträge aus der Liste auswählen.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    enum Katalog {
        TAGS, VERANSTALTUNGEN
    }

    class Validator implements ConstraintValidator<AusKatalog, Set<String>> {

        private Set<String> erlaubt = Set.of();

        @Override
        public void initialize(AusKatalog annotation) {
            erlaubt = switch (annotation.value()) {
                case TAGS -> TagCatalog.ALL;
                case VERANSTALTUNGEN -> VeranstaltungCatalog.ALL;
            };
        }

        @Override
        public boolean isValid(Set<String> werte, ConstraintValidatorContext context) {
            return werte == null || erlaubt.containsAll(werte);
        }
    }
}
