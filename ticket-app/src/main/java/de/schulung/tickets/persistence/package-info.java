/**
 * The persistence layer: it implements the interface {@code TicketSink} of the domain with
 * Jakarta Persistence and has its own model, {@code TicketEntity}. The mapper translates at
 * the border, so the domain model knows nothing about tables.
 */
package de.schulung.tickets.persistence;
