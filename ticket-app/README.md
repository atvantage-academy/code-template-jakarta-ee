# Ticket-App

Die Ticket-App der Schulung „Jakarta EE und MicroProfile mit Open Liberty“ – Tickets wie bei
GitHub Issues, nur schlanker – im Stand nach dieser Übung. Sie läuft auf Open Liberty und wird
mit Maven gebaut.

## Voraussetzungen

- JDK 21
- ein installiertes Maven 3.9 oder neuer – bewusst ohne Wrapper (`mvnw`)
- Port 9080 frei (unter WildFly zusätzlich 9990), für den `users-service` 9081, für `mvn verify` außerdem 9180 und 9543 (unter WildFly zusätzlich 10090)
- keine Container: Docker oder Podman braucht die Anwendung nicht – nur, wer sie als Container-Image starten will (siehe unten)

Alle Befehle laufen im Ordner `ticket-app/`.

## Bauen

Baue das WAR (`target/ticket-app.war`) und führe die Unit-Tests aus:

```bash
mvn package
```

Baue und teste alles: Maven startet dafür einen eigenen Liberty (`testServer`, Port 9180, Datenbank `target/ticketdb-test`, bei jedem Lauf frisch), führt die Integrationstests (`*IT`) gegen ihn aus und stoppt ihn wieder. Ein laufender Dev-Modus darf dabei weiterlaufen – beide kommen sich nicht in die Quere:

```bash
mvn verify
```

## Im Dev-Modus starten

Starte die Anwendung im Dev-Modus – Änderungen an Code und Konfiguration übernimmt Liberty sofort, ohne Neustart:

```bash
mvn liberty:dev
```

Die Anwendung läuft unter <http://localhost:9080/>. **Enter** startet die Tests gegen den laufenden Server, **q** beendet den Dev-Modus.

Die Integrationstests lassen sich bei laufendem Dev-Modus auch aus der IDE starten. Sie finden den Server über `src/test/resources/it.properties`; Maven füllt die Datei aus den Properties der `pom.xml` (`http.port`, `db.url`). Nur `mvn verify` setzt andere Werte (Failsafe, Ausführung `test-server`).

## Nach dem Bauen starten

Baue zuerst das WAR (siehe oben) und starte den Server danach im Vordergrund – **Strg+C** beendet ihn:

```bash
mvn liberty:run
```

Im Hintergrund geht es auch; so startest Du ihn:

```bash
mvn liberty:start
```

Und so stoppst Du ihn wieder:

```bash
mvn liberty:stop
```

## Als ausführbares JAR starten

`mvn package` baut neben dem WAR auch `target/ticket-app.jar`: Server, Konfiguration und Anwendung in einer Datei. Starte es – **Strg+C** beendet es:

```bash
java -jar target/ticket-app.jar
```

## Mit WildFly statt Liberty

Die Anwendung läuft genauso auf WildFly. Das Profil `wildfly` der `pom.xml` stellt den Server aus den Layern zusammen, die die Anwendung braucht – ohne `-P` gilt das Profil `liberty`.

Starte die Anwendung im Dev-Modus:

```bash
mvn -Pwildfly wildfly:dev
```

Baue das WAR samt Server und starte ihn im Vordergrund – **Strg+C** beendet ihn:

```bash
mvn -Pwildfly package wildfly:run
```

Baue und teste alles gegen einen eigenen WildFly – Port 9180, Verwaltung 10090, Datenbank `target/ticketdb-test`; ein laufender Dev-Modus darf weiterlaufen:

```bash
mvn -Pwildfly verify
```

`mvn -Pwildfly package` baut auch das ausführbare JAR, mit WildFly statt Liberty. Starte es auf Port 9080 und mit der Datenbank unter `target/`:

```bash
java -jar target/ticket-app.jar -Djboss.http.port=9080 "-Ddb.url=jdbc:h2:file:./target/ticketdb;AUTO_SERVER=TRUE"
```

Die Adressen sind dieselben wie bei Liberty (Port 9080). WildFly belegt zusätzlich Port 9990 für die Verwaltung.

Was unter WildFly anders ist:

