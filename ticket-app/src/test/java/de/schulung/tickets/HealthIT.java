package de.schulung.tickets;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

class HealthIT {

  @BeforeAll
  static void setUp() {
    // Liberty serves the health endpoints on the application port, WildFly on its
    // management port (9990) - the profile in the pom.xml sets health.url.
    RestAssured.baseURI = System.getProperty("health.url", "http://localhost:9080");
  }

  @Test
  void applicationIsReady() {
    when()
        .get("/health/ready")
        .then()
        .statusCode(200)
        .body("status", equalTo("UP"))
        .body("checks.name", hasItem("tickets-database"));
  }

  @Test
  void applicationIsLive() {
    when()
        .get("/health/live")
        .then()
        .statusCode(200)
        .body("status", equalTo("UP"))
        .body("checks.name", hasItem("ticket-app"));
  }
}
