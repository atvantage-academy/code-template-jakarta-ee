package de.schulung.imports.integration;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.rest.client.annotation.ClientHeaderParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * The REST API of the ticket app - as far as the import
 * needs it - as a Java interface. MicroProfile REST Client
 * generates the implementation; the base URL comes from
 * the configuration (ticket-api/mp-rest/url).
 * <p>
 * The ticket app lets only the role agent create tickets.
 * So every call carries a JWT, also from the configuration
 * (ticket-api.token).
 */
@RegisterRestClient(configKey = "ticket-api")
@ClientHeaderParam(
    name = "Authorization",
    value = "{authorization}"
)
@Path("tickets")
public interface TicketsClient {

  /**
   * Creates a ticket. With the same key, the ticket app
   * creates it only once and answers a repeated call as it
   * answered the first one.
   * <p>
   * A status of 400 or above arrives as a
   * WebApplicationException, a failed connection as a
   * ProcessingException.
   */
  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  Response create(
      @HeaderParam("Idempotency-Key") String idempotencyKey,
      TicketDto ticket
  );

  // MicroProfile REST Client calls it for the header above.
  default String authorization() {
    return "Bearer " + ConfigProvider.getConfig()
        .getValue("ticket-api.token", String.class);
  }
}
