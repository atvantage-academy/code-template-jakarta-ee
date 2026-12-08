package de.schulung.tickets.integration;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * The REST API of the users-service - as a Java interface. MicroProfile REST Client
 * generates the implementation; the base URL comes from the configuration
 * (users-api/mp-rest/url).
 */
@RegisterRestClient(configKey = "users-api")
@Path("users")
@Produces(MediaType.APPLICATION_JSON)
public interface UsersClient {

  // A status of 400 or above arrives as a WebApplicationException.
  @GET
  @Path("{login}")
  UserDto findUser(@PathParam("login") String login);
}
