package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.Ticket;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Translates between the domain model and the DTOs of the REST API.
 */
@ApplicationScoped
public class TicketDtoMapper {

  public TicketDto toDto(Ticket ticket) {
    return new TicketDto(
        ticket.getId(),
        ticket.getTitle(),
        ticket.getDescription(),
        ticket.getStatus(),
        ticket.getPriority(),
        ticket.getDueDate(),
        ticket.getCreatedAt()
    );
  }
}
