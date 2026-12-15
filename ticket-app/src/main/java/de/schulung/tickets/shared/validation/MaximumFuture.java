package de.schulung.tickets.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.temporal.ChronoUnit;

/**
 * The date lies at most the given amount in the future, e.g. one year:
 * {@code @MaximumFuture(value = 1, unit = ChronoUnit.YEARS)}. {@code null} is valid.
 *
 * <p>In shared, not in the domain: the rule knows nothing about tickets and fits
 * any date of any model.
 */
@Documented
@Constraint(validatedBy = MaximumFutureValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaximumFuture {

  long value();

  ChronoUnit unit() default ChronoUnit.DAYS;

  String message() default "{de.schulung.tickets.shared.validation.MaximumFuture.message}";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
