package de.schulung.tickets;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.containsString;

class OpenApiIT {

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = System.getProperty("app.url", "http://localhost:9080");
  }

  @Test
  void documentIsServed() {
    when()
        .get("/openapi")
        .then()
        .statusCode(200)
        .body(containsString("Ticket-App API"))
        .body(containsString("/tickets/{id}"));
  }

  @Test
  void userInterfaceIsServed() {
    when()
        .get("/openapi/ui/")
        .then()
        .statusCode(200);
  }
}
