/**
 * The persistence layer - still empty.
 * <p>
 * OPEN PROBLEM: The domain still accesses the database itself. {@code TicketService} uses the
 * {@code EntityManager}, and {@code Ticket} carries the JPA annotations. The core of the onion
 * therefore depends on a technology of the outer ring - the arrow points the wrong way.
 * The next step (dependency inversion) turns it around.
 */
package de.schulung.tickets.persistence;
