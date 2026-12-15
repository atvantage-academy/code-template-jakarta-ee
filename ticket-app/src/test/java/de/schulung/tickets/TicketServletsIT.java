package de.schulung.tickets;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;

/**
 * Black-box tests against the running server: they only know HTTP, not the classes behind it.
 * They do not assume a particular set of data - each test creates what it needs.
 */
class TicketServletsIT {

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = System.getProperty("app.url", "http://localhost:9080");
  }

  private static String uniqueTitle() {
    return "Test " + UUID.randomUUID();
  }

  @Test
  void listShowsTickets() {
    when()
        .get("/tickets")
        .then()
        .statusCode(200)
        .contentType(containsString("text/html"))
        .body(containsString("<table>"));
  }

  @Test
  void unknownIdIsNotFound() {
    when()
        .get("/tickets?id=" + UUID.randomUUID())
        .then()
        .statusCode(404);
  }

  @Test
  void unknownStatusIsBadRequest() {
    when()
        .get("/tickets?status=SOMETIMES")
        .then()
        .statusCode(400);
  }

  @Test
  void createdTicketAppearsInList() {
    String title = uniqueTitle();

    given()
        .redirects().follow(false)
        .formParam("title", title)
        .formParam("priority", "HIGH")
        .when()
        .post("/create-ticket")
        .then()
        .statusCode(302)
        .header("Location", endsWith("/tickets"));

    when()
        .get("/tickets")
        .then()
        .statusCode(200)
        .body(containsString(title));
  }

  @Test
  void createdTicketIsOpen() {
    String title = uniqueTitle();

    given()
        .formParam("title", title)
        .when()
        .post("/create-ticket");

    when()
        .get("/tickets?status=OPEN")
        .then()
        .body(containsString(title));
    when()
        .get("/tickets?status=DONE")
        .then()
        .body(not(containsString(title)));
  }

  @Test
  void ticketWithoutTitleIsRejected() {
    given()
        .formParam("title", "")
        .when()
        .post("/create-ticket")
        .then()
        .statusCode(400);
  }

  @Test
  void tooLongTitleIsRejected() {
    given()
        .formParam("title", "x".repeat(101))
        .when()
        .post("/create-ticket")
        .then()
        .statusCode(400);
  }

  @Test
  void closedTicketIsDone() {
    String title = uniqueTitle();
    given()
        .formParam("title", title)
        .when()
        .post("/create-ticket");
    // The id is not known from outside - read it from the
    // link in the row of the ticket in the list.
    String page = when().get("/tickets?status=OPEN").asString();
    Matcher row = Pattern
        .compile("id=([0-9a-f-]{36})\">[^<]*</a></td>\\s*<td><a[^>]*>"
            + Pattern.quote(title))
        .matcher(page);
    assertThat(row.find())
        .as("row of the ticket in the list")
        .isTrue();
    String id = row.group(1);

    given()
        .redirects().follow(false)
        .formParam("id", id)
        .when()
        .post("/close-ticket")
        .then()
        .statusCode(302);

    when()
        .get("/tickets?status=DONE")
        .then()
        .body(containsString(title));
  }

  @Test
  void closingUnknownTicketIsNotFound() {
    given()
        .formParam("id", UUID.randomUUID().toString())
        .when()
        .post("/close-ticket")
        .then()
        .statusCode(404);
  }

  @Test
  void dueDateTooFarInTheFutureIsRejected() {
    given()
        .formParam("title", uniqueTitle())
        .formParam("dueDate", LocalDate.now().plusYears(2).toString())
        .when()
        .post("/create-ticket")
        .then()
        .statusCode(400);
  }
}
