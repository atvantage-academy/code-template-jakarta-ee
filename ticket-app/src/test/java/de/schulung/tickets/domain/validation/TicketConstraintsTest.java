package de.schulung.tickets.domain.validation;

import de.schulung.tickets.shared.validation.MaximumFuture;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests the own constraints without a server: Hibernate Validator runs in the test JVM.
 * A small class carries the annotations, so the tests do not depend on the domain model.
 */
class TicketConstraintsTest {

  private static ValidatorFactory factory;
  private static Validator validator;

  record Sample(@TicketTitle String title,
                @MaximumFuture(value = 1, unit = ChronoUnit.YEARS) LocalDate dueDate) {
  }

  @BeforeAll
  static void setUp() {
    factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  @AfterAll
  static void tearDown() {
    factory.close();
  }

  private Set<ConstraintViolation<Sample>> validate(String title, LocalDate dueDate) {
    return validator.validate(new Sample(title, dueDate));
  }

  @Test
  void validSampleHasNoViolations() {
    assertThat(validate("Ein Titel", LocalDate.now().plusMonths(11)))
        .isEmpty();
  }

  @Test
  void missingDueDateIsValid() {
    assertThat(validate("Ein Titel", null))
        .isEmpty();
  }

  @Test
  void dueDateExactlyOneYearAheadIsValid() {
    assertThat(validate("Ein Titel", LocalDate.now().plusYears(1)))
        .isEmpty();
  }

  @Test
  void dueDateMoreThanOneYearAheadIsInvalid() {
    var violations = validate("Ein Titel", LocalDate.now().plusYears(1).plusDays(1));
    assertThat(violations)
        .hasSize(1);
    assertThat(violations.iterator().next().getPropertyPath())
        .hasToString("dueDate");
  }

  @Test
  void blankTitleIsOneViolation() {
    assertThat(validate("   ", null))
        .hasSize(1);
  }

  @Test
  void tooShortTitleIsInvalid() {
    assertThat(validate("ab", null))
        .hasSize(1);
  }

  @Test
  void tooLongTitleIsInvalid() {
    assertThat(validate("x".repeat(101), null))
        .hasSize(1);
  }
}
