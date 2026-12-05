package de.schulung.tickets.domain.validation;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    assertTrue(validate("Ein Titel", LocalDate.now().plusMonths(11)).isEmpty());
  }

  @Test
  void missingDueDateIsValid() {
    assertTrue(validate("Ein Titel", null).isEmpty());
  }

  @Test
  void dueDateExactlyOneYearAheadIsValid() {
    assertTrue(validate("Ein Titel", LocalDate.now().plusYears(1)).isEmpty());
  }

  @Test
  void dueDateMoreThanOneYearAheadIsInvalid() {
    var violations = validate("Ein Titel", LocalDate.now().plusYears(1).plusDays(1));
    assertEquals(1, violations.size());
    assertEquals("dueDate", violations.iterator().next().getPropertyPath().toString());
  }

  @Test
  void blankTitleIsOneViolation() {
    assertEquals(1, validate("   ", null).size());
  }

  @Test
  void tooShortTitleIsInvalid() {
    assertEquals(1, validate("ab", null).size());
  }

  @Test
  void tooLongTitleIsInvalid() {
    assertEquals(1, validate("x".repeat(101), null).size());
  }
}
