package de.schulung.tickets.integration;

import de.schulung.tickets.domain.UserDirectory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.logging.Logger;

/**
 * Implements the UserDirectory of the domain by calling the users-service.
 * The domain does not know that there is a REST call behind it.
 * <p>
 * The users-service may be slow or down. Then the ticket app must not hang:
 * each attempt gets 500 ms (Timeout), fails twice more at most (Retry), and after many
 * failures the circuit opens and calls are not even tried for 5 s (CircuitBreaker).
 * If all of that fails, the fallback decides: rather accept an assignee than reject a ticket.
 */
@ApplicationScoped
public class RestUserDirectory implements UserDirectory {

  @Inject
  @RestClient
  UsersClient usersClient;

  private static final Logger LOG = Logger.getLogger(RestUserDirectory.class.getName());

  @Override
  @Timeout(500)
  @Retry(maxRetries = 2, delay = 100)
  @CircuitBreaker(requestVolumeThreshold = 10, failureRatio = 0.5, delay = 5000)
  @Fallback(fallbackMethod = "assumeExists")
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

  // Same signature as exists - called when exists fails despite all retries.
  boolean assumeExists(String login) {
    LOG.warning(() -> "users-service not available - accepting assignee " + login + " unchecked");
    return true;
  }
}
