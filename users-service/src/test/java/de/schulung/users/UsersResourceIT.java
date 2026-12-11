package de.schulung.users;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.equalTo;

class UsersResourceIT {

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = System.getProperty("app.url", "http://localhost:9081");
  }

  @Test
  void knownUserIsFound() {
    when()
        .get("/api/users/alice")
        .then()
        .statusCode(200)
        .body("login", equalTo("alice"))
        .body("name", equalTo("Alice Adams"));
  }

  @Test
  void unknownUserIsNotFound() {
    when()
        .get("/api/users/nobody")
        .then()
        .statusCode(404);
  }
}
