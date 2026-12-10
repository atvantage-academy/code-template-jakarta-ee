package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.Ticket;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Translates between the domain model and the DTO of the REST API.
 */
@ApplicationScoped
public class TicketDtoMapper {

  public TicketDto toDto(Ticket ticket) {
    TicketDto dto = new TicketDto();
    dto.setId(ticket.getId());
    dto.setTitle(ticket.getTitle());
    dto.setDescription(ticket.getDescription());
    dto.setStatus(ticket.getStatus());
    dto.setPriority(ticket.getPriority());
    dto.setDueDate(ticket.getDueDate());
    dto.setCreatedAt(ticket.getCreatedAt());
    return dto;
  }

  // A new ticket is always open; without a priority it gets MEDIUM.
  // id and createdAt are set by the service and the database.
  public Ticket toDomain(TicketDto dto) {
    Ticket ticket = new Ticket();
    ticket.setTitle(dto.getTitle());
    ticket.setDescription(dto.getDescription());
    ticket.setStatus(Ticket.Status.OPEN);
    ticket.setPriority(dto.getPriority() == null
        ? Ticket.Priority.MEDIUM
        : dto.getPriority());
    ticket.setDueDate(dto.getDueDate());
    return ticket;
  }
}
