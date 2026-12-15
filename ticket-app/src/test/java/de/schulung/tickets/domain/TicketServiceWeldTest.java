package de.schulung.tickets.domain;

import de.schulung.tickets.shared.interceptors.FireEventInterceptor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.hibernate.validator.cdi.ValidationExtension;
import org.jboss.weld.junit5.auto.AddBeanClasses;
import org.jboss.weld.junit5.auto.AddEnabledInterceptors;
import org.jboss.weld.junit5.auto.AddExtensions;
import org.jboss.weld.junit5.auto.EnableAutoWeld;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Tests what only a CDI container (Weld) adds to the TicketService - still without server
 * and database: the method validation of create(@Valid Ticket). In the TicketServiceTest,
 * Mockito calls the method directly, nothing validates, and the invalid ticket would reach
 * the sink. Here the container intercepts the call and rejects the ticket before the method
 * runs. The container only knows the classes the test names: the TicketService, the
 * validation extension and, instead of the real TicketSink, a mock.
 */
@EnableAutoWeld
@AddBeanClasses({
    TicketService.class,
    DomainConfig.class,
    TicketServiceWeldTest.EventRecorder.class
})
// Bean Validation for CDI beans: registers the interceptor for method validation.
@AddExtensions(ValidationExtension.class)
// The event comes from the interceptor: without it, no event.
@AddEnabledInterceptors(FireEventInterceptor.class)
@ExtendWith(MockitoExtension.class)
class TicketServiceWeldTest {

  // Mockito creates the mock, @Produces hands it to the container as a bean.
  @Produces
  @Mock
  TicketSink sink;
  @Produces
  @Mock
  UserDirectory userDirectory;
  // The real DomainConfig runs in the container; this field
  // stands in for MicroProfile Config, which the test
  // container does not have.
  @Produces
  @ConfigProperty(name = "tickets.default-priority")
  Ticket.Priority defaultPriority = Ticket.Priority.LOW;

  @Inject
  TicketService service;

  @Inject
  EventRecorder recorder;

  // An observer only for the test: it collects what the
  // container delivers. Proves that the container delivers
  // the event to an observer that is connected by the type
  // alone. Worth a discussion: does that test our code or
  // CDI itself?
  @ApplicationScoped
  static class EventRecorder {

    private final List<TicketCreatedEvent> events = new ArrayList<>();

    void record(@Observes TicketCreatedEvent event) {
      events.add(event);
    }

    // A method, not the field: the test gets a proxy of the bean.
    List<TicketCreatedEvent> events() {
      return events;
    }

  }

  @Test
  void createRejectsAnInvalidTicketWithoutUsingTheSink() {
    Ticket ticket = new Ticket(); // no title, no status, no priority

    assertThatThrownBy(() -> service.create(ticket))
        .isInstanceOf(ConstraintViolationException.class);
    verifyNoInteractions(sink);
  }

  // Needs no change to stay green: the container brings
  // Event<T> along, the event just reaches nobody. This
  // test adds an observer.
  @Test
  void createDeliversTheEventToObservers() {
    // The container validates the parameter, so the ticket must be valid.
    Ticket ticket = new Ticket();
    ticket.setTitle("Printer jammed");
    ticket.setStatus(Ticket.Status.OPEN);
    ticket.setPriority(Ticket.Priority.MEDIUM);
    when(sink.save(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Ticket created = service.create(ticket);

    assertThat(recorder.events())
        .extracting(TicketCreatedEvent::ticket)
        .containsExactly(created);
  }
}