- Die Datenquelle steht in `src/main/config/wildfly/tickets-ds.xml` statt in der `server.xml`.
- CORS regelt `src/main/config/wildfly/undertow-handlers.conf` statt des Elements `cors` in der `server.xml`.
- Umgebungsvariablen für die Konfiguration setzt der Block `<env>` des `wildfly-maven-plugin` in der `pom.xml` statt der `server.env`.
- Jakarta Data: Das Profil übersetzt `WildFlyTicketRepository` als Repository – ohne `dataStore` und mit `@Find` statt Query by Method Name. Die Implementierung erzeugt Hibernate beim Übersetzen.
- Health steht unter <http://localhost:9990/health>, am Verwaltungsport.
- Telemetry schalten die `otel.*`-Werte unter `<java-opts>` in der `pom.xml` ein – statt der `server.env`. Die Spans stehen in `target/server/standalone/log/server.log`.
- Das Token verlangt `src/main/config/wildfly/web.xml`; `@RolesAllowed` allein prüft unter WildFly nur die Rolle.

## Als Container-Image

Das `Dockerfile` baut die Anwendung mit Maven im Image und legt sie in einen Open Liberty
(Stufe `liberty`) oder einen WildFly (Stufe `wildfly`). Die Datenbank liegt im Container unter
`/data`. Zusammen mit dem Ticket-Import startet sie `compose.yaml` im Wurzelordner des
Repositorys – siehe dessen `README.md`.

Baue das Image mit Open Liberty:

```bash
docker build -t ticket-app .
```

Starte einen Container daraus:

```bash
docker run --rm -p 9080:9080 ticket-app
```

Baue das Image mit WildFly:

```bash
docker build --target wildfly -t ticket-app .
```

## Adressen

| Adresse | Was |
|---|---|
| <http://localhost:9080/> | Startseite |
| <http://localhost:9080/tickets> | Tickets als HTML (Servlets und JSP), Filter per `?status=` |
| <http://localhost:9080/api/tickets> | REST-API (JSON) nach `vorlagen/openapi.yaml` |
| <http://localhost:9080/openapi/ui/> | die OpenAPI im Browser |
| <http://localhost:9080/health/ready> | Readiness (und `/health/live`) |

Fehler beschreibt die REST-API nach RFC 9457 als Problem Details (`application/problem+json`): 400 mit `violations` je ungültigem Feld, 400 bei einem unbekannten Status im Filter oder unlesbarem JSON, 404 bei einer unbekannten ID, dazu die Fehler zum `Idempotency-Key` (siehe unten).

## Anlegen mit `Idempotency-Key`

`POST /api/tickets` nimmt optional den Header `Idempotency-Key` an. Wiederholt ein Client die Anfrage mit demselben Schlüssel und denselben Daten – etwa nach einem Abbruch –, entsteht kein zweites Ticket: Die Antwort ist dieselbe wie beim ersten Mal (`201`, gleiche `Location`, gleiches Ticket). Derselbe Schlüssel mit anderen Daten ergibt `422`, eine gleichzeitige Anfrage mit demselben Schlüssel `409`. Ohne den Header legt jede Anfrage ein neues Ticket an – `createTicket` trägt dafür ausdrücklich `@Idempotent(operation = "create-ticket", required = false)`. Ein Schlüssel gilt nur zusammen mit seiner Operation: Operation und Schlüssel bilden gemeinsam den Primärschlüssel der Tabelle `IDEMPOTENCY_KEYS`. Ohne `operation` nähme der Interceptor den Methodennamen – die Operation ausdrücklich anzugeben, ist dringend empfohlen, sonst macht eine Umbenennung alle gespeicherten Schlüssel ungültig. Der Standard ist `required = true`: Fehlt der Header an einer solchen Methode, antwortet die API mit `400`. Eine Anfrage, die scheitert (etwa `400`), verbraucht den Schlüssel nicht.

Lege ein Ticket mit Schlüssel an (das Token dafür beschreibt „Tokens für die REST-API“) – und schicke denselben Befehl danach ein zweites Mal:

```bash
curl -i -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -H "Idempotency-Key: demo-1" -d '{"title":"Drucker defekt"}' http://localhost:9080/api/tickets
```

Schicke denselben Schlüssel mit einem anderen Titel – die Antwort ist `422`:

```bash
curl -i -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -H "Idempotency-Key: demo-1" -d '{"title":"Scanner defekt"}' http://localhost:9080/api/tickets
```

Wo was liegt:

