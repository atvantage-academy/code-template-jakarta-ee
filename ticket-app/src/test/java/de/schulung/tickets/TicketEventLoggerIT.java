package de.schulung.tickets;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Tests the TicketEventLogger against the running server: a
 * new ticket appears in the log.
 *
 * <p>Rejected: capturing System.out, as a test in the same
 * JVM can (for example with @QuarkusTest). The server runs
 * in a process of its own - the System.out of this test JVM
 * is not the one of the server, and the test has no access
 * to the server's. What the server writes, only its log
 * file holds.
 *
 * <p>Where that file lies depends on the server - and the
 * server is configured by Maven: each profile sets the
 * path (server.log). Maven passes it as a system property
 * (mvn verify, dev mode) and writes it into it.properties
 * (tests started from the IDE).
 */
class TicketEventLoggerIT {

  // Creating a ticket needs the role agent (MicroProfile JWT).
  private static final String AGENT_TOKEN =
      JwtTokens.token("alice", "agent");

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = System
        .getProperty("app.url", "http://localhost:9080");
  }

  @Test
  void createWritesTheTicketToTheServerLog()
      throws IOException {
    Path log = serverLog();
    // Remember where the log ends now: afterwards, read
    // only what the server writes during the test - not the
    // whole file, which grows with every run.
    long end = Files.size(log);
    String title = "Test " + UUID.randomUUID();

    String id = given()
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

    // fire() is synchronous, but the server writes its log
    // file asynchronously: the line may come a little
    // later. Awaitility checks again and again until it is
    // there - or the time is up.
    String line = "Ticket created: %s (%s)"
        .formatted(title, id);
    await()
        .atMost(Duration.ofSeconds(10))
        .untilAsserted(() -> assertThat(readFrom(log, end))
            .contains(line));
  }

  // The log file of the server: the system property wins
  // over it.properties.
  private static Path serverLog() throws IOException {
    Properties defaults = new Properties();
    try (InputStream in = TicketEventLoggerIT.class
        .getResourceAsStream("/it.properties")) {
      defaults.load(in);
    }
    return Path.of(System.getProperty(
        "server.log",
        defaults.getProperty("server.log")));
  }

  // What the log got after the given position. If the
  // server has started a new file in between (rotation),
  // all of the new one.
  private static String readFrom(Path log, long position)
      throws IOException {
    long start = Files.size(log) < position ? 0 : position;
    try (InputStream in = Files.newInputStream(log)) {
      in.skipNBytes(start);
      return new String(
          in.readAllBytes(),
          StandardCharsets.UTF_8);
    }
  }

}
