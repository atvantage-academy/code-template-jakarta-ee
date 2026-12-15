package de.schulung.imports.integration;

import de.schulung.imports.domain.Ticket;
import de.schulung.imports.domain.TicketRejectedException;
import de.schulung.imports.domain.TicketTarget;
import de.schulung.imports.domain.TicketTargetUnavailableException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * Implements the TicketTarget of the domain by calling the
 * REST API of the ticket app. The domain does not know
 * that there is HTTP behind it - nor how the promise "only
 * once" is kept: here, with the Idempotency-Key header.
 */
@ApplicationScoped
public class RestTicketTarget implements TicketTarget {

  /**
   * Prefixes every key: the legacy number alone could
   * collide with the keys of other clients.
   */
  static final String KEY_PREFIX = "legacy-import:";

  @Inject
  @RestClient
  TicketsClient client;

  @Override
  public void create(Ticket ticket) {
    String key = KEY_PREFIX + ticket.legacyId();
    try {
      client.create(key, toDto(ticket)).close();
    } catch (WebApplicationException e) {
      throw translate(
          ticket, e.getResponse().getStatus(), e);
    } catch (ProcessingException e) {
      throw new TicketTargetUnavailableException(
          "ticket app not reachable", e);
    }
  }

  private static RuntimeException translate(
      Ticket ticket,
      int status,
      WebApplicationException e
  ) {
    return switch (status) {
      // The data break a rule of the ticket app
      case 400 -> new TicketRejectedException(
          ticket.legacyId(), "invalid for the ticket app");
      // The key was used before - with different data
      case 422 -> new TicketRejectedException(
          ticket.legacyId(),
          "imported before with different data");
      // Another call with the same key is still running
      case 409 -> new TicketTargetUnavailableException(
          "ticket " + ticket.legacyId()
              + " in progress", e);
      default -> new TicketTargetUnavailableException(
          "ticket app answered " + status, e);
    };
  }

  static TicketDto toDto(Ticket ticket) {
    return new TicketDto(
        ticket.title(),
        ticket.description(),
        ticket.priority() == null
            ? null
            : ticket.priority().name(),
        ticket.dueDate()
    );
  }
}