| Paket | Klassen | Aufgabe |
|---|---|---|
| `shared.idempotency` | `@Idempotent`, `IdempotencyInterceptor` | Der Mechanismus, unabhängig von HTTP und Tickets: eine markierte Methode nur einmal je Schlüssel ausführen, eine Wiederholung mit dem gespeicherten Ergebnis beantworten |
| `shared.idempotency` | `IdempotencyKeyHolder` | Quelle des Schlüssels für den aktuellen Aufruf (`@RequestScoped`) – wer eine Anfrage entgegennimmt, füllt ihn |
| `shared.idempotency` | `IdempotentExecution`, `IdempotentResultMapper` | Port zum Speichern (umgesetzt in `persistence`); Strategie, ein Ergebnis in Text zu wandeln und zurück |
| `shared.idempotency` | `Fingerprint` (mit `@Fingerprint.Ignore`), `IdempotencyKeyException` | Fingerabdruck aller Argumente außer den mit `@Fingerprint.Ignore` markierten (etwa `UriInfo`); Schlüssel fehlt, wiederverwendet oder in Arbeit – ohne Statuscode |
| `boundary.rest.idempotency` | `IdempotencyKeyFilter` | liest den Header bei jeder Anfrage in den Holder |
| `boundary.rest.idempotency` | `ResponseResultMapper`, `RecordedResponse` | speichert eine `Response` (Status, `Location`, JSON) und baut sie wieder auf |
| `boundary.rest.idempotency` | `IdempotencyKeyExceptionMapper` | `400`, `422` bzw. `409` – die Statuscodes sind eine Entscheidung der API |
| `persistence` | `JpaIdempotentExecution` | setzt den Port um – wie `DataTicketSink` den `TicketSink` – und öffnet die Transaktion, in der Ticket und Schlüssel gemeinsam gespeichert werden |
| `persistence` | `IdempotencyRecordEntity`, `IdempotencyRecordId`, `IdempotencyRecords` | die Tabelle `IDEMPOTENCY_KEYS`, Primärschlüssel aus Operation und Schlüssel |

`@Idempotent` steht an der Ressourcen-Methode: Dass `POST /api/tickets` wiederholt werden darf, ist eine Entscheidung der API. Am `TicketService` wäre es eine fachliche – dann müsste jeder Weg zum Anlegen (auch die Servlets) den Holder füllen.

Die Domäne ist unverändert: Idempotenz ist hier eine Eigenschaft der HTTP-API, keine Fachlichkeit. `JpaIdempotentExecutionTest` prüft die Entscheidungen des Adapters mit Mockito, `IdempotencyInterceptorTest` den Interceptor ohne Header (Pflicht oder nicht), `IdempotencyIT` das Zusammenspiel gegen den laufenden Server.

## Log

Jedes neue Ticket meldet der `TicketService` als Ereignis (`TicketCreatedEvent`); der `TicketEventLogger` schreibt es ins Log: `Ticket created: «Titel» («ID»)`. Der Integrationstest `TicketEventLoggerIT` sucht diese Zeile in der Logdatei des Servers; den Pfad legt das Maven-Profil fest (`server.log`): Maven übergibt ihn als System-Property (`mvn verify`, Dev-Modus) und schreibt ihn in `src/test/resources/it.properties` – so findet ihn der Test auch aus der IDE. `mvn verify` liest den Log des eigenen Servers (unter Liberty `servers/testServer/logs/messages.log`). Der Test liest nur, was während des Tests dazukommt, und wartet mit Awaitility auf die Zeile, weil der Server sein Log asynchron schreibt. Der `TicketEventLoggerWeldTest` prüft den Logger ohne Server im CDI-Container (Weld) und fängt die Meldung mit der JUnit-Extension `CaptureOutput` ab. Unter Liberty steht die Zeile in `target/liberty/wlp/usr/servers/defaultServer/logs/messages.log` – die Konsole zeigt erst ab der Stufe AUDIT (`consoleLogLevel`), INFO nicht. Unter WildFly erscheint sie in der Konsole und in `target/server/standalone/log/server.log`.

Die Laufzeit jeder Methode des `TicketService` schreibt der `LogPerformanceInterceptor` ins selbe Log: `TicketService.findAll took 2 ms`. Level und Meldung lassen sich an der Annotation einstellen, etwa `@LogPerformance(level = LogLevel.WARNING, message = "{1} needed {2} ms")` an einer Methode – die Platzhalter sind `{0}` (Klasse), `{1}` (Methode) und `{2}` (Millisekunden).

