# Ticket-Import

Eine zweite Anwendung neben der Ticket-App: Sie übernimmt die Tickets eines Altsystems aus einer CSV-Datei mit **Jakarta Batch** und legt sie über die REST-API der Ticket-App an – mit dem Header `Idempotency-Key`, damit ein wiederholter Lauf kein Ticket doppelt anlegt. Sie läuft auf Open Liberty (oder WildFly) und wird mit Maven gebaut.

## Voraussetzungen

- JDK 21
- ein installiertes Maven 3.9 oder neuer – bewusst ohne Wrapper (`mvnw`)
- Port 9082 frei (unter WildFly zusätzlich 9992)
- für einen echten Import: die Ticket-App aus diesem Stand auf Port 9080
- keine Container: Docker oder Podman braucht die Anwendung nicht – nur, wer sie als Container-Image starten will (siehe unten)

Alle Befehle laufen im Ordner `ticket-import/`.

## Aufbau

Dieselbe Zwiebel wie in der Ticket-App: Die Abhängigkeiten zeigen nach innen, auf die Domäne.

| Paket | Ring | Was darin steht |
|---|---|---|
| `domain` | innen | `LegacyTicket` (so liefert es das Altsystem), `Ticket` (so wird es angelegt), die Regeln der Übernahme (`TicketMigration`) und der Port `TicketTarget` – samt seinem Versprechen „nur einmal je Altsystem-Nummer“ |
| `boundary.batch` | außen, Eingang | der Job (`META-INF/batch-jobs/legacy-import.xml`) mit Reader, Processor, Writer und Listenern; `ImportJobs` startet und beobachtet ihn |
| `boundary.rest` | außen, Eingang | die REST-API zum Starten, Beobachten, Stoppen und Neustarten |
| `integration` | außen, Ausgang | der REST Client zur Ticket-App (`TicketsClient`) und der Adapter `RestTicketTarget`, der den Port damit umsetzt – hier entsteht der `Idempotency-Key` |

Wie der Job eine Zeile behandelt:

| Fall | Wer entscheidet | Was passiert |
|---|---|---|
| Zeile mit falscher Feldzahl (etwa ein `;` in der Beschreibung) | Reader | übersprungen (`skippable-exception-classes`) |
| unbekannter Status, unmögliches Datum, kein Titel | Domäne (Processor) | übersprungen |
| Status `ERLEDIGT` | Domäne (Processor) | gefiltert – bleibt im Altsystem |
| Ticket-App lehnt ab (400, 422) | Writer | notiert, die anderen Tickets des Chunks laufen weiter |
| Ticket-App nicht erreichbar, 409, 5xx | Writer | Wiederholung (`retryable-exception-classes`), danach scheitert der Job – und lässt sich neu starten |

Das **Job-Repository** liegt in einer eigenen H2-Datenbank unter `target/importdb` (Liberty: `batchPersistence` in `server.xml`, WildFly: Verwaltungsbefehle unter `packaging-scripts` im Profil `wildfly` der `pom.xml` – inline statt als `.cli`-Datei, weil Proxys mancher Kunden den Download solcher Skripte blocken). Es merkt sich jede Ausführung und ihre Checkpoints – auch über einen Neustart des Servers hinweg.

## Testdaten erzeugen

`tools/LegacyCsvGenerator.java` erzeugt eine CSV-Datei im Format des Altsystems, einige Zeilen davon absichtlich fehlerhaft. Java startet die Datei direkt, ohne Build.

Erzeuge 1000 Tickets in `target/legacy-tickets.csv`, 20 davon fehlerhaft:

```bash
java tools/LegacyCsvGenerator.java
```

Erzeuge andere Daten – `--rows` legt die Zahl der Tickets fest, `--broken`, wie viele davon fehlerhaft sind, `--seed` den Startwert des Zufalls und `--out` die Datei:

```bash
java tools/LegacyCsvGenerator.java --rows 10000 --broken 250 --out target/gross.csv
```

Derselbe Startwert ergibt dieselben Tickets; die Fälligkeiten zählen ab heute. Der Import überspringt jede fehlerhafte Zeile – ab 101 davon scheitert er, wenn Du die Grenze nicht mit `skipLimit` höher setzt (siehe „Einen Import ausführen“).

## Bauen

Baue das WAR (`target/ticket-import.war`) und führe die Unit-Tests aus:

```bash
mvn package
```

Einer davon, `LegacyImportJobTest`, führt den ganzen Job aus `legacy-import.xml` ohne Server aus: weld-junit5 startet den CDI-Container, JBeret – die Batch-Implementierung von WildFly – den Job, mit einem Job-Repository im Speicher (`src/test/resources/jberet.properties`). Er prüft Filtern, Überspringen, Wiederholen und den Neustart ab dem Checkpoint. Open Liberty hat eine eigene Batch-Implementierung; wie sich der Job dort verhält, prüft erst der Integrationstest.

Baue und teste alles: Maven startet dafür einen eigenen Liberty (`itServer`), führt die Integrationstests (`*IT`) gegen ihn aus und stoppt ihn wieder. In den Tests steht WireMock auf Port 9088 für die Ticket-App – sie muss nicht laufen:

```bash
mvn verify
```

## Starten

Starte die Anwendung im Dev-Modus:

```bash
mvn liberty:dev
```

Sie läuft unter <http://localhost:9082/> und spricht die Ticket-App unter `http://localhost:9080/api` an. Die Adresse steht in `META-INF/microprofile-config.properties`; von außen überschreibt sie die Umgebungsvariable `TICKET_API_MP_REST_URL`. Anlegen darf dort nur die Rolle `agent`, deshalb schickt der Import ein JWT mit (`ticket-api.token` in derselben Datei, von außen `TICKET_API_TOKEN`) – ein Schulungs-Token, signiert mit dem Schulungsschlüssel der Ticket-App. Die Integrationstests laufen nur mit `mvn verify`, nicht im Dev-Modus: Dort fehlt ihnen WireMock als Gegenüber.

