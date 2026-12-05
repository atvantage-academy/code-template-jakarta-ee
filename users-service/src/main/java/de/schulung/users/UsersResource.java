package de.schulung.users;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.Map;
import java.util.Optional;

/**
 * GET /api/users/{login} - the user with this login, 404 if there is none.
 */
@Path("users")
@Produces(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class UsersResource {

  private static final Map<String, User> USERS = Map.of(
      "alice", new User("alice", "Alice Adams"),
      "bob", new User("bob", "Bob Brown"),
      "carol", new User("carol", "Carol Clark")
  );

  @GET
  @Path("{login}")
  public User findUser(@PathParam("login") String login) {
    return Optional.ofNullable(USERS.get(login))
        .orElseThrow(NotFoundException::new);
  }
}