## Datenbank

Die Daten liegen in einer H2-Datenbank als Datei unter `target/ticketdb`. Dev-Modus und Tests aus der IDE öffnen dieselbe Datei (`AUTO_SERVER=TRUE`), die Tests prüfen sie mit AssertJ-DB. `mvn verify` nimmt eine eigene Datei, `target/ticketdb-test`, und löscht sie vor jedem Lauf. `mvn clean` löscht sie; beim nächsten Start legt die Anwendung Tabellen und Beispieldaten neu an.

Ändert sich das Datenmodell (ein neues Feld), braucht es eine frische Datenbank: Die `persistence.xml` legt nur fehlende Tabellen an, keine fehlenden Spalten.

Status und Priorität speichern die Converter `TicketStatusConverter` und `TicketPriorityConverter` (mit `autoApply` für jedes Feld ihres Typs) als festen Text (`OPEN`, `HIGH`) statt als Ordinalzahl. Eine Datenbank aus einer früheren Übung hat in diesen Spalten Zahlen – vor dem ersten Start deshalb `mvn clean`.

## Frontend

Unter `vorlagen/frontend/` liegt ein statisches Frontend für die REST-API. Starte es aus dem Wurzelordner des Repos mit dem Webserver des JDK:

```bash
jwebserver -d "$(pwd)/vorlagen/frontend" -p 8000
```

Es läuft unter <http://localhost:8000>; die `server.xml` erlaubt diesen Ursprung per CORS.

## Konfiguration

Die Einstellungen der Domäne liest die Bean `DomainConfig` (`domain`); der `TicketService` bekommt sie injiziert. Die Werte in `src/main/resources/META-INF/microprofile-config.properties` lassen sich ohne neuen Build überschreiben – etwa als Umgebungsvariable in `src/main/config/liberty/server.env`:

```properties
TICKETS_DEFAULT_PRIORITY=HIGH
```

Die Integrationstests erwarten die Vorgabe `MEDIUM` – nimm die Zeile vor `mvn verify` wieder heraus.

## Lombok und MapStruct

Getter, Setter, Logger und Mapper entstehen beim Übersetzen (Annotation Processing). Lombok steht an Klassen, die keine Records sein können: Domänenmodell, Entities, CDI-Beans und Exceptions. Reine Daten wie `TicketDto` sind Records und brauchen es nicht. In der IDE braucht Lombok Unterstützung – in IntelliJ IDEA eingebaut, in Eclipse als Plugin. Die erzeugten Mapper liegen nach dem Bauen unter `target/generated-sources/annotations`.

## Der users-service

Die Ticket-App prüft zuständige Personen beim `users-service` (Port 9081, siehe `users-service/README.md`). Starte ihn in einem zweiten Terminal, bevor Du Tickets mit `assignee` anlegst. Die Integrationstests brauchen ihn nicht: Sie stellen ihn mit WireMock nach, solange Port 9081 frei ist.

Fällt er aus oder antwortet zu langsam, greifen Timeout, Retry, Circuit Breaker und Fallback (`RestUserDirectory`). Zum Ausprobieren lässt sich der `users-service` stören – siehe dort.

## Telemetry

Traces und Metriken gehen auf die Konsole des Servers (`src/main/config/liberty/server.env`). Im Dev-Modus siehst Du sie direkt, sonst in `target/liberty/wlp/usr/servers/defaultServer/logs/messages.log`.

## Tokens für die REST-API

Anlegen und Ändern über die REST-API verlangt ein JWT mit der Rolle `agent`, Lesen nicht. Gib Tokens für `curl` aus (der private Schlüssel unter `src/test/resources` ist ein Schulungsschlüssel):

```bash
java src/test/java/de/schulung/tickets/JwtTokens.java
```

Lege damit ein Ticket an – ersetze `<TOKEN>` durch das Token von `alice`:

```bash
curl -i -X POST http://localhost:9080/api/tickets -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -d '{"title":"Mit Token angelegt"}'
```

Der Ticket-Import schickt ein eigenes Token mit (siehe `ticket-import/README.md`). Das Frontend unter `vorlagen/frontend/` schickt keines: Lesen funktioniert dort, Anlegen und Ändern beantwortet die API mit `401`.
