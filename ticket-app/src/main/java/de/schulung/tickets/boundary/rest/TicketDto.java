package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.Ticket;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * A ticket as the REST API returns it (schema Ticket in vorlagen/openapi.yaml).
 */
public record TicketDto(
    UUID id,
    String title,
    String description,
    Ticket.Status status,
    Ticket.Priority priority,
    LocalDate dueDate,
    LocalDateTime createdAt,
    String assignee
) {
}
