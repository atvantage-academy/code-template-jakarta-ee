package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.validation.MaximumFuture;
import de.schulung.tickets.domain.validation.TicketTitle;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * What a client sends to create a ticket (schema NewTicket in vorlagen/openapi.yaml).
 * The same constraints as in the domain model - reused, not repeated.
 */
public record NewTicketDto(
    @TicketTitle
    String title,
    @Size(max = 1000)
    String description,
    Ticket.Priority priority,
    @FutureOrPresent
    @MaximumFuture(value = 1, unit = ChronoUnit.YEARS)
    LocalDate dueDate,
    @Size(max = 50)
    String assignee
) {
}
