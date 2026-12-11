package de.schulung.tickets.infrastructure;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.TicketCreatedEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

import java.util.logging.Logger;

/**
 * Reacts to what happens to tickets and writes it to the log. The
 * TicketService does not know this class: the container delivers
 * the events. Another event (say, a deleted ticket) would get
 * another method here.
 */
@ApplicationScoped
public class TicketEventLogger {

  private static final Logger LOG = Logger
      .getLogger(TicketEventLogger.class.getName());

  void logCreated(@Observes TicketCreatedEvent event) {
    Ticket ticket = event.ticket();
    LOG.info(() -> "Ticket created: %s (%s)".formatted(
        ticket.getTitle(),
        ticket.getId()
    ));
  }

}
