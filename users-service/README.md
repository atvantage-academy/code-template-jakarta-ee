# users-service

Ein zweiter, bewusst kleiner Dienst für die Übungen zu MicroProfile REST Client und Fault Tolerance: Er kennt die Benutzer, denen Tickets zugewiesen werden dürfen (`alice`, `bob`, `carol`), und läuft auf Port **9081** – neben der Ticket-App auf 9080.

Voraussetzungen wie bei der Ticket-App: JDK 21, ein installiertes Maven, keine Container. Alle Befehle laufen im Ordner `users-service/`.

## Bauen

Baue das WAR:

```bash
mvn package
```

Baue und teste alles (startet dafür einen Liberty auf Port 9081):

```bash
mvn verify
```

## Im Dev-Modus starten

Starte den Dienst im Dev-Modus, in einem eigenen Terminal:

```bash
mvn liberty:dev
```

## Nach dem Bauen starten

Baue zuerst das WAR und starte den Server danach im Vordergrund – **Strg+C** beendet ihn:

```bash
mvn liberty:run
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

Baue und teste alles gegen einen WildFly:

```bash
mvn -Pwildfly verify
```

Die Adressen sind dieselben wie bei Liberty (Port 9081). WildFly belegt zusätzlich Port 9991 für die Verwaltung.

Was unter WildFly anders ist:

- Umgebungsvariablen für die Konfiguration setzt der Block `<env>` des `wildfly-maven-plugin` in der `pom.xml` statt der `server.env`.

## Ausprobieren

Frage einen Benutzer ab:

```bash
curl -i http://localhost:9081/api/users/alice
```

## Störungen für Fault Tolerance

Der Dienst kann langsam antworten oder scheitern – gesteuert über `src/main/resources/META-INF/microprofile-config.properties` (im Dev-Modus sofort wirksam) oder als Umgebungsvariable in `src/main/config/liberty/server.env`:

```properties
USERS_DELAY_MS=2000
USERS_FAILURE_RATE=0.5
```
