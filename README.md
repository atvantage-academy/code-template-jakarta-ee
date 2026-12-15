# Musterlösungen · Jakarta EE und MicroProfile mit Open Liberty

Dieses Repository hält die **Musterlösungen** zu den Übungen der Schulung „Jakarta EE und
MicroProfile mit Open Liberty“ der ATVANTAGE Academy. Die Übungen selbst stehen in der
Lernenden-Unterlage.

> **Das ist der Branch `solutions`: alle Lösungen in einem Stand**, auch die Wiederholungen,
> „Clean Code“, der Wahlpool zu MicroProfile, die Vertiefungen und die Zusätze. Gedacht zum
> Herunterladen und Nachschlagen; keine Übung baut darauf auf. Was sich gegenüber den einzelnen
> Lösungen unterscheidet, steht unter [„Alle Lösungen zusammen“](#alle-lösungen-zusammen).

**Sieh hier erst nach, wenn Du es selbst versucht hast.** Der Wert einer Übung liegt im
Suchen, nicht im Ergebnis – und im Kurs wird nach dem Weg gefragt, nicht nach der Lösung.

## Die Lösungen stehen in den Pull Requests

Zu jeder Übung gehört ein Branch `loesung/«übung»` und ein Pull Request (Entwurf). Er baut auf
dem der vorherigen Übung auf, und sein Diff zeigt genau das, was **diese eine** Übung
hinzufügt.

➜ [Alle Lösungen ansehen](https://github.com/atvantage-academy/code-template-jakarta-ee/pulls)

Dieselben Lösungen gibt es als Seiten – je Pull Request eine Version mit Dateibaum und Diff.
Sie sind auch dort erreichbar, wo github.com gesperrt ist:

➜ [Musterlösungen als Seiten](https://atvantage-academy.github.io/code-template-jakarta-ee/)

Gebaut werden sie aus den Pull Requests (`.github/workflows/pages.yml`, Generator unter
`.github/pages/`) – bei jedem Push auf `main`, bei jeder Änderung an einem Pull Request und
von Hand mit `gh workflow run pages.yml`. Die lokale Vorschau beschreibt
[`.github/pages/README-local.md`](.github/pages/README-local.md). Jeder Pull Request wird
außerdem gebaut und getestet (`.github/workflows/build.yml`, `mvn verify`).

Die Versionsauswahl der Seiten ordnet die Lösungen nach der Reihenfolge der Übungen im Kurs,
nicht nach der Nummer des Pull Requests. Dafür beginnt der Titel jedes Pull Requests mit dem
Index der Übung in eckigen Klammern – ihrer Stelle in der Reihenfolge der Module des Kurses
(`training.yml` im Konzept), etwa `[15] Lösung: …` für den Test im CDI-Container, der direkt
auf Onion Architecture 3/3 folgt. In der Auswahl erscheint der Index nicht.

## Ein Projekt, das mitwächst

Die **Ticket-App** – Tickets wie bei GitHub Issues, nur abgespeckt – liegt in `ticket-app/`
und wird von Übung zu Übung **fortgeschrieben**: von Servlets und JSP über CDI, Bean
Validation und JPA bis zu einer REST-API, geschnitten nach Onion Architecture. Der Branch
einer Übung enthält deshalb den vollständigen Stand danach.

Die Reihenfolge des Hauptstrangs:

| Übung | Branch |
|---|---|
| Projekt mit Maven und Open Liberty anlegen | `loesung/projekt-anlegen` |
| Servlets: Tickets ausgeben | `loesung/servlets-tickets-ausgeben` |
| Servlets: Ticket anlegen | `loesung/servlets-ticket-anlegen` |
| Jakarta Pages (JSP) | `loesung/jsp` |
| Dependency Injection mit CDI | `loesung/cdi` |
| Bean Validation | `loesung/bean-validation` |
| Persistenz mit Jakarta Persistence | `loesung/jpa` |
| Integrationstests gegen den laufenden Liberty | `loesung/integrationstests` |
| Tests mit Datenbank (AssertJ-DB) | `loesung/tests-mit-datenbank` |
| Onion Architecture 1/3: Schichten | `loesung/onion-schichten` |
| Onion Architecture 2/3: Dependency Inversion | `loesung/onion-dependency-inversion` |
| Onion Architecture 3/3: Modell je Schicht | `loesung/onion-modell-je-schicht` |
| REST-API mit Jakarta REST | `loesung/rest` |
| CDI Events | `loesung/cdi-events` |
| MicroProfile Config | `loesung/microprofile-config` |

**Seitenzweige** zweigen vom Stand ihres Moduls ab, und keine andere Lösung baut auf ihnen
auf: die Wiederholungsübungen (`loesung/wiederholung-…`), die Wahlpool-Module zu MicroProfile
(`loesung/mp-…`, alle vom Stand nach MicroProfile Config) und die Module der Blöcke
„Clean Code“ und „Vertiefungen“.

**Die Lösungen des Blocks „Clean Code“ sind Sackgassen:** `loesung/eigene-constraints`,
`loesung/interceptors`, `loesung/jakarta-data` und `loesung/mapstruct-lombok` zweigen jede
einzeln vom Stand nach CDI Events ab. Keine ist Ausgangsstand einer weiteren Übung – auch
nicht der nächsten im selben Block; MicroProfile Config beginnt ebenfalls bei CDI Events.

**Auch die Vertiefungen sind Sackgassen** – für Schnelle und zum Nacharbeiten, keine baut auf
einer anderen auf:

| Vertiefung | Branch | zweigt ab von |
|---|---|---|
| Enums mit eigenem Converter speichern | `loesung/enum-converter` | `loesung/microprofile-config` |
| Fehler der REST-API nach RFC 9457 | `loesung/problem-details` | `loesung/microprofile-config` |
| Ereignisse mit einem Interceptor feuern | `loesung/interceptor-ereignisse` | `loesung/interceptors` |

REST Client und Fault Tolerance bringen einen zweiten Dienst mit, `users-service/`.

**Der Block „Zusatz: Batch und Docker“** baut aufeinander auf: `loesung/idempotenz` zweigt
von `loesung/microprofile-config` ab, `loesung/batch-processing` von `loesung/idempotenz`, `loesung/docker` von
`loesung/batch-processing`. Die Batch-Lösung bringt eine zweite Anwendung mit, `ticket-import/`:
Sie übernimmt Tickets eines Altsystems aus einer CSV-Datei mit Jakarta Batch und legt sie über
die REST-API der Ticket-App an. Die Docker-Lösung packt beide in Container-Images und startet
sie zusammen (`compose.yaml`, siehe unten).

## Alle Lösungen zusammen

Der Branch `solutions` führt alle Branches `loesung/…` zusammen. Wo zwei Lösungen dieselbe Stelle
ändern, gilt hier:

| Thema | Im Gesamtstand |
|---|---|
| Speichern | Jakarta Data (`DataTicketSink`) statt des `JpaTicketSink`; Ändern und Löschen laufen ebenfalls darüber |
| Mapper, Getter, Setter und Logger | erzeugt von MapStruct und Lombok, auch in den Klassen der anderen Lösungen; `TicketDto` und `IdempotencyRecordId` sind Records; ohne Priorität gilt die Vorgabe aus MicroProfile Config |
| Ereignisse | feuert der Interceptor (`@FireEvent`), nicht der `TicketService` selbst |
| Ticket schließen | über `changeStatus`, denn die Lösung stammt aus der Zeit vor den Schichten |
| Fehler der REST-API | Problem Details, auch für eine unbekannte zuständige Person, einen unbekannten Status im Filter und Fehler zum `Idempotency-Key` – dort abweichend von der einzelnen Lösung, die mit Text antwortet |
| Zugriff | Anlegen **und** Ändern über die REST-API verlangen ein JWT mit der Rolle `agent`; der Import schickt ein Schulungs-Token mit, das Frontend keines |
| Tests | laufen gegen den eigenen Testserver (Port 9180) und schicken Tokens mit |
| Telemetry unter Liberty | steht in der `server.env` statt in der `bootstrap.properties` |

`users-service/` hat kein Container-Image. Mit `docker compose` läuft die Ticket-App deshalb ohne
ihn, und der Fallback aus Fault Tolerance nimmt jede zuständige Person ungeprüft an.

## Vorlagen

Die Vorlagen der REST-Übung liegen nicht auf `main`: Sie kommen erst mit der Musterlösung
`loesung/rest` in den Ordner `vorlagen/`.

- `vorlagen/openapi.yaml` – die REST-Schnittstelle der Ticket-App (API-first).
- `vorlagen/frontend/` – ein statisches Frontend (HTML, CSS, JavaScript), das die API
  anspricht. Starte es mit dem Webserver des JDK:

  ```bash
  jwebserver -d "$(pwd)/vorlagen/frontend" -p 8000
  ```

  Danach läuft es unter <http://localhost:8000>. Die Adresse der API steht in
  `vorlagen/frontend/config.js`; der Liberty muss den Ursprung `http://localhost:8000` per CORS
  erlauben (Übung „REST-API mit Jakarta REST“).

## Bauen und starten

Jedes Projekt hat eine eigene `README.md` – `ticket-app/README.md` und, wo es sie gibt,
`users-service/README.md` und `ticket-import/README.md` – mit der Anleitung für genau diesen Stand: bauen, im Dev-Modus
starten, nach dem Bauen starten und was das Thema der Übung dazu braucht. Das Wichtigste:

Voraussetzungen: **JDK 21** und ein **installiertes Maven** (3.9 oder neuer) – bewusst ohne
Wrapper. Container (Docker, Podman) braucht es **nicht**: Die Datenbank ist H2 als Datei unter
`ticket-app/target/`. Nur der Block „Zusatz: Batch und Docker“ bringt zuletzt Container mit.

Starte die Anwendung im Dev-Modus (Hot Reload, Tests auf Tastendruck):

```bash
cd ticket-app && mvn liberty:dev
```

Baue sie und führe alle Tests aus:

```bash
cd ticket-app && mvn verify
```

## Mit Docker (Zusatz)

Ab `loesung/docker` hat jedes der beiden Projekte ein `Dockerfile`, und `compose.yaml` startet
Ticket-App und Ticket-Import zusammen. Maven baut **im** Image – der Rechner braucht dafür
nur Docker (mit Compose), kein JDK und kein Maven.

Baue beide Images und starte beide Container:

```bash
docker compose up --build
```

Die Ticket-App läuft unter <http://localhost:9080/>, der Import unter <http://localhost:9082/>.
Der Import startet erst, wenn die Ticket-App antwortet (`healthcheck`, `depends_on`), und
erreicht sie unter ihrem Dienstnamen: `http://ticket-app:9080/api`.

Stoße den Import an – das Image bringt 1000 Testdaten in `/imports/legacy-tickets.csv` mit:

```bash
curl -i -H 'Content-Type: application/json' -d '{"file": "/imports/legacy-tickets.csv"}' http://localhost:9082/api/imports
```

Starte beide mit WildFly statt Open Liberty:

```bash
SERVER=wildfly docker compose up --build
```

`SERVER` wählt die Stufe des `Dockerfile` (`target`), Standard ist `liberty`. Die Datenbanken
liegen in den Volumes `ticket-data` und `import-data` und überstehen einen Neustart der
Container. Halte beide an und entferne auch die Volumes:

```bash
docker compose down -v
```
