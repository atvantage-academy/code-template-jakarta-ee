package de.schulung.tickets.infrastructure;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.TicketCreatedEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import lombok.extern.java.Log;


/**
 * Reacts to what happens to tickets and writes it to the log. The
 * TicketService does not know this class: the container delivers
 * the events. Another event (say, a deleted ticket) would get
 * another method here.
 */
@Log
@ApplicationScoped
public class TicketEventLogger {

  void logCreated(@Observes TicketCreatedEvent event) {
    Ticket ticket = event.ticket();
    log.info(() -> "Ticket created: %s (%s)".formatted(
        ticket.getTitle(),
        ticket.getId()
    ));
  }

}
