package de.schulung.tickets.domain.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The rules for the title of a ticket, in one place - composed of existing constraints.
 * Every class that holds a title (domain model, DTOs) uses this annotation instead of
 * repeating @NotBlank and @Size. It reports a single violation with its own message.
 *
 * <p>In the domain: what a valid title is, is a rule about tickets.
 */
@NotBlank
@Size(min = 3, max = 100)
@ReportAsSingleViolation
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface TicketTitle {

  String message() default "{de.schulung.tickets.domain.validation.TicketTitle.message}";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
