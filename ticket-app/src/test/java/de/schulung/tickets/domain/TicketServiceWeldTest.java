package de.schulung.tickets.domain;

import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolationException;
import org.hibernate.validator.cdi.ValidationExtension;
import org.jboss.weld.junit5.auto.AddBeanClasses;
import org.jboss.weld.junit5.auto.AddExtensions;
import org.jboss.weld.junit5.auto.EnableAutoWeld;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests what only a CDI container (Weld) adds to the TicketService - still without server
 * and database: the method validation of create(@Valid Ticket). In the TicketServiceTest,
 * Mockito calls the method directly, nothing validates, and the invalid ticket would reach
 * the sink. Here the container intercepts the call and rejects the ticket before the method
 * runs. The container only knows the classes the test names: the TicketService, the
 * validation extension and, instead of the real TicketSink, a mock.
 */
@EnableAutoWeld
@AddBeanClasses(TicketService.class)
// Bean Validation for CDI beans: registers the interceptor for method validation.
@AddExtensions(ValidationExtension.class)
@ExtendWith(MockitoExtension.class)
class TicketServiceWeldTest {

  // Mockito creates the mock, @Produces hands it to the container as a bean.
  @Produces
  @Mock
  TicketSink sink;

  @Inject
  TicketService service;

  @Test
  void createRejectsAnInvalidTicketWithoutUsingTheSink() {
    Ticket ticket = new Ticket(); // no title, no status, no priority

    assertThatThrownBy(() -> service.create(ticket))
        .isInstanceOf(ConstraintViolationException.class);
    verifyNoInteractions(sink);
  }
}
