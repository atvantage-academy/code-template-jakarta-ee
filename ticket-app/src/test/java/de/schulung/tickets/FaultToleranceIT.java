package de.schulung.tickets;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * WireMock stands in for a users-service that answers far too slowly. The ticket app must
 * still answer quickly - timeout, retries and fallback take effect.
 */
class FaultToleranceIT {

  private static final String AGENT_TOKEN = JwtTokens.token("alice", "agent");
  private static final int USERS_PORT = 9081;
  private static WireMockServer usersService;

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = TestServer.appUrl();
    // Needs port 9081 for WireMock - skipped while the real users-service runs there.
    assumeTrue(portIsFree(USERS_PORT), "users-service is running on port " + USERS_PORT);
    usersService = new WireMockServer(options().port(USERS_PORT));
    usersService.start();
    usersService.stubFor(get(urlEqualTo("/api/users/slowpoke"))
        .willReturn(okJson("""
            { "login": "slowpoke", "name": "Sid Slow" }
            """).withFixedDelay(5000)));
  }

  @AfterAll
  static void tearDown() {
    if (usersService != null) {
      usersService.stop();
    }
  }

  private static boolean portIsFree(int port) {
    try (ServerSocket ignored = new ServerSocket(port)) {
      return true;
    } catch (IOException e) {
      return false;
    }
  }

  @Test
  void slowUsersServiceDoesNotBlockTheTicketApp() {
    given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body("""
            { "title": "Test %s", "assignee": "slowpoke" }
            """.formatted(UUID.randomUUID()))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(201) // the fallback accepts the assignee
        .body("assignee", equalTo("slowpoke"))
        .time(lessThan(4000L)); // 3 attempts of 500 ms instead of 5 s
  }
}
