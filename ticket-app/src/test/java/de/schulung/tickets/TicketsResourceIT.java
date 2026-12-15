package de.schulung.tickets;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

class TicketsResourceIT {

  private static final String AGENT_TOKEN = JwtTokens.token("alice", "agent");

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = TestServer.appUrl();
  }

  // Creates a ticket over the API and returns its id.
  private static String createTicket(String title) {
    return given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body("""
            { "title": "%s" }
            """.formatted(title))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(201)
        .extract()
        .jsonPath()
        .getString("id");
  }

  @Test
  void listReturnsJson() {
    String title = "Test " + UUID.randomUUID();
    createTicket(title);

    given()
        .accept(ContentType.JSON)
        .when()
        .get("/api/tickets")
        .then()
        .statusCode(200)
        .contentType(ContentType.JSON)
        .body("title", hasItem(title));
  }

  @Test
  void filterByStatusReturnsOnlyThatStatus() {
    createTicket("Test " + UUID.randomUUID());

    given()
        .accept(ContentType.JSON)
        .queryParam("status", "OPEN")
        .when()
        .get("/api/tickets")
        .then()
        .statusCode(200)
        .body("status", everyItem(equalTo("OPEN")));
  }

  @Test
  void unknownStatusIsBadRequest() {
    given()
        .queryParam("status", "SOMETIMES")
        .when()
        .get("/api/tickets")
        .then()
        .statusCode(400)
        .contentType("application/problem+json")
        .body("status", equalTo(400))
        .body("detail", equalTo("Unknown status: SOMETIMES"));
  }

  @Test
  void singleTicketIsFound() {
    String title = "Test " + UUID.randomUUID();
    String id = createTicket(title);

    given()
        .accept(ContentType.JSON)
        .when()
        .get("/api/tickets/{id}", id)
        .then()
        .statusCode(200)
        .body("id", equalTo(id))
        .body("title", equalTo(title))
        .body("status", equalTo("OPEN"));
  }

  @Test
  void unknownTicketIsNotFound() {
    when()
        .get("/api/tickets/" + UUID.randomUUID())
        .then()
        .statusCode(404)
        .contentType("application/problem+json")
        .body("status", equalTo(404));
  }

  @Test
  void createReturnsLocationAndTicket() {
    String title = "Test " + UUID.randomUUID();

    String location = given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .accept(ContentType.JSON)
        .body("""
            {
              "title": "%s",
              "priority": "HIGH",
              "dueDate": "%s"
            }
            """.formatted(title, LocalDate.now().plusDays(7)))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(201)
        .body("title", equalTo(title))
        .body("status", equalTo("OPEN"))
        .body("priority", equalTo("HIGH"))
        .extract()
        .header("Location");

    given()
        .accept(ContentType.JSON)
        .when()
        .get(location)
        .then()
        .statusCode(200)
        .body("title", equalTo(title));
  }

  @Test
  void createWithoutPriorityUsesTheConfiguredDefault() {
    given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body("""
            { "title": "Test %s" }
            """.formatted(UUID.randomUUID()))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(201)
        .body("priority", equalTo("MEDIUM"));
  }

  @Test
  void createIgnoresReadOnlyProperties() {
    String id = UUID.randomUUID().toString();
    given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body("""
            { "id": "%s", "title": "Test %s", "status": "DONE" }
            """.formatted(id, UUID.randomUUID()))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(201)
        .body("id", not(equalTo(id)))
        .body("status", equalTo("OPEN"));
  }

  @Test
  void invalidTicketIsBadRequestWithViolations() {
    given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body("""
            { "title": "ab", "dueDate": "%s" }
            """.formatted(LocalDate.now().plusYears(2)))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(400)
        .contentType("application/problem+json")
        .body("status", equalTo(400))
        .body("violations.field", hasItem("title"))
        .body("violations.field", hasItem("dueDate"));
  }

  @Test
  void statusCanBeChanged() {
    String id = createTicket("Test " + UUID.randomUUID());

    given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body("""
            { "status": "IN_PROGRESS" }
            """)
        .when()
        .patch("/api/tickets/{id}", id)
        .then()
        .statusCode(200)
        .body("status", equalTo("IN_PROGRESS"));

    given()
        .accept(ContentType.JSON)
        .when()
        .get("/api/tickets/{id}", id)
        .then()
        .body("status", equalTo("IN_PROGRESS"));
  }

  @Test
  void changingStatusOfUnknownTicketIsNotFound() {
    given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body("""
            { "status": "DONE" }
            """)
        .when()
        .patch("/api/tickets/" + UUID.randomUUID())
        .then()
        .statusCode(404);
  }

  @Test
  void changingStatusWithoutTokenIsUnauthorized() {
    given()
        .contentType(ContentType.JSON)
        .body("""
            { "status": "DONE" }
            """)
        .when()
        .patch("/api/tickets/" + UUID.randomUUID())
        .then()
        .statusCode(401);
  }

  @Test
  void createWithoutTokenIsUnauthorized() {
    given()
        .contentType(ContentType.JSON)
        .body("""
            { "title": "Test %s" }
            """.formatted(UUID.randomUUID()))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(401);
  }

  @Test
  void createWithoutRoleIsForbidden() {
    given()
        .auth().oauth2(JwtTokens.token("bob", "viewer"))
        .contentType(ContentType.JSON)
        .body("""
            { "title": "Test %s" }
            """.formatted(UUID.randomUUID()))
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(403);
  }

  @Test
  void frontendOriginIsAllowed() {
    given()
        .header("Origin", "http://localhost:8000")
        .when()
        .get("/api/tickets")
        .then()
        .statusCode(200)
        .header("Access-Control-Allow-Origin", "http://localhost:8000");
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "{ broken",
      "{ \"title\": \"Unknown priority\", \"priority\": \"NOPE\" }",
      "{ \"title\": \"Invalid id\", \"id\": \"abc\" }"
  })
  void unreadableBodyIsBadRequest(String body) {
    given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .body(body)
        .when()
        .post("/api/tickets")
        .then()
        .statusCode(400)
        .contentType("application/problem+json")
        .body("status", equalTo(400))
        .body("detail", equalTo("The request body cannot be read."));
  }
}
