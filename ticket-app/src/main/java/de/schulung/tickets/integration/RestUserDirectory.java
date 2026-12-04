package de.schulung.tickets.integration;

import de.schulung.tickets.domain.UserDirectory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * Implements the UserDirectory of the domain by calling the users-service.
 * The domain does not know that there is a REST call behind it.
 */
@ApplicationScoped
public class RestUserDirectory implements UserDirectory {

  @Inject
  @RestClient
  UsersClient usersClient;

  @Override
  public boolean exists(String login) {
    try {
      usersClient.findUser(login);
      return true;
    } catch (WebApplicationException e) {
      if (e.getResponse().getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
        return false;
      }
      throw e;
    }
  }
}
