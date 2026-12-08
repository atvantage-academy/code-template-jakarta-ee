package de.schulung.users;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * GET /api/users/{login} - the user with this login, 404 if there is none.
 * For the exercise on Fault Tolerance, it can answer slowly or fail (users.delay-ms,
 * users.failure-rate). Request-scoped, so each request reads the current configuration.
 */
@Path("users")
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class UsersResource {

  private static final Map<String, User> USERS = Map.of(
      "alice", new User("alice", "Alice Adams"),
      "bob", new User("bob", "Bob Brown"),
      "carol", new User("carol", "Carol Clark")
  );

  @Inject
  @ConfigProperty(name = "users.delay-ms", defaultValue = "0")
  long delayMillis;
  @Inject
  @ConfigProperty(name = "users.failure-rate", defaultValue = "0.0")
  double failureRate;

  @GET
  @Path("{login}")
  public User findUser(@PathParam("login") String login) throws InterruptedException {
    Thread.sleep(delayMillis);
    if (ThreadLocalRandom.current().nextDouble() < failureRate) {
      throw new ServiceUnavailableException("Simulated failure");
    }
    return Optional.ofNullable(USERS.get(login))
        .orElseThrow(NotFoundException::new);
  }
}