Baue das WAR und starte den Server im Vordergrund – **Strg+C** beendet ihn:

```bash
mvn liberty:run
```

## Mit WildFly statt Liberty

Das Profil `wildfly` stellt den Server aus den Layern zusammen, die die Anwendung braucht, darunter `batch-jberet`.

Starte die Anwendung im Dev-Modus:

```bash
mvn -Pwildfly wildfly:dev
```

Baue und teste alles mit WildFly:

```bash
mvn -Pwildfly verify
```

## Als Container-Image

Das `Dockerfile` baut die Anwendung mit Maven im Image und legt sie in einen Open Liberty
(Stufe `liberty`) oder einen WildFly (Stufe `wildfly`). Eine weitere Stufe erzeugt mit dem
Generator 1000 Testdaten in `/imports/legacy-tickets.csv`; das Job-Repository liegt unter
`/data`. Zusammen mit der Ticket-App startet sie `compose.yaml` im Wurzelordner des
Repositorys – siehe dessen `README.md`.

Baue das Image mit Open Liberty:

```bash
docker build -t ticket-import .
```

Baue das Image mit WildFly:

```bash
docker build --target wildfly -t ticket-import .
```

Kopiere eigene Testdaten in den laufenden Container von compose – danach ist der Pfad
`/imports/gross.csv`:

```bash
docker compose cp target/gross.csv ticket-import:/imports/gross.csv
```

**Wird der Container mitten im Import beendet,** läuft `afterJob()` nicht. Liberty setzt die
verwaiste Ausführung beim nächsten Start auf `FAILED`; WildFly lässt sie auf `STARTED` und
setzt sie erst beim Neustart (`…/restart`) auf `FAILED`. In beiden Fällen macht der Neustart
nach dem letzten Checkpoint weiter.

## Einen Import ausführen

Starte zuerst die Ticket-App (im Ordner `ticket-app/`, `mvn liberty:dev`), dann den Import wie oben, und erzeuge Testdaten.

Starte den Import – der Pfad ist ein Pfad **auf dem Server**, kein Upload:

```bash
curl -i -H 'Content-Type: application/json' -d "{\"file\": \"$(pwd)/target/legacy-tickets.csv\"}" http://localhost:9082/api/imports
```

Die Antwort kommt sofort mit `202 Accepted`; der Job läuft im Hintergrund. `Location` nennt die Adresse der Ausführung. Frage ihren Stand ab (die Nummer aus `Location`):

```bash
curl http://localhost:9082/api/imports/1
```

`read`, `skipped`, `written`, `commits` und `rollbacks` zählen je Ausführung; `rejected` zählt die von der Ticket-App abgelehnten Tickets über alle Ausführungen dieses Imports. Wer übersprungen oder abgelehnt wurde, steht im Log des Servers.

Mehr als 100 übersprungene Zeilen je Ausführung lassen den Import scheitern (`FAILED`, im Log `Failure in Read-Process-Write Loop`) – so viele Fehler deuten auf eine falsche Datei hin. Ein Neustart (`…/restart`) zählt von vorn und macht nach dem letzten Checkpoint weiter. Oder Du setzt die Grenze mit `skipLimit` gleich höher:

```bash
curl -i -H 'Content-Type: application/json' -d "{\"file\": \"$(pwd)/target/gross.csv\", \"skipLimit\": 1000}" http://localhost:9082/api/imports
```

Starte denselben Import ein zweites Mal: Der Job schickt jedes Ticket erneut, die Ticket-App legt aber keines doppelt an – sie erkennt den `Idempotency-Key` (`legacy-import:«Altsystem-Nummer»`).

## Stoppen und neu starten

Starte einen langsamen Import – `itemDelayMillis` bremst jedes Ticket, `chunkSize` legt fest, nach wie vielen Tickets ein Checkpoint entsteht:

```bash
curl -i -H 'Content-Type: application/json' -d "{\"file\": \"$(pwd)/target/legacy-tickets.csv\", \"chunkSize\": 20, \"itemDelayMillis\": 50}" http://localhost:9082/api/imports
```

Stoppe ihn (die Nummer aus `Location`) – der Schritt beendet seinen Chunk, danach steht die Ausführung auf `STOPPED`:

```bash
curl -i -X POST http://localhost:9082/api/imports/1/stop
```

Starte ihn neu – eine neue Ausführung mit neuer Nummer macht nach dem letzten Checkpoint weiter, mit denselben Parametern:

```bash
curl -i -X POST http://localhost:9082/api/imports/1/restart
```

Auch ein **gescheiterter** Import lässt sich so neu starten – etwa nachdem die Ticket-App nicht erreichbar war. Was nach dem letzten Checkpoint schon geschrieben war, schreibt die neue Ausführung noch einmal; der `Idempotency-Key` fängt das ab.

## Eigenheiten der Server

- **Liberty zählt übersprungene Zeilen zusätzlich als gefiltert** (`filtered`); WildFly nicht.
- **In `afterJob()` ist der Batch-Status unterschiedlich weit:** WildFly zeigt schon `COMPLETED` oder `STOPPED`, Liberty noch `STARTED` oder `STOPPING` (`ImportJobListener`).
- **H2 und Liberty:** Liberty nennt eine Spalte seines Job-Repositorys `VALUE`, seit H2 2 ein Schlüsselwort – daher `NON_KEYWORDS=VALUE` in der URL.
