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

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

/**
 * The ticket app asks the users-service whether an assignee exists. In the test, WireMock
 * stands in for the users-service on its port 9081 - no second server, no container.
 * If the real users-service is already running there (e.g. next to liberty:dev), the test
 * uses it instead: alice exists there, nobody does not.
 */
class AssigneeIT {

  private static final String AGENT_TOKEN = JwtTokens.token("alice", "agent");
  private static final int USERS_PORT = 9081;
  private static WireMockServer usersService;

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = TestServer.appUrl();
    if (portIsFree(USERS_PORT)) {
      usersService = new WireMockServer(options().port(USERS_PORT));
      usersService.start();
      usersService.stubFor(get(urlEqualTo("/api/users/alice"))
          .willReturn(okJson("""
              { "login": "alice", "name": "Alice Adams" }
              """)));
      usersService.stubFor(get(urlMatching("/api/users/(?!alice$).*"))
          .willReturn(aResponse().withStatus(404)));
    }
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
  void ticketForKnownAssigneeIsCreated() {
    given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body("""
            { "title": "Test %s", "assignee": "alice" }
            """.formatted(UUID.randomUUID()))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(201)
        .body("assignee", equalTo("alice"));
  }

  @Test
  void ticketForUnknownAssigneeIsRejected() {
    given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body("""
            { "title": "Test %s", "assignee": "nobody" }
            """.formatted(UUID.randomUUID()))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(400)
        .body("violations.field", hasItem("assignee"));
  }
}
