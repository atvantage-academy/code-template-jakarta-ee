package de.schulung.tickets.boundary.web;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * What the JSP shows of a ticket - prepared for display, with readable labels.
 */
public record TicketWebDto(
    UUID id,
    String title,
    String description,
    String status,
    String priority,
    LocalDate dueDate,
    LocalDateTime createdAt
) {
}
