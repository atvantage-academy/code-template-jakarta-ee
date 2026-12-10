/**
 * The persistence layer: it implements the interface {@code TicketSink} of the domain with
 * Jakarta Persistence. The domain no longer depends on it - the arrow points inwards now.
 * <p>
 * OPEN PROBLEM: {@code Ticket} in the domain still carries the JPA annotations. A change to
 * the table would change the domain model. The next step gives each layer its own model.
 */
package de.schulung.tickets.persistence;
