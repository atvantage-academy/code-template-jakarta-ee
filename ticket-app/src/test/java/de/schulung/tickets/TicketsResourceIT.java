package de.schulung.tickets;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;

class TicketsResourceIT {

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = System.getProperty("app.url", "http://localhost:9080");
  }

  // Creates a ticket over the form (the API cannot create yet) and returns its id.
  private static String createTicket(String title) {
    given()
        .formParam("title", title)
        .when()
        .post("/create-ticket");
    return given()
        .accept(ContentType.JSON)
        .when()
        .get("/api/tickets")
        .then()
        .extract()
        .jsonPath()
        .getString("find { it.title == '" + title + "' }.id");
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
        .statusCode(400);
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
        .statusCode(404);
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
}
