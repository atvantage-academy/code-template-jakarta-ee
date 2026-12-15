package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.Ticket;
import jakarta.validation.constraints.NotNull;

/**
 * The new status of a ticket (schema StatusChange in vorlagen/openapi.yaml).
 */
public record StatusChangeDto(@NotNull Ticket.Status status) {
}
