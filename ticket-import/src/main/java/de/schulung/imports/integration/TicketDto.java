package de.schulung.imports.integration;

import java.time.LocalDate;

/**
 * A ticket as the REST API of the ticket app takes it
 * (schema Ticket in its openapi.yaml) - the model of this
 * ring, not the one of the domain. JSON-B leaves out what
 * is null: the ticket app then applies its defaults.
 */
public record TicketDto(
    String title,
    String description,
    String priority,
    LocalDate dueDate
) {
}
