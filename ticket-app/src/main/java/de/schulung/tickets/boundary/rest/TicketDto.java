package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.validation.TicketTitle;
import de.schulung.tickets.shared.validation.MaximumFuture;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * A ticket of the REST API (schema Ticket in
 * vorlagen/openapi.yaml), for reading and for creating.
 * id, status and createdAt are read-only: the server sets
 * them. A client may send them, but TicketDtoMapper does not
 * take them over into the domain. The constraints are
 * those of the domain model - reused, not repeated.
 */
public record TicketDto(
    UUID id,
    @TicketTitle
    String title,
    @Size(max = 1000)
    String description,
    Ticket.Status status,
    Ticket.Priority priority,
    @FutureOrPresent
    @MaximumFuture(value = 1, unit = ChronoUnit.YEARS)
    LocalDate dueDate,
    LocalDateTime createdAt,
    @Size(max = 50)
    String assignee
) {
}
