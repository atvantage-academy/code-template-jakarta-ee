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
        ticket.getCreatedAt(),
        ticket.getAssignee()
    );
  }

  // A new ticket is always open. Without a priority, the TicketService applies the default.
  public Ticket toDomain(NewTicketDto dto) {
    Ticket ticket = new Ticket();
    ticket.setTitle(dto.title());
    ticket.setDescription(dto.description());
    ticket.setStatus(Ticket.Status.OPEN);
    ticket.setPriority(dto.priority());
    ticket.setDueDate(dto.dueDate());
    ticket.setAssignee(dto.assignee());
    return ticket;
  }
}
