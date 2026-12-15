package de.schulung.imports;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matching;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Runs the job in the server. WireMock stands in for the
 * ticket app - on its own port, which pom.xml gives the
 * server as TICKET_API_MP_REST_URL. No second server, no
 * container.
 */
class LegacyImportIT {

  private static final String HEADER =
      "TICKET_NR;BETREFF;BESCHREIBUNG;STATUS;PRIO;FAELLIG_AM";

  private static WireMockServer ticketApp;
  private static Path importDir;

  @BeforeAll
  static void setUp() throws IOException {
    RestAssured.baseURI =
        System.getProperty("app.url", "http://localhost:9082");
    importDir = Path.of(System.getProperty(
        "import.dir", "target/it-imports"));
    Files.createDirectories(importDir);
    int port = Integer.getInteger("ticket-api.port", 9088);
    ticketApp = new WireMockServer(options().port(port));
    ticketApp.start();
    ticketApp.stubFor(post(urlEqualTo("/api/tickets"))
        .willReturn(aResponse().withStatus(201)));
    // A key that was used before with different data
    ticketApp.stubFor(post(urlEqualTo("/api/tickets"))
        .withHeader("Idempotency-Key",
            matching("legacy-import:.*-REJECTED"))
        .willReturn(aResponse().withStatus(422)));
  }

  @AfterAll
  static void tearDown() {
    ticketApp.stop();
  }

  private static Path csv(String name, List<String> lines)
      throws IOException {
    Path file = importDir.resolve(name).toAbsolutePath();
    Files.writeString(file,
        HEADER + "\n" + String.join("\n", lines) + "\n");
    return file;
  }

  private static long start(String json) {
    String location = given()
        .contentType(ContentType.JSON)
        .body(json)
        .when()
        .post("/api/imports")
        .then()
        .statusCode(202)
        .extract().header("Location");
    return Long.parseLong(
        location.substring(location.lastIndexOf('/') + 1));
  }

  private static JsonPath status(long id) {
    return given()
        .when()
        .get("/api/imports/{id}", id)
        .then()
        .statusCode(200)
        .extract().jsonPath();
  }

  private static JsonPath awaitStatus(long id, String expected) {
    await().atMost(Duration.ofSeconds(60))
        .pollInterval(Duration.ofMillis(250))
        .until(() -> status(id).getString("batchStatus"),
            expected::equals);
    return status(id);
  }

  private static int requestsFor(String legacyId) {
    return ticketApp.findAll(
        postRequestedFor(urlEqualTo("/api/tickets"))
            .withHeader("Idempotency-Key",
                equalTo("legacy-import:" + legacyId))).size();
  }

  @Test
  void sendsTheTokenToTheTicketApp() throws IOException {
    Path file = csv("token.csv", List.of(
        "IT-TOKEN-1;Drucker streikt;;NEU;2;"));

    awaitStatus(
        start("{\"file\": \"%s\"}".formatted(file)),
        "COMPLETED");

    ticketApp.verify(postRequestedFor(
        urlEqualTo("/api/tickets"))
        .withHeader("Idempotency-Key",
            equalTo("legacy-import:IT-TOKEN-1"))
        .withHeader("Authorization",
            matching("Bearer .+\\..+\\..+")));
  }

  @Test
  void importsTheValidTicketsAndSkipsTheBrokenOnes()
      throws IOException {
    Path file = csv("mixed.csv", List.of(
        "A-1;Drucker streikt;Papierstau;NEU;1;",
        "A-2;VPN-Zugang fehlt;;IN_ARBEIT;;",
        "A-3;Laptop ist langsam;;ERLEDIGT;2;",
        "A-4;Monitor flackert;;WARTEND;2;",
        "A-5;Kalender;Fehler; bitte prüfen;NEU;;",
        "A-6-REJECTED;Scanner streikt;;NEU;3;",
        "A-7;WLAN fällt aus;;NEU;2;"));

    long id = start("""
        { "file": "%s" }
        """.formatted(file));
    JsonPath status = awaitStatus(id, "COMPLETED");

    // Not "filtered": Liberty counts skipped lines there
    // as well
    assertThat(status.getLong("skipped")).isEqualTo(2);
    assertThat(status.getLong("written")).isEqualTo(4);
    assertThat(status.getLong("rejected")).isEqualTo(1);
    assertThat(List.of("A-1", "A-2", "A-6-REJECTED", "A-7"))
        .allSatisfy(legacyId ->
            assertThat(requestsFor(legacyId)).isEqualTo(1));
    assertThat(requestsFor("A-3")).isZero();
  }

  @Test
  void failsWhenMoreLinesAreBrokenThanAllowed()
      throws IOException {
    Path file = csv("broken.csv", List.of(
        "C-1;Drucker streikt;;WARTEND;;",
        "C-2;VPN-Zugang fehlt;;WARTEND;;",
        "C-3;Monitor flackert;;NEU;;"));

    awaitStatus(start("""
        { "file": "%s", "skipLimit": 1 }
        """.formatted(file)), "FAILED");
    JsonPath tolerant = awaitStatus(start("""
        { "file": "%s", "skipLimit": 2 }
        """.formatted(file)), "COMPLETED");

    assertThat(tolerant.getLong("skipped")).isEqualTo(2);
    assertThat(tolerant.getLong("written")).isEqualTo(1);
  }

  @Test
  void continuesAfterTheCheckpointWhenRestarted()
      throws IOException {
    List<String> ids = IntStream.rangeClosed(1, 20)
        .mapToObj(n -> "B-" + n)
        .toList();
    Path file = csv("slow.csv", ids.stream()
        .map(legacyId -> legacyId + ";Ticket " + legacyId
            + ";;NEU;;")
        .toList());

    // 5 items per chunk, 100 ms each: about 2 seconds
    long first = start("""
        { "file": "%s", "chunkSize": 5,
          "itemDelayMillis": 100 }
        """.formatted(file));
    await().atMost(Duration.ofSeconds(30))
        .pollInterval(Duration.ofMillis(100))
        .until(() -> status(first).getLong("commits") >= 1);
    given().post("/api/imports/{id}/stop", first)
        .then().statusCode(202);
    JsonPath stopped = awaitStatus(first, "STOPPED");
    assertThat(stopped.getLong("read")).isLessThan(20);

    String location = given()
        .post("/api/imports/{id}/restart", first)
        .then().statusCode(202)
        .extract().header("Location");
    long second = Long.parseLong(
        location.substring(location.lastIndexOf('/') + 1));
    JsonPath completed = awaitStatus(second, "COMPLETED");

    // The second execution continues after the checkpoint
    assertThat(completed.getLong("read"))
        .isEqualTo(20 - stopped.getLong("read"));
    // Every ticket reached the ticket app
    assertThat(ids).allSatisfy(legacyId ->
        assertThat(requestsFor(legacyId)).isPositive());
  }

  @Test
  void refusesAFileThatDoesNotExist() {
    given()
        .contentType(ContentType.JSON)
        .body("""
            { "file": "/no/such/file.csv" }
            """)
        .when()
        .post("/api/imports")
        .then()
        .statusCode(400);
  }

  @Test
  void knowsNoExecutionThatDoesNotExist() {
    given()
        .when()
        .get("/api/imports/{id}", 999_999)
        .then()
        .statusCode(404);
  }
}
