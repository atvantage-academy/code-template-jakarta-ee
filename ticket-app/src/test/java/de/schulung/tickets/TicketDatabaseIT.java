package de.schulung.tickets;

import io.restassured.RestAssured;
import org.assertj.db.type.AssertDbConnection;
import org.assertj.db.type.AssertDbConnectionFactory;
import org.assertj.db.type.Changes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.assertj.db.api.Assertions.assertThat;

/**
 * Checks what the HTTP interface really writes into the database. The test opens the same
 * H2 file as the server (AUTO_SERVER=TRUE) and records the changes to the table TICKETS
 * between a start point and an end point.
 */
class TicketDatabaseIT {

  private static AssertDbConnection connection;
  private Changes changes;

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = System.getProperty("app.url", "http://localhost:9080");
    connection = AssertDbConnectionFactory
        .of(System.getProperty("db.url"), "sa", "")
        .create();
  }

  @BeforeEach
  void recordChanges() {
    changes = connection.changes().table("TICKETS").build();
  }

  @Test
  void createInsertsExactlyOneRow() {
    String title = "Test " + UUID.randomUUID();

    changes.setStartPointNow();
    given()
        .formParam("title", title)
        .formParam("priority", "HIGH")
        .formParam("dueDate", LocalDate.now().plusDays(7).toString())
        .when()
        .post("/create-ticket");
    changes.setEndPointNow();

    assertThat(changes)
        .hasNumberOfChanges(1)
        .change().isCreation()
        .rowAtEndPoint()
        .value("TITLE").isEqualTo(title)
        .value("STATUS").isEqualTo(0) // OPEN
        .value("PRIORITY").isEqualTo(2); // HIGH
  }

  @Test
  void invalidTicketChangesNothing() {
    changes.setStartPointNow();
    given()
        .formParam("title", "")
        .when()
        .post("/create-ticket");
    changes.setEndPointNow();

    assertThat(changes).hasNumberOfChanges(0);
  }

  @Test
  void deleteRemovesTheRow() {
    String title = "Test " + UUID.randomUUID();
    given()
        .formParam("title", title)
        .when()
        .post("/create-ticket");
    // Read the id of the new ticket directly from the database. EclipseLink (Liberty) stores
    // a UUID as BINARY(16), Hibernate (WildFly) as UUID - the cast reads both as a UUID.
    Object id = connection.request("SELECT CAST(ID AS UUID) AS ID FROM TICKETS WHERE TITLE = ?")
        .parameters(title)
        .build()
        .getRow(0)
        .getColumnValue("ID")
        .getValue();

    changes.setStartPointNow();
    given()
        .formParam("id", id.toString())
        .when()
        .post("/delete-ticket");
    changes.setEndPointNow();

    assertThat(changes)
        .hasNumberOfChanges(1)
        .change().isDeletion()
        .rowAtStartPoint()
        .value("TITLE").isEqualTo(title);
  }

  @Test
  void deletingUnknownTicketIsNotFound() {
    given()
        .formParam("id", UUID.randomUUID().toString())
        .when()
        .post("/delete-ticket")
        .then()
        .statusCode(404);
  }
}
