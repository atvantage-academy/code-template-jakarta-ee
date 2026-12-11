package de.schulung.tickets.infrastructure;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.TicketCreatedEvent;
import de.schulung.tickets.testing.CaptureOutput;
import de.schulung.tickets.testing.CaptureOutput.CapturedOutput;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.jboss.weld.junit5.ExplicitParamInjection;
import org.jboss.weld.junit5.auto.AddBeanClasses;
import org.jboss.weld.junit5.auto.EnableAutoWeld;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests the TicketEventLogger in a CDI container (Weld), in
 * the same JVM as the test: the test fires the event, the
 * container delivers it to the logger, and CaptureOutput
 * catches the log message.
 *
 * <p>For discussion - effort against benefit. Benefit:
 * fast, no server, and it checks the real observer and its
 * message. Effort: a JUnit extension of our own
 * (CaptureOutput) that hooks into java.util.logging. And it
 * cannot show what the TicketEventLoggerIT shows: that the
 * line reaches the log of the real server, with the
 * server's logging configuration.
 */
@EnableAutoWeld
@AddBeanClasses(TicketEventLogger.class)
// Weld resolves only parameters with a qualifier - the
// CapturedOutput comes from CaptureOutput.
@ExplicitParamInjection
@CaptureOutput
class TicketEventLoggerWeldTest {

  @Inject
  Event<TicketCreatedEvent> ticketCreated;

  @Test
  void createdTicketIsLogged(CapturedOutput output) {
    Ticket ticket = new Ticket()
        .setId(UUID.randomUUID())
        .setTitle("Printer jammed");

    ticketCreated.fire(new TicketCreatedEvent(ticket));

    // Same JVM, synchronous handler: no need to wait.
    assertThat(output.toString())
        .contains("Ticket created: Printer jammed (%s)"
            .formatted(ticket.getId()));
  }

}
