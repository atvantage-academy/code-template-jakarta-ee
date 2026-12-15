package de.schulung.tickets;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.assertj.db.type.AssertDbConnection;
import org.assertj.db.type.AssertDbConnectionFactory;
import org.assertj.db.type.Changes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Creating tickets with the header Idempotency-Key, against
 * the running server: only here do the interceptor, the
 * transaction and the database work together.
 */
class IdempotencyIT {

  private static final String AGENT_TOKEN = JwtTokens.token("alice", "agent");

  private static AssertDbConnection connection;

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = TestServer.appUrl();
    connection = AssertDbConnectionFactory
        .of(TestServer.dbUrl(), "sa", "")
        .create();
  }

  private static Response post(String key, String title) {
    return given()
        .auth().oauth2(AGENT_TOKEN)
        .contentType(ContentType.JSON)
        .header("Idempotency-Key", key)
        .body("""
            { "title": "%s" }
            """.formatted(title))
        .when()
        .post("/api/tickets");
  }

  private static int countTickets(String title) {
    return given()
        .accept(ContentType.JSON)
        .when()
        .get("/api/tickets")
        .then()
        .statusCode(200)
        .extract()
        .jsonPath()
        .getList("findAll { it.title == '%s' }"
            .formatted(title))
        .size();
  }

  @Test
  void repetitionCreatesNoSecondTicket() {
    String key = "it-" + UUID.randomUUID();
    String title = "Test " + UUID.randomUUID();

    Response first = post(key, title);
    Response second = post(key, title);

    assertThat(first.statusCode()).isEqualTo(201);
    assertThat(second.statusCode()).isEqualTo(201);
    assertThat(second.header("Location"))
        .isEqualTo(first.header("Location"));
    assertThat(second.jsonPath().getString("id"))
        .isEqualTo(first.jsonPath().getString("id"));
    assertThat(countTickets(title)).isEqualTo(1);
  }

  @Test
  void sameKeyWithOtherDataIsRejected() {
    String key = "it-" + UUID.randomUUID();
    String title = "Test " + UUID.randomUUID();
    post(key, title).then().statusCode(201);

    post(key, title + " changed")
        .then()
        .statusCode(422)
        .contentType("application/problem+json")
        .body("status", equalTo(422))
        .body("detail", containsString(key));
    assertThat(countTickets(title + " changed"))
        .isZero();
  }

  @Test
  void withoutKeyEveryRequestCreatesATicket() {
    String title = "Test " + UUID.randomUUID();
    for (int i = 0; i < 2; i++) {
      given()
          .auth().oauth2(AGENT_TOKEN)
          .contentType(ContentType.JSON)
          .body("""
              { "title": "%s" }
              """.formatted(title))
          .when()
          .post("/api/tickets")
          .then()
          .statusCode(201);
    }
    assertThat(countTickets(title)).isEqualTo(2);
  }

  @Test
  void invalidRequestDoesNotUseUpTheKey() {
    String key = "it-" + UUID.randomUUID();
    String title = "Test " + UUID.randomUUID();

    // Too short: 400, nothing is recorded ...
    post(key, "ab").then().statusCode(400);
    // ... so the corrected request may use the same key.
    post(key, title).then().statusCode(201);
    assertThat(countTickets(title)).isEqualTo(1);
  }

  @Test
  void keyIsStoredWithItsOperation() {
    String key = "it-" + UUID.randomUUID();
    Changes changes = connection.changes()
        .table("IDEMPOTENCY_KEYS")
        .build();

    changes.setStartPointNow();
    post(key, "Test " + UUID.randomUUID())
        .then()
        .statusCode(201);
    changes.setEndPointNow();

    org.assertj.db.api.Assertions.assertThat(changes)
        .hasNumberOfChanges(1)
        .change().isCreation()
        .rowAtEndPoint()
        .value("OPERATION").isEqualTo("create-ticket")
        .value("IDEMPOTENCY_KEY").isEqualTo(key);
  }

}
