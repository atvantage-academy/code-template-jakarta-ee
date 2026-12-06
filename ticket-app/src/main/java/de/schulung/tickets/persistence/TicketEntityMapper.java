package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Translates between the domain model and the entity - at the border of the persistence layer.
 */
@ApplicationScoped
public class TicketEntityMapper {

  public TicketEntity toEntity(Ticket ticket) {
    TicketEntity entity = new TicketEntity();
    entity.setId(ticket.getId());
    entity.setTitle(ticket.getTitle());
    entity.setDescription(ticket.getDescription());
    entity.setStatus(ticket.getStatus());
    entity.setPriority(ticket.getPriority());
    entity.setDueDate(ticket.getDueDate());
    entity.setCreatedAt(ticket.getCreatedAt());
    entity.setAssignee(ticket.getAssignee());
    return entity;
  }

  public Ticket toDomain(TicketEntity entity) {
    Ticket ticket = new Ticket();
    ticket.setId(entity.getId());
    ticket.setTitle(entity.getTitle());
    ticket.setDescription(entity.getDescription());
    ticket.setStatus(entity.getStatus());
    ticket.setPriority(entity.getPriority());
    ticket.setDueDate(entity.getDueDate());
    ticket.setCreatedAt(entity.getCreatedAt());
    ticket.setAssignee(entity.getAssignee());
    return ticket;
  }
}
