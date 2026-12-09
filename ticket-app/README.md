# Ticket-App

Die Ticket-App der Schulung „Jakarta EE und MicroProfile mit Open Liberty“ – Tickets wie bei
GitHub Issues, nur schlanker – im Stand nach dieser Übung. Sie läuft auf Open Liberty und wird
mit Maven gebaut.

## Voraussetzungen

- JDK 21
- ein installiertes Maven 3.9 oder neuer – bewusst ohne Wrapper (`mvnw`)
- Port 9080 frei (unter WildFly zusätzlich 9990), für `mvn verify` außerdem 9180 und 9543 (unter WildFly zusätzlich 10090)
- keine Container: Docker oder Podman braucht die Anwendung nicht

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

## Adressen

| Adresse | Was |
|---|---|
| <http://localhost:9080/> | Startseite |
| <http://localhost:9080/tickets> | Tickets als HTML (Servlets und JSP), Filter per `?status=` |
| <http://localhost:9080/api/tickets> | REST-API (JSON) nach `vorlagen/openapi.yaml` |

## Log

Jedes neue Ticket meldet der `TicketService` als Ereignis (`TicketCreatedEvent`); der `TicketEventLogger` schreibt es ins Log: `Ticket created: «Titel» («ID»)`. Der Integrationstest `TicketEventLoggerIT` sucht diese Zeile in der Logdatei des Servers; den Pfad legt das Maven-Profil fest (`server.log`): Maven übergibt ihn als System-Property (`mvn verify`, Dev-Modus) und schreibt ihn in `src/test/resources/it.properties` – so findet ihn der Test auch aus der IDE. `mvn verify` liest den Log des eigenen Servers (unter Liberty `servers/testServer/logs/messages.log`). Der Test liest nur, was während des Tests dazukommt, und wartet mit Awaitility auf die Zeile, weil der Server sein Log asynchron schreibt. Der `TicketEventLoggerWeldTest` prüft den Logger ohne Server im CDI-Container (Weld) und fängt die Meldung mit der JUnit-Extension `CaptureOutput` ab. Unter Liberty steht die Zeile in `target/liberty/wlp/usr/servers/defaultServer/logs/messages.log` – die Konsole zeigt erst ab der Stufe AUDIT (`consoleLogLevel`), INFO nicht. Unter WildFly erscheint sie in der Konsole und in `target/server/standalone/log/server.log`.

## Datenbank

Die Daten liegen in einer H2-Datenbank als Datei unter `target/ticketdb`. Dev-Modus und Tests aus der IDE öffnen dieselbe Datei (`AUTO_SERVER=TRUE`), die Tests prüfen sie mit AssertJ-DB. `mvn verify` nimmt eine eigene Datei, `target/ticketdb-test`, und löscht sie vor jedem Lauf. `mvn clean` löscht sie; beim nächsten Start legt die Anwendung Tabellen und Beispieldaten neu an.

Ändert sich das Datenmodell (ein neues Feld), braucht es eine frische Datenbank: Die `persistence.xml` legt nur fehlende Tabellen an, keine fehlenden Spalten.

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
